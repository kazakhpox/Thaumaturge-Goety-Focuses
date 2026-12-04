package com.kazakhpox.goetyfocuses.mixin;

import com.kazakhpox.goetyfocuses.Config;
import com.kazakhpox.goetyfocuses.GoetyBridge;
import com.leclowndu93150.thaumaturge.api.spell.CastStyle;
import com.leclowndu93150.thaumaturge.api.spell.FocusTier;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.SpellProblem;
import com.leclowndu93150.thaumaturge.api.spell.SpellSummary;
import java.util.List;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prices a translated Goety spell from the Goety values its node carries: vis from the soul cost,
 * Goety's cooldown, cast time and shot interval. The Goety spell parts are hidden from the Focal
 * Manipulator, so the "hidden part" problem is dropped for them.
 */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.spell.engine.SpellAnalyzer", remap = false)
public abstract class SpellAnalyzerMixin {
    private static final int TICKS_PER_SECOND = 20;

    @Inject(method = "run", at = @At("RETURN"), cancellable = true)
    private void goetyFocuses$price(Spell spell, FocusTier tier, CallbackInfoReturnable<SpellSummary> cir) {
        SpellNode goety = null;
        for (SpellNode child : spell.root().children()) {
            if (GoetyBridge.isGoetyPart(child.part())) {
                goety = child;
            }
        }
        if (goety == null) {
            return;
        }
        SpellNode node = goety;
        SpellSummary s = cir.getReturnValue();
        int souls = node.settings().getOrDefault(GoetyBridge.SOULS, 0);
        int cast = node.settings().getOrDefault(GoetyBridge.CAST, 0);
        int cooldown = node.settings().getOrDefault(GoetyBridge.COOLDOWN, 0);
        int pulse = Math.max(1, node.settings().getOrDefault(GoetyBridge.PULSE, 1));
        float visPerCast = (float) (souls * Config.VIS_PER_SOUL.get());
        float vis = visPerCast;
        if (spell.style() == CastStyle.CHANNELED) {
            // Thaumaturge charges channelled spells per second; Goety charges per shot, at its own rate.
            vis = (float) (souls * Config.CHANNELLED_VIS_PER_SOUL.get()) * TICKS_PER_SECOND / pulse;
        } else if (spell.style() == CastStyle.CHARGED) {
            // Thaumaturge halves the cooldown of charged casts.
            cooldown *= 2;
        }
        List<SpellProblem> problems = s.problems().stream()
                .filter(p -> !(p.node().map(n -> n == node).orElse(false) && isHiddenPart(p)))
                .toList();
        cir.setReturnValue(new SpellSummary(s.complexity(), s.budget(), vis, s.xp(), s.crystals(), s.depth(),
                s.branches(), s.repeats(), cooldown, Math.max(1, cast), pulse, problems));
    }

    private static boolean isHiddenPart(SpellProblem problem) {
        return problem.message().getContents() instanceof TranslatableContents t && t.getKey().contains("hidden_part");
    }
}
