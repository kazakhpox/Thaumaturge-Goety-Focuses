package com.kazakhpox.goetyfocuses.mixin;

import com.Vivideru.Goety.common.items.magic.FocusBagBinding;
import com.leclowndu93150.thaumaturge.content.casters.FocusPouchItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Goety accepts Thaumaturge's focus pouch as a focus bag (its contents come from PouchFocusBag). */
@Mixin(value = FocusBagBinding.class, remap = false)
public abstract class FocusBagBindingMixin {
    @Inject(method = "isFocusContainer", at = @At("HEAD"), cancellable = true)
    private static void goetyFocuses$pouch(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.getItem() instanceof FocusPouchItem) {
            cir.setReturnValue(true);
        }
    }
}
