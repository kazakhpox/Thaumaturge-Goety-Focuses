package com.kazakhpox.goetyfocuses.client;

import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;

/**
 * Caster's Gauntlet: the Goety focus case replaces the pulsing focus on the back of the hand, with
 * the focus lying flat inside it, facing out and turning in its own plane. Coordinates are the gauntlet model's, in pixels;
 * +Z points out of the back of the hand.
 */
public final class GauntletFocusRenderer {
    private static final float PX = 1.0F / 16.0F;
    /** The case is exactly Caster's Gauntlet's focus box: 7..9, 3.5..5.5, 9.75..10.75. */
    private static final float CASE_X = 8.0F, CASE_Y = 4.5F, CASE_Z = 10.25F;
    private static final float CASE_HX = 1.0F, CASE_HY = 1.0F, CASE_HZ = 0.5F;
    /** Edge of the focus lying in the case, facing out of the hand. */
    private static final float FOCUS_SIZE = 1.8F;

    private GauntletFocusRenderer() {}

    public static void render(ItemStack gauntlet, PoseStack pose, MultiBufferSource buffers, int light) {
        ItemStack focus = ((FocusCaster) gauntlet.getItem()).socketedFocus(gauntlet);
        pose.pushPose();
        pose.translate(CASE_X * PX, CASE_Y * PX, CASE_Z * PX);
        // Lying flat in the case, facing out of the back of the hand, turning in its own plane.
        FocusCase.drawFocus(pose, buffers, focus, FOCUS_SIZE * PX, 0.0F, light, FocusCase.Spin.FACE);
        FocusCase.drawCase(pose, buffers, CASE_HX * PX, CASE_HY * PX, CASE_HZ * PX, light);
        pose.popPose();
    }
}
