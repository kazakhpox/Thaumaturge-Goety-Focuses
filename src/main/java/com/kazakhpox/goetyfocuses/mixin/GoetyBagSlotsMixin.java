package com.kazakhpox.goetyfocuses.mixin;

import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.kazakhpox.goetyfocuses.ThaumaturgeOnGoetyWand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Goety focus bags and packs also hold Thaumaturge foci. */
@Mixin(value = FocusBagItemHandler.class, remap = false)
public abstract class GoetyBagSlotsMixin {
    @Inject(method = "isItemValid", at = @At("RETURN"), cancellable = true)
    private void goetyFocuses$thaumaturgeFocus(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && ThaumaturgeOnGoetyWand.isThaumaturgeFocus(stack)) {
            cir.setReturnValue(true);
        }
    }
}
