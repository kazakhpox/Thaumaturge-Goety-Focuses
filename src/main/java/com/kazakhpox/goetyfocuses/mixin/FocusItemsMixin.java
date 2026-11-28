package com.kazakhpox.goetyfocuses.mixin;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.kazakhpox.goetyfocuses.GoetyCasting;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Thaumaturge's focus gate: the radial menu, focus pouch, HUD and renderer all ask it. */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.spell.item.FocusItems", remap = false)
public abstract class FocusItemsMixin {
    @Inject(method = "isFocus", at = @At("HEAD"), cancellable = true)
    private static void goetyFocuses$isFocus(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!stack.isEmpty() && stack.getItem() instanceof IFocus) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "color", at = @At("HEAD"), cancellable = true)
    private static void goetyFocuses$color(ItemStack focus, HolderLookup.Provider registries,
            CallbackInfoReturnable<Integer> cir) {
        if (focus.getItem() instanceof IFocus) {
            cir.setReturnValue(GoetyCasting.colorFor(focus));
        }
    }
}
