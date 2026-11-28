package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import net.minecraft.world.item.ItemStack;

/** Goety's single focus slot, stored in the Thaumaturge caster's own focus socket. */
public final class SocketFocusHandler extends SoulUsingItemHandler {
    private final ItemStack caster;

    public SocketFocusHandler(ItemStack caster) {
        super(caster);
        this.caster = caster;
    }

    private FocusCaster focusCaster() {
        return (FocusCaster) caster.getItem();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        ItemStack focus = focusCaster().socketedFocus(caster);
        return focus.getItem() instanceof IFocus ? focus : ItemStack.EMPTY;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        focusCaster().socketFocus(caster, stack);
    }

    @Override
    protected void onContentsChanged(int slot) {
        // Stored in the socket, not in the container component.
    }
}
