package com.kazakhpox.goetyfocuses.mixin;

import com.Polarice3.Goety.utils.WandUtil;
import com.kazakhpox.goetyfocuses.GoetyBridge;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * While a Goety spell runs from a Thaumaturge caster, Goety's "wand in hand" lookups find that
 * caster and its focus: crouch abilities (Spell.isShifting) and focus enchantments then work.
 */
@Mixin(value = WandUtil.class, remap = false)
public abstract class WandUtilMixin {
    @Inject(method = "findWand", at = @At("RETURN"), cancellable = true)
    private static void goetyFocuses$wand(LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack caster = GoetyBridge.castingFrom();
        if (caster != null && cir.getReturnValue().isEmpty() && holds(entity, caster)) {
            cir.setReturnValue(caster);
        }
    }

    @Inject(method = "findFocus", at = @At("RETURN"), cancellable = true)
    private static void goetyFocuses$focus(LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack caster = GoetyBridge.castingFrom();
        if (caster != null && cir.getReturnValue().isEmpty() && holds(entity, caster)
                && caster.getItem() instanceof FocusCaster fc) {
            cir.setReturnValue(fc.socketedFocus(caster));
        }
    }

    private static boolean holds(LivingEntity entity, ItemStack caster) {
        return entity.getMainHandItem() == caster || entity.getOffhandItem() == caster;
    }
}
