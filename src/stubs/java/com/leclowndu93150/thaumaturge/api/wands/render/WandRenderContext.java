package com.leclowndu93150.thaumaturge.api.wands.render;
import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
public final class WandRenderContext {
    public ItemStack stack() { throw new AssertionError(); }
    public WandCap cap() { throw new AssertionError(); }
    public WandRod rod() { throw new AssertionError(); }
    public boolean sceptre() { throw new AssertionError(); }
    public int focusColor() { throw new AssertionError(); }
    public PoseStack poseStack() { throw new AssertionError(); }
    public MultiBufferSource buffers() { throw new AssertionError(); }
    public int light() { throw new AssertionError(); }
    public int overlay() { throw new AssertionError(); }
    public ItemDisplayContext displayContext() { throw new AssertionError(); }
    public boolean firstPersonHand() { throw new AssertionError(); }
    public void renderDefault() { throw new AssertionError(); }
}
