package com.kazakhpox.goetyfocuses.client;

import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Vector3f;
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

    /** First person, gauntlet lowered: how far the focus floats from the case towards the screen centre. */
    private static final float IDLE_VIEW_DISTANCE = 0.14F;

    public static void render(ItemStack gauntlet, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers,
            int light) {
        ItemStack focus = ((FocusCaster) gauntlet.getItem()).socketedFocus(gauntlet);
        pose.pushPose();
        pose.translate(CASE_X * PX, CASE_Y * PX, CASE_Z * PX);
        FocusCase.drawCase(pose, buffers, CASE_HX * PX, CASE_HY * PX, CASE_HZ * PX, light);
        if (ctx.firstPerson() && !isCasting()) {
            floatInView(pose, buffers, focus, light);
        } else {
            // Raised for casting, third person, inventory: hover out from the back of the hand.
            pose.translate(0.0F, FLOAT_DY * PX, FLOAT_DZ * PX);
            FocusCase.drawFocus(pose, buffers, focus, FLOAT_SIZE * PX, FLOAT_BOB * PX, light);
        }
        pose.popPose();
    }

    private static boolean isCasting() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.player.isUsingItem();
    }

    /**
     * With the gauntlet lowered, "out of the back of the hand" points off screen. The pose here is
     * camera space (camera at the origin looking down -Z), so place the focus from the case towards
     * the middle of the screen instead, upright, whatever pose the hand is in.
     */
    private static void floatInView(PoseStack pose, MultiBufferSource buffers, ItemStack focus, int light) {
        Matrix4f m = pose.last().pose();
        Vector3f caseInView = m.transformPosition(new Vector3f());
        float modelScale = m.getScale(new Vector3f()).x;
        Vector3f towardsCentre = new Vector3f(-caseInView.x, -caseInView.y, 0.0F);
        if (towardsCentre.lengthSquared() > 1.0E-6F) {
            towardsCentre.normalize(IDLE_VIEW_DISTANCE);
        }
        pose.pushPose();
        pose.setIdentity();
        pose.translate(caseInView.x + towardsCentre.x, caseInView.y + towardsCentre.y, caseInView.z);
        FocusCase.drawFocus(pose, buffers, focus, FLOAT_SIZE * PX * modelScale, FLOAT_BOB * PX * modelScale, light);
        pose.popPose();
    }
}
