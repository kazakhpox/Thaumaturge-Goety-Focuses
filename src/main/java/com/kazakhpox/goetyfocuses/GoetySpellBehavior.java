package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.magic.IBlockSpell;
import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.ITouchSpell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.WandUtil;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehavior;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Effect behaviour of the {@code goety_focuses:<school>} spell parts: performs the Goety spell of
 * the focus socketed in the caster's Thaumaturge wand or gauntlet, the way Goety's Dark Wand would.
 * Thaumaturge has already checked and paid the vis by the time this runs.
 */
public final class GoetySpellBehavior implements SpellBehavior {
    public static final GoetySpellBehavior INSTANCE = new GoetySpellBehavior();
    /** Block reach of block spells (Goety's Dark Wand uses the player's own block reach). */
    private static final double BLOCK_REACH = 5.0;
    /** Shots fired in the current hold, for charging spells limited by shotsNumber. */
    private static final Map<UUID, Integer> SHOTS = new ConcurrentHashMap<>();

    private GoetySpellBehavior() {}

    @Override
    public SpellBehaviorType<?> type() {
        return GoetyFocuses.GOETY_SPELL.get();
    }

    /** Called when the caster starts holding a Goety charging spell. */
    public static void resetShots(LivingEntity caster) {
        SHOTS.remove(caster.getUUID());
    }

    @Override
    public void execute(CastContext ctx, List<SpellTarget> incoming) {
        LivingEntity caster = ctx.caster();
        if (caster != null) {
            ItemStack wand = GoetyBridge.casterStack(caster);
            ISpell spell = wand.isEmpty() ? null
                    : GoetyBridge.spellOf(((FocusCaster) wand.getItem()).socketedFocus(wand));
            if (spell != null) {
                try {
                    ISpell goety = spell;
                    GoetyBridge.casting(wand, () -> perform(ctx.level(), caster, wand, goety));
                } catch (RuntimeException e) {
                    GoetyFocuses.LOGGER.error("Goety spell {} failed when cast from a Thaumaturge caster",
                            spell.getClass().getSimpleName(), e);
                }
            }
        }
        ctx.proceed(incoming);
    }

    private static void perform(ServerLevel level, LivingEntity caster, ItemStack wand, ISpell spell) {
        SpellStat stats = WandUtil.getStats(caster, spell);
        if (spell instanceof ITouchSpell touch) {
            LivingEntity target = spell.getTarget(caster);
            if (target != null && touch.targetConditions(level, caster, target, wand, stats)) {
                touch.touchResult(level, caster, target, wand, stats);
                return;
            }
            if (!(spell instanceof IBlockSpell)) {
                return; // a touch spell with nothing to touch
            }
        }
        if (spell instanceof IBlockSpell block) {
            BlockHitResult hit = spell.blockResult(level, caster, BLOCK_REACH);
            if (hit != null && hit.getType() == HitResult.Type.BLOCK
                    && block.rightBlock(level, caster, hit.getBlockPos(), hit.getDirection(), stats)) {
                block.blockResult(level, caster, wand, hit.getBlockPos(), hit.getDirection(), stats);
            }
            return;
        }
        if (spell instanceof IChargingSpell charging && !charging.everCharge() && charging.shotsNumber() > 0) {
            int fired = SHOTS.merge(caster.getUUID(), 1, Integer::sum);
            if (fired > charging.shotsNumber(caster, wand)) {
                caster.stopUsingItem();
                return;
            }
        }
        if (spell.conditionsMet(level, caster, stats)) {
            spell.SpellResult(level, caster, wand, stats);
        }
    }

    @Override
    public int maxChildren() {
        return 0;
    }
}
