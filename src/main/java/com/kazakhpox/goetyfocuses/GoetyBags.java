package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.utils.TotemFinder;
import com.Vivideru.Goety.common.items.magic.FocusBagBinding;
import com.Vivideru.Goety.common.network.server.SFocusBagSyncPacket;
import net.minecraft.server.level.ServerPlayer;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.content.casters.FocusPouchItem;
import com.leclowndu93150.thaumaturge.content.spell.item.FocusItems;
import net.minecraft.world.entity.player.Player;
import com.leclowndu93150.thaumaturge.compat.curio.ThaumaturgeCuriosCompat;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

/** Goety focus bag → Thaumaturge casters: listing for the radial menu and the server-side swap. */
public final class GoetyBags {
    /** Radial-menu slot numbers for Goety bag entries; only shown, never sent to the server. */
    public static final int RADIAL_SLOT_BASE = 1_000_000;

    /**
     * Set while Goety looks for a bag a second time: Thaumaturge's pouch counts as a Goety bag only
     * then, so a real Goety bag always wins and the pouch is a fallback.
     */
    public static final ThreadLocal<Boolean> POUCH_FALLBACK = ThreadLocal.withInitial(() -> false);

    /** Which player each Goety bag found by Goety's TotemFinder belongs to (identity keys). */
    private static final Map<ItemStack, Player> OWNERS = Collections.synchronizedMap(new WeakHashMap<>());
    /** Goety code that should see the Goety bag and the Thaumaturge pouch as one bag. */
    private static final Set<String> COMBINING_CALLERS = Set.of(
            "com.Polarice3.Goety.client.gui.screen.inventory.FocusRadialMenuScreen",
            "com.Polarice3.Goety.common.network.client.focus.CSwapFocusPacket",
            "com.Polarice3.Goety.common.network.client.focus.CAddFocusToBagPacket",
            "com.Polarice3.Goety.utils.TotemFinder");

    private GoetyBags() {}

    public static void rememberOwner(ItemStack bag, Player player) {
        OWNERS.put(bag, player);
    }

    /**
     * Goety reserves slot 0 of its focus bags and packs: its windows show slots 1.. only, and its
     * own code starts at 1. Foci go into slots from here on.
     */
    public static final int FIRST_VISIBLE_SLOT = 1;

    /** Moves a focus stuck in the hidden slot 0 (put there by older versions) into a visible slot. */
    private static void rescueHiddenSlot(FocusBagItemHandler bag) {
        ItemStack hidden = bag.getStackInSlot(0);
        if (!(hidden.getItem() instanceof IFocus)) {
            return;
        }
        for (int slot = FIRST_VISIBLE_SLOT; slot < bag.getSlots(); slot++) {
            if (bag.getStackInSlot(slot).isEmpty()) {
                bag.setStackInSlot(slot, hidden.copy());
                bag.setStackInSlot(0, ItemStack.EMPTY);
                GoetyFocuses.LOGGER.info("Moved {} out of the hidden slot 0 of a Goety bag into slot {}", hidden, slot);
                return;
            }
        }
    }

    /** A Goety focus or a Thaumaturge focus: both live in Goety bags now. */
    public static boolean isAnyFocus(ItemStack stack) {
        return stack.getItem() instanceof IFocus || ThaumaturgeOnGoetyWand.isThaumaturgeFocus(stack);
    }

    /** Sends Goety's bag contents to the client, as Goety itself does after a focus swap. */
    private static void syncToClient(Player player, ItemStack bag) {
        if (player instanceof ServerPlayer serverPlayer) {
            SFocusBagSyncPacket.sendTo(serverPlayer, bag);
        }
    }

    /** The player's Thaumaturge focus pouch: inventory first, then Curios slots. */
    public static ItemStack findPouch(Player player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof FocusPouchItem) {
                return stack;
            }
        }
        for (ThaumaturgeCuriosCompat.CurioPouchRef ref :
                ThaumaturgeCuriosCompat.equippedPouches(player, s -> s.getItem() instanceof FocusPouchItem)) {
            return ref.stack();
        }
        return ItemStack.EMPTY;
    }

    /**
     * For Goety's focus menu and swap: the Goety bag plus the player's Thaumaturge pouch, or null
     * to use the bag alone.
     */
    public static @Nullable FocusBagItemHandler combined(ItemStack bagStack) {
        if (bagStack.getItem() instanceof FocusPouchItem || !fromCombiningCaller()) {
            return null;
        }
        Player owner = OWNERS.get(bagStack);
        if (owner == null) {
            return null;
        }
        ItemStack pouch = findPouch(owner);
        if (pouch.isEmpty()
                || !(bagStack.getCapability(Capabilities.ItemHandler.ITEM) instanceof FocusBagItemHandler bag)) {
            return null;
        }
        return new CombinedFocusBag(bagStack, bag, new PouchFocusBag(pouch, false));
    }

    private static boolean fromCombiningCaller() {
        return StackWalker.getInstance().walk(frames -> frames.limit(16)
                .map(StackWalker.StackFrame::getClassName)
                .anyMatch(name -> COMBINING_CALLERS.contains(name)
                        || name.startsWith("com.Polarice3.Goety.client.gui.screen.inventory.FocusRadialMenuScreen$")));
    }

    /** The player's real Goety bag (never the Thaumaturge pouch), or an empty reference. */
    public static FocusBagBinding.BagReference goetyBagReference(Player player) {
        FocusBagBinding.BagReference ref = TotemFinder.findBagReference(player);
        if (ref == null || !ref.isPresent() || ref.stack().getItem() instanceof FocusPouchItem) {
            return FocusBagBinding.BagReference.empty();
        }
        return ref;
    }

    /**
     * Removing a Goety focus from a Thaumaturge caster puts it back into the Goety bag when there
     * is room, rather than into the Thaumaturge pouch or the inventory.
     *
     * @return whether the focus went into the Goety bag
     */
    public static boolean removeToBag(ItemStack casterStack, Player player) {
        if (!(casterStack.getItem() instanceof FocusCaster caster)) {
            return false;
        }
        ItemStack current = caster.socketedFocus(casterStack);
        if (!(current.getItem() instanceof IFocus)) {
            return false;
        }
        FocusBagBinding.BagReference ref = goetyBagReference(player);
        if (!ref.isPresent()) {
            return false;
        }
        FocusBagItemHandler bag = FocusBagItemHandler.get(ref.stack());
        rescueHiddenSlot(bag);
        for (int slot = FIRST_VISIBLE_SLOT; slot < bag.getSlots(); slot++) {
            if (bag.getStackInSlot(slot).isEmpty() && bag.isItemValid(slot, current)) {
                bag.setStackInSlot(slot, current.copy());
                caster.socketFocus(casterStack, ItemStack.EMPTY);
                ref.save();
                syncToClient(player, ref.stack());
                GoetyFocuses.LOGGER.info("Removed {} from {} into Goety bag {} slot {}", current, casterStack,
                        ref.stack(), slot);
                return true;
            }
        }
        GoetyFocuses.LOGGER.info("Goety bag {} is full, {} goes where Thaumaturge puts removed foci",
                ref.stack(), current);
        return false;
    }

    /** The player's Goety focus bag, if it is not a Thaumaturge pouch (Thaumaturge lists those itself). */
    public static ItemStack goetyBag(Player player) {
        FocusBagBinding.BagReference ref = goetyBagReference(player);
        return ref.isPresent() ? ref.stack() : ItemStack.EMPTY;
    }

    /**
     * Sockets the Goety bag focus with radial key {@code key} into the caster, putting the caster's
     * current focus back into the bag (Goety focus) or the inventory (anything else).
     *
     * @return whether a focus in the Goety bag had that key
     */
    public static boolean swapFromBag(ItemStack casterStack, Player player, String key) {
        if (key == null || !(casterStack.getItem() instanceof FocusCaster caster)) {
            return false;
        }
        FocusBagBinding.BagReference ref = goetyBagReference(player);
        if (!ref.isPresent()) {
            return false;
        }
        FocusBagItemHandler bag = FocusBagItemHandler.get(ref.stack());
        for (int slot = 0; slot < bag.getSlots(); slot++) {
            ItemStack focus = bag.getStackInSlot(slot);
            if (!isAnyFocus(focus) || !key.equals(FocusItems.sortKey(focus))) {
                continue;
            }
            ItemStack picked = focus.copy();
            ItemStack current = caster.socketedFocus(casterStack);
            int putBack = slot;
            if (putBack < FIRST_VISIBLE_SLOT) {
                // Picked from the hidden slot: the old focus goes to a visible free slot instead.
                bag.setStackInSlot(slot, ItemStack.EMPTY);
                putBack = -1;
                for (int s2 = FIRST_VISIBLE_SLOT; s2 < bag.getSlots() && putBack < 0; s2++) {
                    if (bag.getStackInSlot(s2).isEmpty()) {
                        putBack = s2;
                    }
                }
            }
            if (isAnyFocus(current) && putBack >= 0) {
                bag.setStackInSlot(putBack, current.copy());
            } else if (isAnyFocus(current)) {
                bag.setStackInSlot(slot, ItemStack.EMPTY);
                if (!player.getInventory().add(current.copy())) {
                    player.drop(current.copy(), false);
                }
            } else {
                bag.setStackInSlot(slot, ItemStack.EMPTY);
                if (!current.isEmpty() && !player.getInventory().add(current.copy())) {
                    player.drop(current.copy(), false);
                }
            }
            caster.socketFocus(casterStack, picked);
            rescueHiddenSlot(bag);
            ref.save();
            syncToClient(player, ref.stack());
            GoetyFocuses.LOGGER.info("Swapped {} out of Goety bag {} slot {} into {}, put back {}", picked,
                    ref.stack(), slot, casterStack, current);
            return true;
        }
        return false;
    }
}
