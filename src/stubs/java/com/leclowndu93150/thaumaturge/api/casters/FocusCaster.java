package com.leclowndu93150.thaumaturge.api.casters;
import net.minecraft.world.item.ItemStack;
public interface FocusCaster {
    ItemStack socketedFocus(ItemStack caster);
    void socketFocus(ItemStack caster, ItemStack focus);
}
