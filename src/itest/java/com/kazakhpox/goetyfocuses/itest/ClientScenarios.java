package com.kazakhpox.goetyfocuses.itest;

import com.kazakhpox.goetyfocuses.GoetyFocuses;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import java.io.File;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Client checks, only with -Dgoety_focuses.itest.client=true (the itestClient run): the beam
 * mixins apply to Goety's renderers, and screenshots of Burrowing held on a Thaumaturge wand in
 * first and third person, for a look at where the laser starts.
 */
@EventBusSubscriber(modid = GoetyFocuses.MODID, value = Dist.CLIENT)
public final class ClientScenarios {
    private static final String TAG = "[ITEST] ";
    private static final BlockPos STAND = new BlockPos(0, 200, 0);
    private static int failures;
    private static int step;
    private static int wait;
    private static int idle;

    private ClientScenarios() {}

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        if (!Boolean.getBoolean("goety_focuses.itest.client")) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (wait > 0) {
            wait--;
            return;
        }
        try {
            run(mc);
        } catch (Throwable t) {
            failures++;
            GoetyFocuses.LOGGER.error(TAG + "client scenario crashed at step " + step, t);
            finish(mc);
        }
    }

    private static void run(Minecraft mc) {
        switch (step) {
            case 0 -> {
                if (mc.getOverlay() != null || mc.screen == null) {
                    return; // still loading
                }
                log("loaded, screen {}", mc.screen.getClass().getSimpleName());
                mc.options.pauseOnLostFocus = false;
                checkMixins();
                GameRules rules = new GameRules();
                rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
                rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
                rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
                LevelSettings settings = new LevelSettings("itest", GameType.CREATIVE, false, Difficulty.PEACEFUL,
                        true, rules, WorldDataConfiguration.DEFAULT);
                mc.createWorldOpenFlows().createFreshLevel("itest", settings, new WorldOptions(1234L, false, false),
                        WorldPresets::createNormalWorldDimensions, mc.screen);
                log("creating world");
                step = 1;
            }
            case 1 -> {
                if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null || mc.screen != null) {
                    return;
                }
                log("in world");
                var server = mc.getSingleplayerServer();
                var uuid = mc.player.getUUID();
                server.execute(() -> setUpServer(server.getPlayerList().getPlayer(uuid)));
                step = 2;
            }
            case 2 -> {
                if (!(mc.player.getMainHandItem().getItem() instanceof FocusCaster)) {
                    if (++idle > 1200) {
                        fail("the wand never reached the client");
                        finish(mc);
                    }
                    return;
                }
                wait = 20;
                step = 3;
            }
            case 3 -> {
                mc.player.setYRot(0.0F);
                mc.player.setXRot(15.0F);
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                log("holding {}", mc.player.getMainHandItem());
                KeyMapping.set(mc.options.keyUse.getKey(), true);
                KeyMapping.click(mc.options.keyUse.getKey());
                wait = 40;
                step = 4;
            }
            case 4 -> {
                log("using: {} spell on hand {}", mc.player.isUsingItem(),
                        com.Polarice3.Goety.utils.WandUtil.getSpellOnHand(mc.player, InteractionHand.MAIN_HAND));
                shot(mc, "burrowing_first_person.png");
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                wait = 10;
                step = 5;
            }
            case 5 -> {
                shot(mc, "burrowing_third_person_back.png");
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                wait = 10;
                step = 6;
            }
            case 6 -> {
                shot(mc, "burrowing_third_person_front.png");
                KeyMapping.set(mc.options.keyUse.getKey(), false);
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                wait = 10;
                step = 7;
            }
            default -> finish(mc);
        }
    }

    /** A stone platform high up, a stone wall to dig at, a Thaumaturge wand with Burrowing. */
    private static void setUpServer(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        level.setDayTime(6000L);
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 8; dz++) {
                level.setBlockAndUpdate(STAND.offset(dx, -1, dz), Blocks.STONE.defaultBlockState());
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                level.setBlockAndUpdate(STAND.offset(dx, dy, 5), Blocks.STONE.defaultBlockState());
            }
        }
        player.teleportTo(level, STAND.getX() + 0.5, STAND.getY(), STAND.getZ() + 0.5, 0.0F, 15.0F);
        ItemStack wand = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("thaumaturge:wand")));
        ItemStack focus = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("goety:burrowing_focus")));
        ((FocusCaster) wand.getItem()).socketFocus(wand, focus);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        player.inventoryMenu.broadcastChanges();
        log("server set up, holding {}", player.getMainHandItem());
    }

    private static void checkMixins() {
        List<String> renderers = List.of("BurrowingLaserRenderer", "WaterJetRenderer", "PrismaBeamRenderer");
        for (String name : renderers) {
            try {
                Class<?> type = Class.forName("com.Polarice3.Goety.client.render." + name);
                boolean merged = false;
                for (Method method : type.getDeclaredMethods()) {
                    merged |= method.getName().endsWith("goetyFocuses$origin");
                }
                if (merged) {
                    log("beam origin mixin applied to {}", name);
                } else {
                    fail("beam origin mixin missing on " + name);
                }
            } catch (Throwable t) {
                failures++;
                GoetyFocuses.LOGGER.error(TAG + "FAIL loading " + name, t);
            }
        }
    }

    private static void shot(Minecraft mc, String name) {
        new File(mc.gameDirectory, "itest/screenshots").mkdirs();
        Screenshot.grab(new File(mc.gameDirectory, "itest"), name, mc.getMainRenderTarget(),
                message -> log("screenshot {}: {}", name, message.getString()));
    }

    private static void finish(Minecraft mc) {
        step = 99;
        GoetyFocuses.LOGGER.info(TAG + "CLIENT DONE failures={}", failures);
        mc.stop();
    }

    private static void fail(String message) {
        failures++;
        GoetyFocuses.LOGGER.error(TAG + "FAIL " + message);
    }

    private static void log(String format, Object... args) {
        GoetyFocuses.LOGGER.info(TAG + format, args);
    }
}
