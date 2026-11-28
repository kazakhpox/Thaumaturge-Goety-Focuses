package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.leclowndu93150.thaumaturge.content.casters.FocusPouchItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

/**
 * Thaumaturge's focus pouch seen as a Goety focus bag, so Goety's focus radial menu and swap work
 * with it. Only the Goety foci and the empty slots of the pouch are visible (a Thaumaturge focus
 * cannot go into a Goety staff); writes go straight back into the pouch.
 */
public final class PouchFocusBag extends FocusBagItemHandler {
    private final ItemStack pouch;
    /** Pouch slots holding Goety foci, as they were when this view was made. */
    private final int[] slots;

    public PouchFocusBag(ItemStack pouch) {
        super(pouch, 1);
        this.pouch = pouch;
        NonNullList<ItemStack> contents = FocusPouchItem.getInventory(pouch);
        List<Integer> goety = new ArrayList<>();
        for (int i = 0; i < contents.size(); i++) {
            // Goety foci, plus empty slots so Goety can put a staff's focus into the pouch.
            if (contents.get(i).isEmpty() || contents.get(i).getItem() instanceof IFocus) {
                goety.add(i);
            }
        }
        this.slots = goety.stream().mapToInt(Integer::intValue).toArray();
    }

    @Override
    public int getSlots() {
        return slots.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (slot < 0 || slot >= slots.length) {
            return ItemStack.EMPTY;
        }
        return FocusPouchItem.getInventory(pouch).get(slots[slot]);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        if (slot < 0 || slot >= slots.length) {
            return;
        }
        NonNullList<ItemStack> contents = FocusPouchItem.getInventory(pouch);
        contents.set(slots[slot], stack.copy());
        FocusPouchItem.setInventory(pouch, contents);
    }

    @Override
    public NonNullList<ItemStack> getContents() {
        NonNullList<ItemStack> out = NonNullList.withSize(slots.length, ItemStack.EMPTY);
        for (int i = 0; i < slots.length; i++) {
            out.set(i, getStackInSlot(i));
        }
        return out;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.getItem() instanceof IFocus;
    }

    @Override
    protected void onContentsChanged(int slot) {
        // Stored in the pouch itself.
    }
}
