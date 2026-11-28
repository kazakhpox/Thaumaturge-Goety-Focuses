package com.kazakhpox.goetyfocuses.mixin;

import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.kazakhpox.goetyfocuses.GoetyBags;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Goety's focus menu and swap see the Goety bag and the Thaumaturge pouch as one bag. */
@Mixin(value = FocusBagItemHandler.class, remap = false)
public abstract class FocusBagItemHandlerMixin {
    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private static void goetyFocuses$combined(ItemStack stack, CallbackInfoReturnable<FocusBagItemHandler> cir) {
        FocusBagItemHandler combined = GoetyBags.combined(stack);
        if (combined != null) {
            cir.setReturnValue(combined);
        }
    }
}
