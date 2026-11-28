package com.kazakhpox.goetyfocuses.mixin.client;

import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.kazakhpox.goetyfocuses.GoetyBags;
import com.leclowndu93150.thaumaturge.content.spell.item.FocusItems;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Thaumaturge's focus radial menu also lists the foci in the player's Goety focus bag. */
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.casters.RadialFocusOverlay", remap = false)
public abstract class RadialFocusOverlayMixin {
    @Shadow
    private void addEntry(String key, int slot, ItemStack stack) {
        throw new AssertionError();
    }

    @Inject(method = "getFociInfo", at = @At("TAIL"))
    private void goetyFocuses$goetyBag(Minecraft mc, CallbackInfo ci) {
        if (mc.player == null) {
            return;
        }
        ItemStack bag = GoetyBags.goetyBag(mc.player);
        if (bag.isEmpty()) {
            return;
        }
        FocusBagItemHandler handler = FocusBagItemHandler.get(bag);
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack focus = handler.getStackInSlot(slot);
            if (GoetyBags.isAnyFocus(focus)) {
                String key = FocusItems.sortKey(focus);
                if (key != null) {
                    addEntry(key, GoetyBags.RADIAL_SLOT_BASE + slot, focus);
                }
            }
        }
    }
}
