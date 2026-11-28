package com.kazakhpox.goetyfocuses.mixin;

import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.kazakhpox.goetyfocuses.ThaumaturgeOnGoetyWand;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Goety's Dark Wand and staves cast a socketed Thaumaturge focus with Thaumaturge's engine. */
@Mixin(value = DarkWand.class, remap = false)
public abstract class DarkWandMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$use(Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        if (!ThaumaturgeOnGoetyWand.focusOf(player.getItemInHand(hand)).isEmpty()) {
            cir.setReturnValue(ThaumaturgeOnGoetyWand.use(level, player, hand));
        }
    }

    @Inject(method = "onUseTick", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$tick(Level level, LivingEntity entity, ItemStack stack, int remaining, CallbackInfo ci) {
        if (!ThaumaturgeOnGoetyWand.focusOf(stack).isEmpty()) {
            ThaumaturgeOnGoetyWand.tick(level, entity, stack, remaining);
            ci.cancel();
        }
    }

    @Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$release(ItemStack stack, Level level, LivingEntity entity, int remaining, CallbackInfo ci) {
        if (!ThaumaturgeOnGoetyWand.focusOf(stack).isEmpty()) {
            ThaumaturgeOnGoetyWand.release(level, entity, stack, remaining);
            ci.cancel();
        }
    }

    @Inject(method = "finishUsingItem", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$finish(ItemStack stack, Level level, LivingEntity entity,
            CallbackInfoReturnable<ItemStack> cir) {
        if (!ThaumaturgeOnGoetyWand.focusOf(stack).isEmpty()) {
            cir.setReturnValue(stack);
        }
    }

    @Inject(method = "getUseDuration", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$duration(ItemStack stack, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        if (!ThaumaturgeOnGoetyWand.focusOf(stack).isEmpty()) {
            cir.setReturnValue(ThaumaturgeOnGoetyWand.USE_DURATION);
        }
    }

    @Inject(method = "getUseAnimation", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$anim(ItemStack stack, CallbackInfoReturnable<UseAnim> cir) {
        if (!ThaumaturgeOnGoetyWand.focusOf(stack).isEmpty()) {
            cir.setReturnValue(UseAnim.BOW);
        }
    }
}
