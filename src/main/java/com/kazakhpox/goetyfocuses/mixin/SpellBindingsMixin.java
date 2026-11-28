package com.kazakhpox.goetyfocuses.mixin;

import com.kazakhpox.goetyfocuses.GoetyBridge;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** {@code Spells.spellOf(goetyFocus)} answers with the translated Thaumaturge spell. */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.spell.engine.SpellBindings", remap = false)
public abstract class SpellBindingsMixin {
    @Inject(method = "spellOf", at = @At("HEAD"), cancellable = true)
    private void goetyFocuses$spellOf(ItemStack focus, CallbackInfoReturnable<Spell> cir) {
        if (GoetyBridge.isGoetyFocus(focus)) {
            cir.setReturnValue(GoetyBridge.translate(focus));
        }
    }
}
