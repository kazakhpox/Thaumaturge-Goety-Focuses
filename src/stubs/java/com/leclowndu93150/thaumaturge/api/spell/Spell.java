package com.leclowndu93150.thaumaturge.api.spell;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import net.minecraft.resources.ResourceKey;
public record Spell(CastStyle style, SpellNode root) {
    public static final ResourceKey<SpellPart> ORIGIN = null;
}
