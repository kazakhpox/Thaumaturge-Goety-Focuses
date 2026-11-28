package com.leclowndu93150.thaumaturge.content.casters;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
public final class FocusPouchItem extends Item {
    private FocusPouchItem(Item.Properties p) { super(p); }
    public static NonNullList<ItemStack> getInventory(ItemStack pouch) { throw new AssertionError(); }
    public static void setInventory(ItemStack pouch, NonNullList<ItemStack> list) { throw new AssertionError(); }
}
