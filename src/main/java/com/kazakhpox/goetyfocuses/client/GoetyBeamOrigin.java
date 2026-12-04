package com.kazakhpox.goetyfocuses.client;

import com.kazakhpox.goetyfocuses.GoetyBridge;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import com.leclowndu93150.thaumaturge.client.casters.WandTipTracker;
import com.leclowndu93150.thaumaturge.content.wands.ItemWand;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Where Goety's held-spell beams (Burrowing laser, Water Jet, Prisma Beam) start when the spell is
 * cast from a Thaumaturge wand: the wand tip Thaumaturge's own beams use. Goety would aim from the
 * tip of its own Dark Wand, which sits elsewhere.
 */
public final class GoetyBeamOrigin {
    private GoetyBeamOrigin() {}

    public static Vec3 adjust(Player player, float partialTick, Vec3 goetyOrigin) {
        if (player == null || goetyOrigin == null || !player.isUsingItem()) {
            return goetyOrigin;
        }
        InteractionHand hand = player.getUsedItemHand();
        ItemStack stack = player.getItemInHand(hand);
        if (!(stack.getItem() instanceof ItemWand) || !GoetyBridge.hasGoetyFocus(stack)) {
            return goetyOrigin; // gauntlets keep Goety's hand-based origin
        }
        try {
            if (player instanceof LocalPlayer local) {
                WandTipTracker.WandSource source = WandTipTracker.heldWand(local, hand);
                Vec3 tip = source == null ? null : source.tip();
                if (tip != null) {
                    return tip; // first person: the tip of the wand model as drawn
                }
            }
            // Third person: Thaumaturge's wand origin, moved along with the interpolated player.
            Vec3 origin = SpellTarget.visualWandOrigin(player, hand);
            return origin.add(player.getPosition(partialTick).subtract(player.position()));
        } catch (RuntimeException | LinkageError e) {
            return goetyOrigin;
        }
    }
}
