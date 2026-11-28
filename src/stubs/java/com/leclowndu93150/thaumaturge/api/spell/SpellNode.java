package com.leclowndu93150.thaumaturge.api.spell;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
public record SpellNode(ResourceKey<SpellPart> part, Optional<ResourceKey<IAspect>> aspect,
        Map<String, Integer> settings, List<SpellNode> children) {}
