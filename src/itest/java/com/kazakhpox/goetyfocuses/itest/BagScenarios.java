package com.kazakhpox.goetyfocuses.itest;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusPacket;
import com.Polarice3.Goety.utils.TotemFinder;
import com.kazakhpox.goetyfocuses.GoetyBridge;
import com.kazakhpox.goetyfocuses.GoetyFocuses;
import com.kazakhpox.goetyfocuses.PouchFocusBag;
import com.kazakhpox.goetyfocuses.ThaumaturgeOnGoetyWand;
import com.leclowndu93150.thaumaturge.api.spell.CastStyle;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.SpellSummary;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.content.casters.FocusPouchItem;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Plays the focus-bag scenarios with the real mods on a test server and logs every state, then
 * stops the server. Only active with -Dgoety_focuses.itest=true (the itestServer run).
 */
@EventBusSubscriber(modid = GoetyFocuses.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class BagScenarios {
    private static final String TAG = "[ITEST] ";
    private static int failures;

    private BagScenarios() {}

    @SubscribeEvent
    public static void started(ServerStartedEvent event) {
        if (!Boolean.getBoolean("goety_focuses.itest")) {
            return;
        }
        MinecraftServer server = event.getServer();
        try {
            ServerLevel level = server.overworld();
            castingScenarios(level);
            for (String bagId : List.of("goety:focus_bag", "goety:focus_pack")) {
                for (String layout : List.of("both-in-inventory", "goety-bag-in-curios", "pouch-in-curios")) {
                    scenario(level, layout, bagId);
                }
            }
        } catch (Throwable t) {
            failures++;
            GoetyFocuses.LOGGER.error(TAG + "scenario crashed", t);
        }
        GoetyFocuses.LOGGER.info(TAG + "DONE failures={}", failures);
        server.halt(false);
    }

    /** Goety foci cast from a Thaumaturge wand: channelled Burrowing and crouch-Barricade. */
    private static void castingScenarios(ServerLevel level) {
        BlockPos base = new BlockPos(0, 120, 0);
        level.getChunk(base);
        // Burrowing: face a stone block and hold for 200 ticks.
        FakePlayer miner = caster(level, "burrow", "goety:burrowing_focus", base);
        BlockPos stone = base.offset(0, 1, 2);
        level.setBlockAndUpdate(stone, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        log("== Burrowing: stone at {} = {}", stone, level.getBlockState(stone));
        hold(level, miner, 200);
        boolean mined = level.getBlockState(stone).isAir();
        log("   after 200 ticks the block is {}", level.getBlockState(stone));
        if (!mined) {
            fail("Burrowing did not mine the block in front of the caster");
        }
        level.setBlockAndUpdate(stone, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());

        // Burrowing in survival: a starter wand filled with vis has to pay for it.
        BlockPos base2 = base.offset(20, 0, 0);
        level.getChunk(base2);
        FakePlayer survivor = caster(level, "burrow_survival", "goety:burrowing_focus", base2);
        survivor.getAbilities().instabuild = false;
        fillVis(survivor.getMainHandItem());
        BlockPos stone2 = base2.offset(0, 1, 2);
        level.setBlockAndUpdate(stone2, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        log("== Burrowing (survival): wand vis before {}", vis(survivor.getMainHandItem()));
        int stoppedAt = holdUntilStopped(level, survivor, 200);
        log("   stopped using at tick {}, vis after {}, block is {}", stoppedAt, vis(survivor.getMainHandItem()),
                level.getBlockState(stone2));
        if (!level.getBlockState(stone2).isAir()) {
            fail("Burrowing (survival) did not mine the block");
        }

        // Barricade: once standing, once crouching; crouching should also summon totemic bombs.
        Map<String, Integer> standing = barricade(level, base.offset(40, 0, 0), false);
        Map<String, Integer> crouching = barricade(level, base.offset(80, 0, 0), true);
        log("== Barricade standing summoned {}", standing);
        log("== Barricade crouching summoned {}", crouching);
        if (crouching.isEmpty() || crouching.equals(standing)) {
            fail("Barricade crouch ability did not work: standing " + standing + ", crouching " + crouching);
        }
    }

    private static Map<String, Integer> barricade(ServerLevel level, BlockPos at, boolean crouch) {
        level.getChunk(at);
        // A stone floor to stand on and to aim at: Barricade places its traps on the block in view.
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                level.setBlockAndUpdate(at.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            }
        }
        FakePlayer player = caster(level, crouch ? "crouch" : "stand", "goety:barricade_focus", at);
        player.setXRot(40.0F); // looking down at the floor about two blocks ahead
        player.setShiftKeyDown(crouch);
        player.setPose(crouch ? net.minecraft.world.entity.Pose.CROUCHING : net.minecraft.world.entity.Pose.STANDING);
        net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(at).inflate(16);
        java.util.Set<Integer> before = new java.util.HashSet<>();
        level.getEntities((net.minecraft.world.entity.Entity) null, area, e -> true).forEach(e -> before.add(e.getId()));
        hold(level, player, 120);
        Map<String, Integer> spawned = new TreeMap<>();
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, area, e -> !before.contains(e.getId()))) {
            if (e != player) {
                spawned.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), 1, Integer::sum);
            }
        }
        return spawned;
    }

    /** A creative fake player at {@code at}, facing +Z, holding a Thaumaturge wand with the focus. */
    private static FakePlayer caster(ServerLevel level, String name, String focusId, BlockPos at) {
        FakePlayer player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "itest_" + name));
        player.getInventory().clearContent();
        player.getAbilities().instabuild = true;
        player.getAbilities().mayBuild = true;
        player.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        ItemStack wand = item("thaumaturge:wand");
        ((FocusCaster) wand.getItem()).socketFocus(wand, item(focusId));
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        return player;
    }

    private static void fillVis(ItemStack wand) {
        try {
            Class.forName("com.leclowndu93150.thaumaturge.content.wands.WandVisHelper")
                    .getMethod("fill", ItemStack.class).invoke(null, wand);
        } catch (ReflectiveOperationException e) {
            fail("cannot fill wand vis: " + e);
        }
    }

    private static String vis(ItemStack wand) {
        try {
            return String.valueOf(Class.forName("com.leclowndu93150.thaumaturge.content.wands.WandVisHelper")
                    .getMethod("getAllVis", ItemStack.class).invoke(null, wand));
        } catch (ReflectiveOperationException e) {
            return "?";
        }
    }

    /** Holds until the cast stops by itself (or {@code ticks}); returns the tick it stopped at. */
    private static int holdUntilStopped(ServerLevel level, FakePlayer player, int ticks) {
        ItemStack wand = player.getMainHandItem();
        var result = wand.getItem().use(level, player, InteractionHand.MAIN_HAND);
        log("   use -> {} (using: {})", result.getResult(), player.isUsingItem());
        int duration = wand.getUseDuration(player);
        int t = 1;
        for (; t <= ticks && player.isUsingItem(); t++) {
            wand.getItem().onUseTick(level, player, wand, duration - t);
            playerTick(player);
        }
        if (player.isUsingItem()) {
            player.releaseUsingItem();
        }
        return t - 1;
    }

    /**
     * A fake player never ticks, but mods react to real players' ticks (Goety resets Burrowing's
     * mining progress there unless the held spell is Burrowing), so post the tick events by hand.
     */
    private static void playerTick(Player player) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre(player));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
    }

    /** Right-click and hold like a player would, ticking the use for {@code ticks}, then release. */
    private static void hold(ServerLevel level, FakePlayer player, int ticks) {
        ItemStack wand = player.getMainHandItem();
        var result = wand.getItem().use(level, player, InteractionHand.MAIN_HAND);
        log("   use -> {} (using: {})", result.getResult(), player.isUsingItem());
        int duration = wand.getUseDuration(player);
        for (int t = 1; t <= ticks && player.isUsingItem(); t++) {
            wand.getItem().onUseTick(level, player, wand, duration - t);
            playerTick(player);
            level.getServer().getTickCount();
        }
        if (player.isUsingItem()) {
            player.releaseUsingItem();
        }
    }

    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }

    private static void scenario(ServerLevel level, String layout, String bagId) throws Exception {
        log("===== {} / layout {} =====", bagId, layout);
        FakePlayer player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "itest_" + layout));
        player.getInventory().clearContent();
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> inv.getCurios().values()
                .forEach(h -> { for (int i = 0; i < h.getSlots(); i++) h.getStacks().setStackInSlot(i, ItemStack.EMPTY); }));

        ItemStack bag = item(bagId);
        // Goety's own windows and code use slots 1.. only; slot 0 is hidden.
        FocusBagItemHandler.get(bag).setStackInSlot(1, item("goety:fireball_focus"));
        ItemStack pouch = item("thaumaturge:focus_pouch");
        NonNullList<ItemStack> pouchItems = FocusPouchItem.getInventory(pouch);
        pouchItems.set(0, item("goety:soul_bolt_focus"));
        FocusPouchItem.setInventory(pouch, pouchItems);

        switch (layout) {
            case "both-in-inventory" -> {
                player.getInventory().setItem(9, bag);
                player.getInventory().setItem(10, pouch);
            }
            case "goety-bag-in-curios" -> {
                equipBelt(player, bag);
                player.getInventory().setItem(10, pouch);
            }
            default -> {
                player.getInventory().setItem(9, bag);
                equipBelt(player, pouch);
            }
        }

        ItemStack wand = item("thaumaturge:wand");
        ((FocusCaster) wand.getItem()).socketFocus(wand, item("goety:crafting_focus"));
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        dump(player, "start (wand holds crafting)");

        changeFocus(player, level, GoetyBridge.sortKey(item("goety:fireball_focus")));
        dump(player, "T1 thaumaturge wand: pick fireball from goety bag");
        check(player, "goety:crafting_focus", "T1");

        changeFocus(player, level, GoetyBridge.sortKey(item("goety:soul_bolt_focus")));
        dump(player, "T2 thaumaturge wand: pick soul bolt from pouch");
        check(player, "goety:fireball_focus", "T2");

        changeFocus(player, level, "REMOVE");
        dump(player, "T3 thaumaturge wand: remove focus");
        check(player, "goety:soul_bolt_focus", "T3");

        ItemStack staff = item("goety:dark_wand");
        SoulUsingItemHandler.get(staff).insertItem(item("goety:biting_focus"));
        player.setItemInHand(InteractionHand.MAIN_HAND, staff);
        player.getInventory().add(wand);
        List<ItemStack> view = goetyMenuView(player);
        log("goety menu view: {}", names(view));
        int target = -1;
        for (int i = 1; i < view.size(); i++) { // Goety's menu ignores slot 0
            if (view.get(i).getItem() instanceof IFocus && !view.get(i).is(item("goety:biting_focus").getItem())) {
                target = i;
            }
        }
        if (target >= 0) {
            log("goety staff: swapping in slot {} ({})", target, name(view.get(target)));
            String expected = name(view.get(target));
            CSwapFocusPacket.swapFocus(target, player);
            dump(player, "T4 goety staff: swap with slot " + target);
            String socketed = name(SoulUsingItemHandler.get(staff).getSlot());
            if (!socketed.equals(expected)) {
                fail("T4 staff holds " + socketed + ", expected " + expected);
            }
            check(player, "goety:biting_focus", "T4");
        } else {
            fail("T4 goety menu shows no focus to swap to");
        }
        reverseBridge(level, player);
        FakePlayerFactory.unloadLevel(level);
    }

    /** T5: a Thaumaturge focus picked into Goety's Dark Wand through Goety's own focus menu. */
    private static void reverseBridge(ServerLevel level, Player player) {
        ItemStack focus = item("thaumaturge:focus_1");
        SpellNode heal = new SpellNode(ResourceKey.create(SpellPart.REGISTRY_KEY,
                ResourceLocation.fromNamespaceAndPath("thaumaturge", "heal")), Optional.empty(), Map.of(), List.of());
        SpellNode self = new SpellNode(ResourceKey.create(SpellPart.REGISTRY_KEY,
                ResourceLocation.fromNamespaceAndPath("thaumaturge", "self")), Optional.empty(), Map.of(), List.of(heal));
        Spells.setSpell(focus, new Spell(CastStyle.INSTANT,
                new SpellNode(Spell.ORIGIN, Optional.empty(), Map.of(), List.of(self))));
        ItemStack bag = com.kazakhpox.goetyfocuses.GoetyBags.goetyBag(player);
        FocusBagItemHandler bagHandler = FocusBagItemHandler.get(bag);
        if (!bagHandler.isItemValid(5, focus)) {
            fail("T5 the Goety bag does not accept a Thaumaturge focus");
            return;
        }
        bagHandler.setStackInSlot(5, focus);
        player.setItemInHand(InteractionHand.MAIN_HAND, findStaff(player));
        List<ItemStack> view = goetyMenuView(player);
        int target = -1;
        for (int i = 1; i < view.size(); i++) {
            if (view.get(i).is(focus.getItem())) {
                target = i;
            }
        }
        log("T5 goety menu view: {} (thaumaturge focus at {})", names(view), target);
        if (target < 0) {
            fail("T5 Goety's focus menu does not show the Thaumaturge focus");
            return;
        }
        CSwapFocusPacket.swapFocus(target, player);
        ItemStack staff = player.getMainHandItem();
        ItemStack socketed = ThaumaturgeOnGoetyWand.focusOf(staff);
        dump(player, "T5 dark wand: picked the thaumaturge focus");
        if (socketed.isEmpty()) {
            fail("T5 the Dark Wand did not take the Thaumaturge focus (socket: "
                    + name(SoulUsingItemHandler.get(staff).getSlot()) + ")");
            return;
        }
        SpellSummary summary = Spells.analyze(Spells.spellOf(socketed), Spells.tierOf(socketed).orElse(null),
                level.registryAccess(), player);
        List<String> problems = new ArrayList<>();
        summary.problems().forEach(p -> problems.add((p.fatal() ? "FATAL " : "") + p.message().getString()));
        log("T5 spell vis={} souls={} cooldown={} problems={}", summary.vis(),
                ThaumaturgeOnGoetyWand.souls(summary.vis()), summary.cooldown(), problems);
        var result = staff.getItem().use(level, player, InteractionHand.MAIN_HAND);
        log("T5 dark wand use -> {}", result.getResult());
        if (result.getResult() == net.minecraft.world.InteractionResult.PASS) {
            fail("T5 the Dark Wand ignored the Thaumaturge focus");
        }
    }

    private static ItemStack findStaff(Player player) {
        for (ItemStack s : player.getInventory().items) {
            if (name(s).equals("goety:dark_wand")) {
                return s;
            }
        }
        return item("goety:dark_wand");
    }

    private static void equipBelt(Player player, ItemStack stack) {
        CuriosApi.getCuriosInventory(player).ifPresentOrElse(
                inv -> inv.setEquippedCurio("belt", 0, stack),
                () -> fail("no curios inventory on fake player"));
    }

    private static void changeFocus(Player player, Level level, String key) throws Exception {
        Class<?> manager = Class.forName("com.leclowndu93150.thaumaturge.content.casters.CasterManager");
        Method m = manager.getMethod("changeFocus", ItemStack.class, Level.class, Player.class, String.class);
        m.invoke(null, player.getMainHandItem(), level, player, key);
    }

    /** What Goety's focus radial menu lists: TotemFinder.findBag + FocusBagItemHandler.get, as seen by Goety. */
    private static List<ItemStack> goetyMenuView(Player player) {
        ItemStack bag = TotemFinder.findBag(player);
        List<ItemStack> out = new ArrayList<>();
        if (bag.isEmpty()) {
            return out;
        }
        // Reproduce the combined view Goety's own code gets (bag slots, then pouch view).
        FocusBagItemHandler plain = FocusBagItemHandler.get(bag);
        for (int i = 0; i < plain.getSlots(); i++) {
            out.add(plain.getStackInSlot(i));
        }
        if (!(bag.getItem() instanceof FocusPouchItem)) {
            ItemStack pouch = com.kazakhpox.goetyfocuses.GoetyBags.findPouch(player);
            if (!pouch.isEmpty()) {
                PouchFocusBag view = new PouchFocusBag(pouch, false);
                for (int i = 0; i < view.getSlots(); i++) {
                    out.add(view.getStackInSlot(i));
                }
            }
        }
        return out;
    }

    /** Logs where every focus is: socketed, Goety bag, pouch, inventory, curios. */
    private static void dump(Player player, String step) {
        log("-- {}", step);
        ItemStack hand = player.getMainHandItem();
        if (hand.getItem() instanceof FocusCaster caster) {
            log("   wand socket: {}", name(caster.socketedFocus(hand)));
        } else if (!hand.isEmpty()) {
            log("   staff socket: {}", name(SoulUsingItemHandler.get(hand).getSlot()));
        }
        List<String> inv = new ArrayList<>();
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack s = player.getInventory().items.get(i);
            if (!s.isEmpty()) {
                inv.add(i + ":" + name(s) + contents(s));
            }
        }
        log("   inventory: {}", inv);
        CuriosApi.getCuriosInventory(player).ifPresent(c -> c.getCurios().forEach((id, h) -> {
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.getStacks().getStackInSlot(i);
                if (!s.isEmpty()) {
                    log("   curios {}[{}]: {}{}", id, i, name(s), contents(s));
                }
            }
        }));
        log("   totals: {}", totals(player));
    }

    private static String contents(ItemStack s) {
        if (s.getItem() instanceof FocusPouchItem) {
            return " pouch=" + names(FocusPouchItem.getInventory(s));
        }
        if (BuiltInRegistries.ITEM.getKey(s.getItem()).toString().startsWith("goety:focus_")) {
            FocusBagItemHandler h = FocusBagItemHandler.get(s);
            List<ItemStack> l = new ArrayList<>();
            for (int i = 0; i < h.getSlots(); i++) l.add(h.getStackInSlot(i));
            return " bag=" + names(l);
        }
        if (s.getItem() instanceof FocusCaster c) {
            return " socket=" + name(c.socketedFocus(s));
        }
        return "";
    }

    /** How many of each focus exist anywhere the player can reach. */
    private static Map<String, Integer> totals(Player player) {
        Map<String, Integer> t = new TreeMap<>();
        // The main hand is one of the inventory slots, so it is not added separately.
        List<ItemStack> all = new ArrayList<>(player.getInventory().items);
        CuriosApi.getCuriosInventory(player).ifPresent(c -> c.getCurios().values().forEach(h -> {
            for (int i = 0; i < h.getSlots(); i++) all.add(h.getStacks().getStackInSlot(i));
        }));
        for (ItemStack s : all) {
            count(t, s);
            if (s.getItem() instanceof FocusPouchItem) FocusPouchItem.getInventory(s).forEach(x -> count(t, x));
            if (s.getItem() instanceof FocusCaster c) count(t, c.socketedFocus(s));
            if (BuiltInRegistries.ITEM.getKey(s.getItem()).toString().startsWith("goety:focus_")) {
                FocusBagItemHandler h = FocusBagItemHandler.get(s);
                for (int i = 0; i < h.getSlots(); i++) count(t, h.getStackInSlot(i));
            }
            if (BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals("goety:dark_wand")) {
                count(t, SoulUsingItemHandler.get(s).getSlot());
            }
        }
        return t;
    }

    private static void count(Map<String, Integer> t, ItemStack s) {
        if (s.getItem() instanceof IFocus) {
            t.merge(name(s), 1, Integer::sum);
        }
    }

    private static void check(Player player, String focus, String step) {
        ItemStack goetyBag = com.kazakhpox.goetyfocuses.GoetyBags.goetyBag(player);
        if (!goetyBag.isEmpty() && !FocusBagItemHandler.get(goetyBag).getStackInSlot(0).isEmpty()) {
            fail(step + ": a focus is in the hidden slot 0 of " + name(goetyBag));
        }
        Map<String, Integer> t = totals(player);
        for (String f : List.of("goety:crafting_focus", "goety:fireball_focus", "goety:soul_bolt_focus")) {
            if (t.getOrDefault(f, 0) != 1) {
                fail(step + ": " + f + " exists " + t.getOrDefault(f, 0) + " times");
            }
        }
        log("   {} ok? moved focus {} present={}", step, focus, t.getOrDefault(focus, 0));
    }

    private static List<String> names(List<ItemStack> l) {
        List<String> out = new ArrayList<>();
        for (ItemStack s : l) out.add(name(s));
        return out;
    }

    private static String name(ItemStack s) {
        return s.isEmpty() ? "-" : BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
    }

    private static void fail(String message) {
        failures++;
        GoetyFocuses.LOGGER.error(TAG + "FAIL " + message);
    }

    private static void log(String format, Object... args) {
        GoetyFocuses.LOGGER.info(TAG + format, args);
    }
}
