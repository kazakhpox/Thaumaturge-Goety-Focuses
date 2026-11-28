package com.leclowndu93150.thaumaturge.client.model;
import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
public final class WandItemSpecialRenderer {
    public record WandArg(WandCap cap, WandRod rod, boolean sceptre, boolean hasFocus, int focusColor) {}
    public static float tipModelY(WandArg arg) { throw new AssertionError(); }
    public static void submitParts(WandArg arg, PoseStack pose, MultiBufferSource buffers, int light, boolean firstPersonHand) {
        throw new AssertionError();
    }
}
