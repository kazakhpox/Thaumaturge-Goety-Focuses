package com.leclowndu93150.thaumaturge.api.spell;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
public record SpellSummary(int complexity, int budget, float vis, int xp, Map<ResourceKey<IAspect>, Integer> crystals,
        int depth, int branches, int repeats, int cooldown, int chargeTicks, int pulseInterval,
        List<SpellProblem> problems) {}
