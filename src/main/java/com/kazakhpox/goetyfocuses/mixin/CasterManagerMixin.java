package com.kazakhpox.goetyfocuses.mixin;

import com.kazakhpox.goetyfocuses.GoetyBags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Thaumaturge's focus swap also takes foci from the player's Goety focus bag. */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.casters.CasterManager", remap = false)
public abstract class CasterManagerMixin {
    @Inject(method = "changeFocus", at = @At("HEAD"), cancellable = true)
    private static void goetyFocuses$fromGoetyBag(ItemStack casterStack, Level level, Player player, String focusKey,
            CallbackInfo ci) {
        if (!level.isClientSide() && GoetyBags.swapFromBag(casterStack, player, focusKey)) {
            ci.cancel();
        }
    }
}
