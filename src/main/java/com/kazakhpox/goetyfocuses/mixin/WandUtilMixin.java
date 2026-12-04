package com.kazakhpox.goetyfocuses.mixin;

import com.Polarice3.Goety.api.magic.ISpell;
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
 * Outside a cast, {@code getSpell} also reports the Goety spell of a Thaumaturge caster in use:
 * Goety checks it every player tick (Burrowing keeps its mining progress only while it is held)
 * and on the client (Burrowing laser, beams).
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

    @Inject(method = "getSpell(Lnet/minecraft/world/entity/LivingEntity;)Lcom/Polarice3/Goety/api/magic/ISpell;",
            at = @At("RETURN"), cancellable = true)
    private static void goetyFocuses$spell(LivingEntity entity, CallbackInfoReturnable<ISpell> cir) {
        if (cir.getReturnValue() != null || entity == null || !entity.isUsingItem()) {
            return;
        }
        ItemStack used = entity.getUseItem();
        if (GoetyBridge.hasGoetyFocus(used)) {
            ISpell spell = GoetyBridge.spellOf(((FocusCaster) used.getItem()).socketedFocus(used));
            if (spell != null) {
                cir.setReturnValue(spell);
            }
        }
    }

    /** The spell "on" a hand: Goety's beam renderers pick the casting hand with this. */
    @Inject(method = "getSpellOnHand", at = @At("RETURN"), cancellable = true)
    private static void goetyFocuses$spellOnHand(LivingEntity entity, net.minecraft.world.InteractionHand hand,
            CallbackInfoReturnable<ISpell> cir) {
        if (cir.getReturnValue() != null || entity == null || hand == null) {
            return;
        }
        ItemStack stack = entity.getItemInHand(hand);
        if (GoetyBridge.hasGoetyFocus(stack)) {
            ISpell spell = GoetyBridge.spellOf(((FocusCaster) stack.getItem()).socketedFocus(stack));
            if (spell != null) {
                cir.setReturnValue(spell);
            }
        }
    }

    private static boolean holds(LivingEntity entity, ItemStack caster) {
        return entity.getMainHandItem() == caster || entity.getOffhandItem() == caster;
    }
}
