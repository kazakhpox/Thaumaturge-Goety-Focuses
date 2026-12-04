package com.kazakhpox.goetyfocuses.mixin.client;

import com.Polarice3.Goety.client.render.WaterJetRenderer;
import com.kazakhpox.goetyfocuses.client.GoetyBeamOrigin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The Water Jet starts at the tip of a Thaumaturge wand casting it. */
@Mixin(value = WaterJetRenderer.class, remap = false)
public abstract class WaterJetBeamMixin {
    @ModifyVariable(method = "renderWaterJet", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;pick(DFZ)Lnet/minecraft/world/phys/HitResult;", ordinal = 0), index = 4, require = 0)
    private static Vec3 goetyFocuses$origin(Vec3 origin, RenderLevelStageEvent event, Player player, float partialTick) {
        return GoetyBeamOrigin.adjust(player, partialTick, origin);
    }
}
