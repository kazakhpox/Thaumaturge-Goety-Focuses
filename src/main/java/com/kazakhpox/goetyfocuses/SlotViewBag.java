package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

/**
 * A {@link FocusBagItemHandler} whose slots live somewhere else. ItemStackHandler's insert/extract
 * work on its own internal array, so they are re-implemented on top of get/set here.
 */
public abstract class SlotViewBag extends FocusBagItemHandler {
    protected SlotViewBag(ItemStack owner) {
        super(owner, 1);
    }

    @Override
    public abstract int getSlots();

    @Override
    public abstract ItemStack getStackInSlot(int slot);

    @Override
    public abstract void setStackInSlot(int slot, ItemStack stack);

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || slot < 0 || slot >= getSlots() || !isItemValid(slot, stack)
                || !getStackInSlot(slot).isEmpty()) {
            return stack;
        }
        if (!simulate) {
            setStackInSlot(slot, stack.copyWithCount(1));
        }
        return stack.copyWithCount(stack.getCount() - 1);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0 || slot < 0 || slot >= getSlots()) {
            return ItemStack.EMPTY;
        }
        ItemStack current = getStackInSlot(slot);
        if (current.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (!simulate) {
            setStackInSlot(slot, ItemStack.EMPTY);
        }
        return current.copy();
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public NonNullList<ItemStack> getContents() {
        NonNullList<ItemStack> out = NonNullList.withSize(getSlots(), ItemStack.EMPTY);
        for (int i = 0; i < getSlots(); i++) {
            out.set(i, getStackInSlot(i));
        }
        return out;
    }

    @Override
    protected void onContentsChanged(int slot) {
        // Writes go to the real storage in setStackInSlot.
    }
}
