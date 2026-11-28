package com.kazakhpox.goetyfocuses.client;

import com.kazakhpox.goetyfocuses.GoetyBridge;
import com.kazakhpox.goetyfocuses.GoetyFocuses;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.wands.render.WandRenderContext;
import com.leclowndu93150.thaumaturge.api.wands.render.WandRenderers;
import com.leclowndu93150.thaumaturge.client.model.WandItemSpecialRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Draws a socketed Goety focus on a Thaumaturge wand the way Goety's Dark Wand shows it: a
 * translucent, purple-framed case at the tip, with the focus itself turning inside.
 */
public final class GoetyFocusWandRenderer {
    private static final ResourceLocation CASE =
            ResourceLocation.fromNamespaceAndPath(GoetyFocuses.MODID, "textures/item/focus_case.png");
    private static final float PX = 1.0F / 16.0F;
    /** Thaumaturge's focus box: 6 px tall at scale 0.5 (wand), 0.5525 x 0.525 lifted (staff). */
    private static final float STAFF_MODEL_SHIFT = 0.2F;
    private static final float STAFF_FOCUS_LIFT = -0.0475F;
    /** Case edge, in pixels of the wand model. */
    private static final float WAND_CASE = 4.0F;
    private static final float STAFF_CASE = 4.5F;
    /** The turning focus fills this share of the case. */
    private static final float FOCUS_FILL = 0.8F;
    private static final float DEGREES_PER_TICK = 3.0F;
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
        float ticks = ticks();

        pose.pushPose();
        pose.translate(0.0F, centreY, 0.0F);

        // Turning focus inside the case.
        pose.pushPose();
        pose.translate(0.0F, (float) Math.sin(ticks * 0.1F) * BOB_PX * PX, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F)); // undo the wand model flip
        pose.mulPose(Axis.YP.rotationDegrees(ticks * DEGREES_PER_TICK));
        float size = edge * FOCUS_FILL;
        pose.scale(size, size, size);
        Minecraft mc = Minecraft.getInstance();
        mc.getItemRenderer().renderStatic(focus, ItemDisplayContext.FIXED, ctx.light(), OverlayTexture.NO_OVERLAY,
                pose, buffers, mc.level, 0);
        pose.popPose();

        // Translucent case around it.
        VertexConsumer vc = buffers.getBuffer(RenderType.entityTranslucent(CASE));
        cube(pose.last(), vc, edge / 2.0F, ctx.light());
        pose.popPose();
    }

    private static float ticks() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? 0.0F : mc.player.tickCount + mc.getTimer().getGameTimeDeltaPartialTick(false);
    }

    /** An axis-aligned cube of half-size {@code h} around the origin, the full texture on every face. */
    private static void cube(PoseStack.Pose pose, VertexConsumer vc, float h, int light) {
        // north (-Z)
        quad(pose, vc, light, 0, 0, -1, h, -h, -h, -h, -h, -h, -h, h, -h, h, h, -h);
        // south (+Z)
        quad(pose, vc, light, 0, 0, 1, -h, -h, h, h, -h, h, h, h, h, -h, h, h);
        // west (-X)
        quad(pose, vc, light, -1, 0, 0, -h, -h, -h, -h, -h, h, -h, h, h, -h, h, -h);
        // east (+X)
        quad(pose, vc, light, 1, 0, 0, h, -h, h, h, -h, -h, h, h, -h, h, h, h);
        // up (+Y)
        quad(pose, vc, light, 0, 1, 0, -h, h, h, h, h, h, h, h, -h, -h, h, -h);
        // down (-Y)
        quad(pose, vc, light, 0, -1, 0, -h, -h, -h, h, -h, -h, h, -h, h, -h, -h, h);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer vc, int light, float nx, float ny, float nz,
            float x0, float y0, float z0, float x1, float y1, float z1,
            float x2, float y2, float z2, float x3, float y3, float z3) {
        vertex(pose, vc, light, nx, ny, nz, x0, y0, z0, 0, 1);
        vertex(pose, vc, light, nx, ny, nz, x1, y1, z1, 1, 1);
        vertex(pose, vc, light, nx, ny, nz, x2, y2, z2, 1, 0);
        vertex(pose, vc, light, nx, ny, nz, x3, y3, z3, 0, 0);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer vc, int light, float nx, float ny, float nz,
            float x, float y, float z, float u, float v) {
        vc.addVertex(pose, x, y, z)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
