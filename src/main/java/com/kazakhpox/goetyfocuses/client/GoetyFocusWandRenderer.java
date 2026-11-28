package com.kazakhpox.goetyfocuses.client;

import com.kazakhpox.goetyfocuses.GoetyBridge;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.wands.render.WandRenderContext;
import com.leclowndu93150.thaumaturge.api.wands.render.WandRenderers;
import com.leclowndu93150.thaumaturge.client.model.WandItemSpecialRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;

/**
 * Draws a socketed Goety focus on a Thaumaturge wand the way Goety's Dark Wand shows it: a
 * translucent, purple-framed case at the tip, with the focus itself turning inside.
 */
public final class GoetyFocusWandRenderer {
    private static final float PX = 1.0F / 16.0F;
    /** Thaumaturge's focus box: 6 px tall at scale 0.5 (wand), 0.5525 x 0.525 lifted (staff). */
    private static final float STAFF_MODEL_SHIFT = 0.2F;
    private static final float STAFF_FOCUS_LIFT = -0.0475F;
    /** Case edge, in pixels of the wand model. */
    private static final float WAND_CASE = 4.0F;
    private static final float STAFF_CASE = 4.5F;
    /** The turning focus fills this share of the case. */
    private static final float FOCUS_FILL = 0.8F;
    private static final float BOB_PX = 0.25F;

    private GoetyFocusWandRenderer() {}

    public static void register() {
        WandRenderers.register(100, ctx -> GoetyBridge.hasGoetyFocus(ctx.stack()), GoetyFocusWandRenderer::render);
    }

    private static void render(WandRenderContext ctx) {
        PoseStack pose = ctx.poseStack();
        MultiBufferSource buffers = ctx.buffers();
        // The wand without Thaumaturge's own coloured focus box: the case takes its place.
        WandItemSpecialRenderer.submitParts(
                new WandItemSpecialRenderer.WandArg(ctx.cap(), ctx.rod(), ctx.sceptre(), false, ctx.focusColor()),
                pose, buffers, ctx.light(), ctx.firstPersonHand());

        ItemStack focus = ((FocusCaster) ctx.stack().getItem()).socketedFocus(ctx.stack());
        boolean staff = ctx.rod().staff();
        float edge = (staff ? STAFF_CASE : WAND_CASE) * PX;
        // The model is flipped (tip towards -Y); the case sits on the tip, centred half an edge out.
        float centreY = (staff ? STAFF_MODEL_SHIFT + STAFF_FOCUS_LIFT : 0.0F) - edge / 2.0F;
        pose.pushPose();
        pose.translate(0.0F, centreY, 0.0F);
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(180.0F)); // undo the wand model flip
        FocusCase.drawFocus(pose, buffers, focus, edge * FOCUS_FILL, BOB_PX * PX, ctx.light());
        pose.popPose();
        FocusCase.drawCase(pose, buffers, edge / 2.0F, edge / 2.0F, edge / 2.0F, ctx.light());
        pose.popPose();
    }
}
