package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.items.magic.IWand;
import com.Polarice3.Goety.utils.SEHelper;
import com.leclowndu93150.thaumaturge.api.spell.CastStyle;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellProblem;
import com.leclowndu93150.thaumaturge.api.spell.SpellSummary;
import com.leclowndu93150.thaumaturge.api.spell.Spells;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The reverse bridge: a Thaumaturge focus socketed in Goety's Dark Wand (or a Goety staff) is cast
 * with Thaumaturge's own spell engine, the way a Thaumaturge wand would cast it, and paid in soul
 * energy instead of vis (at the same visPerSoul rate). Mirrors Thaumaturge's SpellCasting.
 */
public final class ThaumaturgeOnGoetyWand {
    public static final int USE_DURATION = 72000;
    private static final float MIN_CHARGE = 0.25F;
    private static final float CHARGE_POWER_BASE = 0.5F;
    private static final float CHARGE_VIS_BASE = 0.5F;
    private static final float CHANNEL_POWER_BONUS = 1.2F;
    private static final float TICKS_PER_SECOND = 20.0F;

    private ThaumaturgeOnGoetyWand() {}

    /** A Thaumaturge focus (not a Goety one) that holds a spell. */
    public static boolean isThaumaturgeFocus(ItemStack stack) {
        return !stack.isEmpty() && !(stack.getItem() instanceof IFocus) && Spells.spellOf(stack) != null;
    }

    /** The Thaumaturge focus socketed in a Goety wand, or empty. */
    public static ItemStack focusOf(ItemStack goetyWand) {
        try {
            ItemStack focus = IWand.getFocus(goetyWand);
            return isThaumaturgeFocus(focus) ? focus : ItemStack.EMPTY;
        } catch (RuntimeException e) {
            return ItemStack.EMPTY;
        }
    }

    public static InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack wand = player.getItemInHand(hand);
        ItemStack focus = focusOf(wand);
        Spell spell = Spells.spellOf(focus);
        if (spell == null || player.getCooldowns().isOnCooldown(wand.getItem())) {
            return InteractionResultHolder.pass(wand);
        }
        if (spell.style() != CastStyle.INSTANT) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(wand);
        }
        SpellSummary summary = analyze(level, player, focus, spell);
        if (!usable(player, summary, 1.0F, false)) {
            return InteractionResultHolder.fail(wand);
        }
        if (!level.isClientSide() && cast(player, hand, focus, spell, summary, 1.0F, 1.0F, false)) {
            player.getCooldowns().addCooldown(wand.getItem(), summary.cooldown());
            player.swing(hand);
        }
        return InteractionResultHolder.sidedSuccess(wand, level.isClientSide());
    }

    public static void tick(Level level, LivingEntity entity, ItemStack wand, int remaining) {
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return;
        }
        ItemStack focus = focusOf(wand);
        Spell spell = Spells.spellOf(focus);
        int used = USE_DURATION - remaining;
        if (spell == null || spell.style() != CastStyle.CHANNELED || used <= 0) {
            return;
        }
        SpellSummary summary = analyze(level, player, focus, spell);
        int pulse = Math.max(1, summary.pulseInterval());
        if (used % pulse != 0) {
            return;
        }
        float share = pulse / TICKS_PER_SECOND;
        if (!cast(player, player.getUsedItemHand(), focus, spell, summary, share * CHANNEL_POWER_BONUS, share, true)) {
            player.stopUsingItem();
        }
    }

    public static void release(Level level, LivingEntity entity, ItemStack wand, int remaining) {
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return;
        }
        ItemStack focus = focusOf(wand);
        Spell spell = Spells.spellOf(focus);
        if (spell == null || spell.style() != CastStyle.CHARGED) {
            return;
        }
        SpellSummary summary = analyze(level, player, focus, spell);
        float charge = Math.min(1.0F, (USE_DURATION - remaining) / (float) Math.max(1, summary.chargeTicks()));
        if (charge < MIN_CHARGE) {
            return;
        }
        if (cast(player, player.getUsedItemHand(), focus, spell, summary, CHARGE_POWER_BASE + charge,
                CHARGE_VIS_BASE + (1.0F - CHARGE_VIS_BASE) * charge, false)) {
            player.getCooldowns().addCooldown(wand.getItem(), summary.cooldown() / 2);
        }
    }

    private static SpellSummary analyze(Level level, Player player, ItemStack focus, Spell spell) {
        return Spells.analyze(spell, Spells.tierOf(focus).orElse(null), level.registryAccess(), player);
    }

    /** Valid spell and enough souls; tells the player why not otherwise. */
    private static boolean usable(Player player, SpellSummary summary, float share, boolean channelled) {
        @Nullable Component problem = null;
        for (SpellProblem p : summary.problems()) {
            if (p.fatal()) {
                problem = p.message();
                break;
            }
        }
        if (problem == null && !player.getAbilities().instabuild
                && !SEHelper.getSoulsAmount(player, souls(summary.vis() * share, channelled))) {
            problem = Component.translatable("message.goety_focuses.not_enough_souls",
                    souls(summary.vis() * share, channelled));
        }
        if (problem != null) {
            if (!player.level().isClientSide()) {
                player.displayClientMessage(problem.copy().withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC), true);
            }
            return false;
        }
        return true;
    }

    private static boolean cast(Player player, InteractionHand hand, ItemStack focus, Spell spell, SpellSummary summary,
            float power, float share, boolean channelled) {
        if (!usable(player, summary, share, channelled)) {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            SEHelper.decreaseSouls(player, souls(summary.vis() * share, channelled));
        }
        Spells.cast(player, focus, spell, List.of(SpellTarget.wandOrigin(player, hand)), power);
        return true;
    }

    /** Soul energy for a vis cost, at the configured visPerSoul rate (at least 1 soul for any cost). */
    public static int souls(float vis) {
        return souls(vis, false);
    }

    /** As {@link #souls(float)}, at the channelled rate for held spells. */
    public static int souls(float vis, boolean channelled) {
        if (vis <= 0.0F) {
            return 0;
        }
        double perSoul = Math.max(1.0E-6,
                channelled ? Config.CHANNELLED_VIS_PER_SOUL.get() : Config.VIS_PER_SOUL.get());
        // Small tolerance: 0.8 vis / 0.1 is 8.000001 in floating point and must cost 8, not 9.
        return Math.max(1, (int) Math.ceil(vis / perSoul - 1.0E-4));
    }
}
