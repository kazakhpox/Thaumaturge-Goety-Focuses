package com.leclowndu93150.thaumaturge.content.wands;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
public abstract class ItemWand extends Item implements FocusCaster {
    public ItemWand(Item.Properties p) { super(p); }
}
