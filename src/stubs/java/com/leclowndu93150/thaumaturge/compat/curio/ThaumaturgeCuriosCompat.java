package com.leclowndu93150.thaumaturge.compat.curio;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
public final class ThaumaturgeCuriosCompat {
    public static List<CurioPouchRef> equippedPouches(LivingEntity entity, Predicate<ItemStack> predicate) {
        throw new AssertionError();
    }
    public record CurioPouchRef(IItemHandlerModifiable handler, int slot) {
        public ItemStack stack() { throw new AssertionError(); }
    }
}
