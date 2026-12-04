package com.kazakhpox.goetyfocuses.mixin;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.utils.WandUtil;
import com.kazakhpox.goetyfocuses.GoetyBridge;
import com.kazakhpox.goetyfocuses.GoetyFocuses;
import com.kazakhpox.goetyfocuses.GoetySpellBehavior;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.spell.CastStyle;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * While a Goety focus is held, do what Goety's Dark Wand does every tick besides firing: start the
 * spell (sound, setup) on the first tick, run its per-tick {@code useSpell} (channel visuals,
 * breath), and release a charged spell by itself once Goety's cast time is reached.
 * Firing, vis and cooldown stay with Thaumaturge's own casting.
 */
@Mixin(value = ItemWand.class, remap = false)
public abstract class ItemWandMixin {
    @Inject(method = "onUseTick", at = @At("HEAD"))
    private void goetyFocuses$tick(Level level, LivingEntity entity, ItemStack stack, int remaining, CallbackInfo ci) {
        if (!GoetyBridge.hasGoetyFocus(stack)) {
            return;
        }
        ItemStack focus = ((FocusCaster) stack.getItem()).socketedFocus(stack);
        ISpell spell = GoetyBridge.spellOf(focus);
        Spell translated = GoetyBridge.translate(focus);
        SpellNode node = GoetyBridge.goetyNode(focus);
        if (spell == null || translated == null || node == null) {
            return;
        }
        int used = stack.getUseDuration(entity) - remaining;
        if (level instanceof ServerLevel server) {
            GoetyBridge.casting(stack, () -> heldTick(server, entity, stack, spell, used));
        }
        int cast = node.settings().getOrDefault(GoetyBridge.CAST, 0);
        if (translated.style() == CastStyle.CHARGED && cast > 0 && used >= cast) {
            entity.releaseUsingItem();
        }
    }

    private static void heldTick(ServerLevel server, LivingEntity entity, ItemStack stack, ISpell spell, int used) {
        Level level = server;
        {
            try {
                if (used <= 1) {
                    GoetySpellBehavior.resetShots(entity);
                    spell.startSpell(server, entity, stack, WandUtil.getStats(entity, spell));
                    var sound = spell.CastingSound(entity);
                    if (sound != null) {
                        level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, SoundSource.PLAYERS,
                                spell.castingVolume(), spell.castingPitch());
                    }
                }
                spell.useSpell(server, entity, stack, used, WandUtil.getStats(entity, spell));
            } catch (RuntimeException e) {
                GoetyFocuses.LOGGER.error("Goety spell {} failed while being held", spell.getClass().getSimpleName(), e);
            }
        }
    }

    /** Goety's Dark Wand ends a held spell with stopSpell (Burrowing resets its mining, beams stop, ...). */
    @Inject(method = "releaseUsing", at = @At("HEAD"))
    private void goetyFocuses$release(ItemStack stack, Level level, LivingEntity entity, int remaining, CallbackInfo ci) {
        if (!(level instanceof ServerLevel server) || !GoetyBridge.hasGoetyFocus(stack)) {
            return;
        }
        ItemStack focus = ((FocusCaster) stack.getItem()).socketedFocus(stack);
        ISpell spell = GoetyBridge.spellOf(focus);
        if (spell == null) {
            return;
        }
        int used = stack.getUseDuration(entity) - remaining;
        GoetyBridge.casting(stack, () -> {
            try {
                spell.stopSpell(server, entity, stack, focus, used, WandUtil.getStats(entity, spell));
            } catch (RuntimeException e) {
                GoetyFocuses.LOGGER.error("Goety spell {} failed to stop", spell.getClass().getSimpleName(), e);
            }
        });
    }
}
