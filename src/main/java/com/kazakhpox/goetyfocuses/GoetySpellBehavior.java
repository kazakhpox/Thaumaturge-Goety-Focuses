package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.common.magic.SpellStat;
import com.Polarice3.Goety.utils.WandUtil;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehavior;
import com.leclowndu93150.thaumaturge.api.spell.behavior.SpellBehaviorType;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Effect behaviour of the {@code goety_focuses:<school>} spell parts: performs the Goety spell of
 * the focus socketed in the caster's Thaumaturge wand or gauntlet. Thaumaturge has already
 * checked and paid the vis by the time this runs.
 */
public final class GoetySpellBehavior implements SpellBehavior {
    public static final GoetySpellBehavior INSTANCE = new GoetySpellBehavior();

    private GoetySpellBehavior() {}

    @Override
    public SpellBehaviorType<?> type() {
        return GoetyFocuses.GOETY_SPELL.get();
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
                    SpellStat stats = WandUtil.getStats(caster, spell);
                    if (spell.conditionsMet(ctx.level(), caster, stats)) {
                        spell.SpellResult(ctx.level(), caster, wand, stats);
                    }
                } catch (RuntimeException e) {
                    GoetyFocuses.LOGGER.error("Goety spell {} failed when cast from a Thaumaturge caster",
                            spell.getClass().getSimpleName(), e);
                }
            }
        }
        ctx.proceed(incoming);
    }

    @Override
    public int maxChildren() {
        return 0;
    }
}
