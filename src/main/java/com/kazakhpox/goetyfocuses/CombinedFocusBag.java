package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import net.minecraft.world.item.ItemStack;

/**
 * The player's Goety focus bag followed by the Goety foci (and free slots) of their Thaumaturge
 * pouch, so Goety's focus menu and swap see both. Slot order is the same on client and server.
 */
public final class CombinedFocusBag extends SlotViewBag {
    private final FocusBagItemHandler bag;
    private final PouchFocusBag pouch;

    public CombinedFocusBag(ItemStack bagStack, FocusBagItemHandler bag, PouchFocusBag pouch) {
        super(bagStack);
        this.bag = bag;
        this.pouch = pouch;
    }

    @Override
    public int getSlots() {
        return bag.getSlots() + pouch.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slot < bag.getSlots() ? bag.getStackInSlot(slot) : pouch.getStackInSlot(slot - bag.getSlots());
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        if (slot < bag.getSlots()) {
            bag.setStackInSlot(slot, stack);
        } else {
            pouch.setStackInSlot(slot - bag.getSlots(), stack);
        }
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot < bag.getSlots() ? bag.isItemValid(slot, stack) : pouch.isItemValid(slot - bag.getSlots(), stack);
    }
}
