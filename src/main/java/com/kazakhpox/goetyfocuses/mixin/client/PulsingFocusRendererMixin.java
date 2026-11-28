package com.kazakhpox.goetyfocuses.mixin.client;

import com.kazakhpox.goetyfocuses.GoetyBridge;
import com.kazakhpox.goetyfocuses.client.GauntletFocusRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces Caster's Gauntlet's pulsing focus with the Goety focus case when a Goety focus is socketed. */
@Mixin(targets = "com.bocha.castersgauntlet.client.PulsingFocusRenderer", remap = false)
public abstract class PulsingFocusRendererMixin {
    private static ItemStack goetyFocuses$stack = ItemStack.EMPTY;
    private static int goetyFocuses$light;
    private static ItemDisplayContext goetyFocuses$ctx = ItemDisplayContext.NONE;

    @Shadow
    private static void drawFocus(PoseStack pose, MultiBufferSource buffers, int color, int overlay, boolean left) {
        throw new AssertionError();
    }

    @Inject(method = "renderByItem", at = @At("HEAD"))
    private void goetyFocuses$remember(ItemStack stack, ItemDisplayContext ctx, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        goetyFocuses$stack = stack;
        goetyFocuses$light = light;
        goetyFocuses$ctx = ctx;
    }

    @Redirect(method = "renderByItem", at = @At(value = "INVOKE",
            target = "Lcom/bocha/castersgauntlet/client/PulsingFocusRenderer;drawFocus(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIZ)V"))
    private void goetyFocuses$drawFocus(PoseStack pose, MultiBufferSource buffers, int color, int overlay, boolean left) {
        if (GoetyBridge.hasGoetyFocus(goetyFocuses$stack)) {
            GauntletFocusRenderer.render(goetyFocuses$stack, goetyFocuses$ctx, pose, buffers, goetyFocuses$light);
        } else {
            drawFocus(pose, buffers, color, overlay, left);
        }
    }
}
