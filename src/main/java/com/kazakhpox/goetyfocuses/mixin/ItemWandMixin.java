package com.kazakhpox.goetyfocuses.mixin;

import com.kazakhpox.goetyfocuses.GoetyCasting;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * When a Goety focus is socketed, a Thaumaturge caster behaves like Goety's dark wand: casting,
 * charging, channelling and release are all delegated to it, with vis as the fuel.
 */
@Mixin(value = ItemWand.class, remap = false)
public abstract class ItemWandMixin extends Item {
    private ItemWandMixin(Item.Properties properties) {
        super(properties);
    }

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$use(Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        ItemStack stack = player.getItemInHand(hand);
        if (GoetyCasting.hasGoetyFocus(stack)) {
            cir.setReturnValue(GoetyCasting.with(stack, () -> GoetyCasting.wand().use(level, player, hand)));
        }
    }

    @Inject(method = "onUseTick", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$tick(Level level, LivingEntity entity, ItemStack stack, int remaining, CallbackInfo ci) {
        if (GoetyCasting.hasGoetyFocus(stack)) {
            GoetyCasting.run(stack, () -> GoetyCasting.wand().onUseTick(level, entity, stack, remaining));
            ci.cancel();
        }
    }

    @Inject(method = "releaseUsing", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$release(ItemStack stack, Level level, LivingEntity entity, int remaining, CallbackInfo ci) {
        if (GoetyCasting.hasGoetyFocus(stack)) {
            GoetyCasting.run(stack, () -> GoetyCasting.wand().releaseUsing(stack, level, entity, remaining));
            ci.cancel();
        }
    }

    @Inject(method = "getUseDuration", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$duration(ItemStack stack, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        if (GoetyCasting.hasGoetyFocus(stack)) {
            cir.setReturnValue(GoetyCasting.wand().getUseDuration(stack, entity));
        }
    }

    @Inject(method = "getUseAnimation", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$anim(ItemStack stack, CallbackInfoReturnable<UseAnim> cir) {
        if (GoetyCasting.hasGoetyFocus(stack)) {
            cir.setReturnValue(GoetyCasting.wand().getUseAnimation(stack));
        }
    }

    /** ItemWand does not override this; Goety finishes instant and charged spells here. */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (GoetyCasting.hasGoetyFocus(stack)) {
            return GoetyCasting.with(stack, () -> GoetyCasting.wand().finishUsingItem(stack, level, entity));
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
