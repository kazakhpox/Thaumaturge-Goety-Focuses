package com.leclowndu93150.thaumaturge.api.spell;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
public final class Spells {
    public static Spell spellOf(ItemStack focus) { throw new AssertionError(); }
    public static void setSpell(ItemStack focus, Spell spell) { throw new AssertionError(); }
    public static Optional<FocusTier> tierOf(ItemStack focus) { throw new AssertionError(); }
    public static SpellSummary analyze(Spell spell, FocusTier tier, HolderLookup.Provider registries, Player player) { throw new AssertionError(); }
    public static void cast(LivingEntity caster, ItemStack focus, Spell spell, List<SpellTarget> origin, float power) { throw new AssertionError(); }
}
