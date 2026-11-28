package com.kazakhpox.goetyfocuses.client;

import com.kazakhpox.goetyfocuses.GoetyFocuses;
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

/** Shared drawing for the Dark Wand style focus case and the turning focus item. */
public final class FocusCase {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(GoetyFocuses.MODID, "textures/item/focus_case.png");
    private static final RenderType CASE_TYPE = CaseRenderType.of(TEXTURE);
    private static final float DEGREES_PER_TICK = 3.0F;
    private static final float BOB_SPEED = 0.1F;

    private FocusCase() {}

    public static float ticks() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? 0.0F : mc.player.tickCount + mc.getTimer().getGameTimeDeltaPartialTick(false);
    }

    /** The translucent case: a box of half-extents hx, hy, hz around the current origin. */
    public static void drawCase(PoseStack pose, MultiBufferSource buffers, float hx, float hy, float hz, int light) {
        VertexConsumer vc = buffers.getBuffer(CASE_TYPE);
        PoseStack.Pose p = pose.last();
        quad(p, vc, light, 0, 0, -1, hx, -hy, -hz, -hx, -hy, -hz, -hx, hy, -hz, hx, hy, -hz);
        quad(p, vc, light, 0, 0, 1, -hx, -hy, hz, hx, -hy, hz, hx, hy, hz, -hx, hy, hz);
        quad(p, vc, light, -1, 0, 0, -hx, -hy, -hz, -hx, -hy, hz, -hx, hy, hz, -hx, hy, -hz);
        quad(p, vc, light, 1, 0, 0, hx, -hy, hz, hx, -hy, -hz, hx, hy, -hz, hx, hy, hz);
        quad(p, vc, light, 0, 1, 0, -hx, hy, hz, hx, hy, hz, hx, hy, -hz, -hx, hy, -hz);
        quad(p, vc, light, 0, -1, 0, -hx, -hy, -hz, hx, -hy, -hz, hx, -hy, hz, -hx, -hy, hz);
    }

    /**
     * The focus item, turning around the current Y axis and bobbing by {@code bob} units.
     * {@code size} is the item's edge in the current units.
     */
    public static void drawFocus(PoseStack pose, MultiBufferSource buffers, ItemStack focus, float size, float bob,
            int light) {
        float ticks = ticks();
        Minecraft mc = Minecraft.getInstance();
        pose.pushPose();
        pose.translate(0.0F, (float) Math.sin(ticks * BOB_SPEED) * bob, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(ticks * DEGREES_PER_TICK));
        pose.scale(size, size, size);
        mc.getItemRenderer().renderStatic(focus, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                pose, buffers, mc.level, 0);
        pose.popPose();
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
        vc.addVertex(pose, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, nx, ny, nz);
    }
}
