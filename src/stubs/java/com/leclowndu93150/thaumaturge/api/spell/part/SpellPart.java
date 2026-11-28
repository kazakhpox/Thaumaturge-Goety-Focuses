package com.leclowndu93150.thaumaturge.api.spell.part;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
public final class SpellPart {
    public static final ResourceKey<Registry<SpellPart>> REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("thaumaturge", "spell_part"));
    private SpellPart() {}
}
