package com.kazakhpox.goetyfocuses.mixin;

import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.kazakhpox.goetyfocuses.ThaumaturgeOnGoetyWand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A Goety wand's focus slot also takes Thaumaturge foci. */
@Mixin(value = SoulUsingItemHandler.class, remap = false)
public abstract class GoetyFocusSlotsMixin {
    @Inject(method = "isItemValid", at = @At("RETURN"), cancellable = true)
    private void goetyFocuses$thaumaturgeFocus(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() && ThaumaturgeOnGoetyWand.isThaumaturgeFocus(stack)) {
            cir.setReturnValue(true);
        }
    }
}
