package com.kazakhpox.goetyfocuses.mixin;

import com.Polarice3.Goety.utils.SEHelper;
import com.kazakhpox.goetyfocuses.GoetyCasting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** During a cast from a Thaumaturge caster, soul energy checks and payments use vis instead. */
@Mixin(value = SEHelper.class, remap = false)
public abstract class SEHelperMixin {
    @Inject(method = "getSoulsAmount", at = @At("HEAD"), cancellable = true)
    private static void goetyFocuses$has(Player player, int souls, CallbackInfoReturnable<Boolean> cir) {
        ItemStack caster = GoetyCasting.activeCaster();
        if (caster != null) {
            cir.setReturnValue(GoetyCasting.payVis(caster, player, souls, false));
        }
    }

    @Inject(method = "decreaseSouls", at = @At("HEAD"), cancellable = true)
    private static void goetyFocuses$pay(Player player, int souls, CallbackInfo ci) {
        ItemStack caster = GoetyCasting.activeCaster();
        if (caster != null) {
            GoetyCasting.payVis(caster, player, souls, true);
            ci.cancel();
        }
    }

    @Inject(method = "decreaseSoulsNoDiscount", at = @At("HEAD"), cancellable = true)
    private static void goetyFocuses$payNoDiscount(Player player, int souls, CallbackInfo ci) {
        ItemStack caster = GoetyCasting.activeCaster();
        if (caster != null) {
            GoetyCasting.payVis(caster, player, souls, true);
            ci.cancel();
        }
    }
}
