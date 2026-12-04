package com.leclowndu93150.thaumaturge.api.spell.cast;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
public record SpellTarget(Object hit, Object position, Object direction) {
    public static SpellTarget wandOrigin(Player caster, InteractionHand hand) { throw new AssertionError(); }
    public static net.minecraft.world.phys.Vec3 visualWandOrigin(Player caster, InteractionHand hand) { throw new AssertionError(); }
}
