package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.common.items.handler.FocusBagItemHandler;
import com.Polarice3.Goety.utils.TotemFinder;
import com.Vivideru.Goety.common.items.magic.FocusBagBinding;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.content.casters.FocusPouchItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Goety focus bag → Thaumaturge casters: listing for the radial menu and the server-side swap. */
public final class GoetyBags {
    /** Radial-menu slot numbers for Goety bag entries; only shown, never sent to the server. */
    public static final int RADIAL_SLOT_BASE = 1_000_000;

    private GoetyBags() {}

    /** The player's Goety focus bag, if it is not a Thaumaturge pouch (Thaumaturge lists those itself). */
    public static ItemStack goetyBag(Player player) {
        ItemStack bag = TotemFinder.findBag(player);
        return bag == null || bag.isEmpty() || bag.getItem() instanceof FocusPouchItem ? ItemStack.EMPTY : bag;
    }

    /**
     * Sockets the Goety bag focus with radial key {@code key} into the caster, putting the caster's
     * current focus back into the bag (Goety focus) or the inventory (anything else).
     *
     * @return whether a focus in the Goety bag had that key
     */
    public static boolean swapFromBag(ItemStack casterStack, Player player, String key) {
        if (key == null || !(casterStack.getItem() instanceof FocusCaster caster)) {
            return false;
        }
        FocusBagBinding.BagReference ref = TotemFinder.findBagReference(player);
        if (ref == null || !ref.isPresent() || ref.stack().getItem() instanceof FocusPouchItem) {
            return false;
        }
        FocusBagItemHandler bag = FocusBagItemHandler.get(ref.stack());
        for (int slot = 0; slot < bag.getSlots(); slot++) {
            ItemStack focus = bag.getStackInSlot(slot);
            if (!(focus.getItem() instanceof IFocus) || !key.equals(GoetyBridge.sortKey(focus))) {
                continue;
            }
            ItemStack picked = focus.copy();
            ItemStack current = caster.socketedFocus(casterStack);
            if (current.getItem() instanceof IFocus) {
                bag.setStackInSlot(slot, current.copy());
            } else {
                bag.setStackInSlot(slot, ItemStack.EMPTY);
                if (!current.isEmpty() && !player.getInventory().add(current.copy())) {
                    player.drop(current.copy(), false);
                }
            }
            caster.socketFocus(casterStack, picked);
            ref.save();
            return true;
        }
        return false;
    }
}
