package com.kazakhpox.goetyfocuses.mixin;

import com.Polarice3.Goety.utils.TotemFinder;
import com.Vivideru.Goety.common.items.magic.FocusBagBinding;
import com.kazakhpox.goetyfocuses.GoetyBags;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** When the player has no Goety focus bag, Goety looks again and accepts Thaumaturge's focus pouch. */
@Mixin(value = TotemFinder.class, remap = false)
public abstract class TotemFinderMixin {
    @Inject(method = "findBagReference", at = @At("RETURN"), cancellable = true)
    private static void goetyFocuses$pouchFallback(Player player,
            CallbackInfoReturnable<FocusBagBinding.BagReference> cir) {
        FocusBagBinding.BagReference found = cir.getReturnValue();
        if (found != null && found.isPresent()) {
            GoetyBags.rememberOwner(found.stack(), player);
            return;
        }
        if (GoetyBags.POUCH_FALLBACK.get()) {
            return;
        }
        GoetyBags.POUCH_FALLBACK.set(true);
        try {
            FocusBagBinding.BagReference pouch = TotemFinder.findBagReference(player);
            if (pouch != null && pouch.isPresent()) {
                cir.setReturnValue(pouch);
            }
        } finally {
            GoetyBags.POUCH_FALLBACK.set(false);
        }
    }
}
