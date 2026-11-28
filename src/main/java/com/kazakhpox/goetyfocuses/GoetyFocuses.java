package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.items.magic.IWand;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPartKind;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.slf4j.Logger;

/**
 * Lets Goety magic foci be socketed into Thaumaturge wands, staves, sceptres and Caster's
 * Gauntlets. Each Goety focus is interpreted as a Thaumaturge spell (see {@link GoetyBridge}),
 * so Thaumaturge's own casting runs it and charges vis instead of soul energy.
 */
@Mod(GoetyFocuses.MODID)
public final class GoetyFocuses {
    public static final String MODID = "goety_focuses";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<SpellBehaviorType<?>> BEHAVIORS =
            DeferredRegister.create(SpellBehaviorType.REGISTRY_KEY, MODID);
    /** The effect behaviour all {@code goety_focuses:<school>} spell parts use. */
    public static final DeferredHolder<SpellBehaviorType<?>, SpellBehaviorType<GoetySpellBehavior>> GOETY_SPELL =
            BEHAVIORS.register("goety_spell",
                    () -> new SpellBehaviorType<>(SpellPartKind.EFFECT, MapCodec.unit(GoetySpellBehavior.INSTANCE)));

    public GoetyFocuses(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        BEHAVIORS.register(modBus);
        modBus.addListener(this::registerCapabilities);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) ->
                    com.kazakhpox.goetyfocuses.client.GoetyFocusWandRenderer.register());
            modBus.addListener((net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent e) ->
                    e.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)
                            com.kazakhpox.goetyfocuses.client.FocusDisplays::reload));
        }
    }

    /**
     * Goety reads a caster's focus through its item-handler capability. Every Thaumaturge caster
     * gets a handler backed by its own focus socket, so Goety sees the socketed focus.
     */
    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        int count = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof FocusCaster && !(item instanceof IWand)) {
                event.registerItem(Capabilities.ItemHandler.ITEM, (stack, ctx) -> new SocketFocusHandler(stack), item);
                count++;
            }
        }
        LOGGER.info("Goety foci enabled on {} Thaumaturge casters", count);
        // Goety's focus radial menu and swap can use Thaumaturge's focus pouch as a focus bag.
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof com.leclowndu93150.thaumaturge.content.casters.FocusPouchItem) {
                event.registerItem(Capabilities.ItemHandler.ITEM, (stack, ctx) -> new PouchFocusBag(stack), item);
            }
        }
    }
}
