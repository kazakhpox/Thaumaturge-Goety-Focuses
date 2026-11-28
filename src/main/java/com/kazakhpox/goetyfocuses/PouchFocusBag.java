package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.items.magic.IFocus;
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
public final class PouchFocusBag extends SlotViewBag {
    private static final int RESERVED = -1;
    private final ItemStack pouch;
    /** Pouch slots holding Goety foci, as they were when this view was made. */
    private final int[] slots;

    /** Used as Goety's only bag: Goety ignores slot 0 of a bag, so it is a reserved empty slot. */
    public PouchFocusBag(ItemStack pouch) {
        this(pouch, true);
    }

    /**
     * @param reserveSlotZero true when this view is the whole bag Goety sees (Goety never uses
     *                        slot 0); false when it is appended after a real Goety bag
     */
    public PouchFocusBag(ItemStack pouch, boolean reserveSlotZero) {
        super(pouch);
        this.pouch = pouch;
        NonNullList<ItemStack> contents = FocusPouchItem.getInventory(pouch);
        List<Integer> goety = new ArrayList<>();
        if (reserveSlotZero) {
            goety.add(RESERVED);
        }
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
        if (slot < 0 || slot >= slots.length || slots[slot] == RESERVED) {
            return ItemStack.EMPTY;
        }
        return FocusPouchItem.getInventory(pouch).get(slots[slot]);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        if (slot < 0 || slot >= slots.length || slots[slot] == RESERVED) {
            return;
        }
        NonNullList<ItemStack> contents = FocusPouchItem.getInventory(pouch);
        contents.set(slots[slot], stack.copy());
        FocusPouchItem.setInventory(pouch, contents);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot >= 0 && slot < slots.length && slots[slot] != RESERVED && stack.getItem() instanceof IFocus;
    }
}
