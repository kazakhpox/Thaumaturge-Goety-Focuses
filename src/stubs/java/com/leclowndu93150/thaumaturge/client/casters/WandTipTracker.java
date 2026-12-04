package com.leclowndu93150.thaumaturge.client.casters;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

public final class WandTipTracker {
    public static WandSource heldWand(LocalPlayer player, InteractionHand hand) { throw new AssertionError(); }

    public static final class WandSource {
        public Vec3 tip() { throw new AssertionError(); }
    }
}
