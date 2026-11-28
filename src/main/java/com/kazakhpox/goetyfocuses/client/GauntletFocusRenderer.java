package com.kazakhpox.goetyfocuses.client;

import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;

/**
 * Caster's Gauntlet: the Goety focus case replaces the pulsing focus on the back of the hand, and
 * since the case is too small to show what is inside, the focus itself floats and turns beside it.
 * Coordinates are the gauntlet model's, in pixels (1/16 block); +Z points out of the back of the hand.
 */
public final class GauntletFocusRenderer {
    private static final float PX = 1.0F / 16.0F;
    /** Centre of Caster's Gauntlet's focus box (7..9, 3.5..5.5, 9.75..10.75). */
    private static final float CASE_X = 8.0F, CASE_Y = 4.5F, CASE_Z = 10.25F;
    /** Half-extents of the case: a little larger than the focus box it replaces. */
    private static final float CASE_HX = 1.3F, CASE_HY = 1.3F, CASE_HZ = 0.8F;
    /** Where the floating focus hovers, relative to the case centre: out from the back of the hand. */
    private static final float FLOAT_DZ = 4.0F, FLOAT_DY = 0.5F;
    private static final float FLOAT_SIZE = 3.5F;
    private static final float FLOAT_BOB = 0.35F;

    private GauntletFocusRenderer() {}

    public static void render(ItemStack gauntlet, PoseStack pose, MultiBufferSource buffers, int light) {
        ItemStack focus = ((FocusCaster) gauntlet.getItem()).socketedFocus(gauntlet);
        pose.pushPose();
        pose.translate(CASE_X * PX, CASE_Y * PX, CASE_Z * PX);
        FocusCase.drawCase(pose, buffers, CASE_HX * PX, CASE_HY * PX, CASE_HZ * PX, light);
        pose.translate(0.0F, FLOAT_DY * PX, FLOAT_DZ * PX);
        FocusCase.drawFocus(pose, buffers, focus, FLOAT_SIZE * PX, FLOAT_BOB * PX, light);
        pose.popPose();
    }
}
