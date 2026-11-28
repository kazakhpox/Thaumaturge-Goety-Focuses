package com.kazakhpox.goetyfocuses.client;

import com.kazakhpox.goetyfocuses.GoetyFocuses;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EvokerFangsModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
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
    /** How the focus turns: around the vertical axis (wand), or in its own plane facing out (gauntlet). */
    public enum Spin { UPRIGHT, FACE }

    public static void drawFocus(PoseStack pose, MultiBufferSource buffers, ItemStack focus, float size, float bob,
            int light) {
        drawFocus(pose, buffers, focus, size, bob, light, Spin.UPRIGHT);
    }

    public static void drawFocus(PoseStack pose, MultiBufferSource buffers, ItemStack focus, float size, float bob,
            int light, Spin axis) {
        float ticks = ticks();
        FocusDisplays.Display display = FocusDisplays.of(focus);
        boolean spin = display == null || display.spin();
        float scale = display == null ? 1.0F : display.scale();
        pose.pushPose();
        pose.translate(0.0F, (float) Math.sin(ticks * BOB_SPEED) * bob, 0.0F);
        if (spin) {
            pose.mulPose((axis == Spin.FACE ? Axis.ZP : Axis.YP).rotationDegrees(ticks * DEGREES_PER_TICK));
        }
        pose.scale(size * scale, size * scale, size * scale);
        Minecraft mc = Minecraft.getInstance();
        if (display instanceof FocusDisplays.FangsDisplay fangs) {
            drawFangs(pose, buffers, fangs, ticks, light);
        } else {
            ItemStack shown = display instanceof FocusDisplays.ItemDisplay item ? item.stack() : focus;
            mc.getItemRenderer().renderStatic(shown, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY,
                    pose, buffers, mc.level, 0);
        }
        pose.popPose();
    }

    private static EvokerFangsModel<Entity> fangsModel;
    private static final float CHOMP_SPEED = 0.25F;
    private static final float FANGS_FIT = 1.0F / 1.625F;
    private static final float FANGS_CENTRE = 23.0F / 16.0F;

    /** Evoker-style fangs, fully risen and snapping, fitted into a unit box around the origin. */
    private static void drawFangs(PoseStack pose, MultiBufferSource buffers, FocusDisplays.FangsDisplay fangs,
            float ticks, int light) {
        if (fangsModel == null) {
            fangsModel = new EvokerFangsModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.EVOKER_FANGS));
        }
        ModelPart root = fangsModel.root();
        ModelPart base = root.getChild("base");
        ModelPart upper = root.getChild("upper_jaw");
        ModelPart lower = root.getChild("lower_jaw");
        float open = Math.abs(Mth.sin(ticks * CHOMP_SPEED));
        upper.zRot = Mth.PI - open * 0.35F * Mth.PI;
        lower.zRot = Mth.PI + open * 0.35F * Mth.PI;
        // Fully risen, the model spans y 10..36 px (y down): 1.625 blocks, centred at 23 px.
        // Flip it upright, centre it and fit it into the unit box.
        base.y = upper.y = lower.y = 24.0F;
        pose.pushPose();
        pose.scale(FANGS_FIT, FANGS_FIT, FANGS_FIT);
        pose.translate(0.0F, FANGS_CENTRE, 0.0F);
        pose.scale(-1.0F, -1.0F, 1.0F);
        fangsModel.renderToBuffer(pose, buffers.getBuffer(fangsModel.renderType(fangs.texture())), light,
                OverlayTexture.NO_OVERLAY, -1);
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
