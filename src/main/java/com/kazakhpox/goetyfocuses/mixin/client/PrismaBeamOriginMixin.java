package com.kazakhpox.goetyfocuses.mixin.client;

import com.Polarice3.Goety.client.render.PrismaBeamRenderer;
import com.kazakhpox.goetyfocuses.client.GoetyBeamOrigin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The Prisma Beam starts at the tip of a Thaumaturge wand casting it. */
@Mixin(value = PrismaBeamRenderer.class, remap = false)
public abstract class PrismaBeamOriginMixin {
    @ModifyVariable(method = "render(Lnet/minecraft/world/entity/player/Player;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getPosition()Lnet/minecraft/world/phys/Vec3;", ordinal = 0), index = 12, require = 0)
    private static Vec3 goetyFocuses$origin(Vec3 origin, Player player, float partialTick, PoseStack poseStack, MultiBufferSource.BufferSource buffers) {
        return GoetyBeamOrigin.adjust(player, partialTick, origin);
    }
}
