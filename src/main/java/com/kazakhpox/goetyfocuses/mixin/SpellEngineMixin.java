package com.kazakhpox.goetyfocuses.mixin;

import com.kazakhpox.goetyfocuses.GoetyBridge;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Thaumaturge plays the aspect's cast sound on every cast; for a translated Goety spell that is
 * every pulse of a channelled spell on top of Goety's own sounds. Goety spells keep only their own.
 */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.spell.engine.SpellEngine", remap = false)
public abstract class SpellEngineMixin {
    @Inject(method = "playCastSounds", at = @At("HEAD"), cancellable = true)
    private static void goetyFocuses$quiet(ServerLevel level, LivingEntity caster, Spell spell, CallbackInfo ci) {
        for (SpellNode node : spell.root().children()) {
            if (GoetyBridge.isGoetyPart(node.part())) {
                ci.cancel();
                return;
            }
        }
    }
}
