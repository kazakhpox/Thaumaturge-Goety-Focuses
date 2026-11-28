package com.leclowndu93150.thaumaturge.api.spell.behavior;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPartKind;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
public record SpellBehaviorType<B extends SpellBehavior>(SpellPartKind kind, MapCodec<B> codec) {
    public static final ResourceKey<Registry<SpellBehaviorType<?>>> REGISTRY_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath("thaumaturge", "spell_behavior"));
}
