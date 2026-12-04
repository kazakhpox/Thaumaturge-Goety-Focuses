package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.magic.IBlockSpell;
import com.Polarice3.Goety.api.magic.IChargingSpell;
import com.Polarice3.Goety.api.magic.ITouchSpell;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.SpellType;
import java.util.Locale;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.api.spell.CastStyle;
import com.leclowndu93150.thaumaturge.api.spell.Spell;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import com.leclowndu93150.thaumaturge.api.spell.part.SpellPart;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The translation layer: turns a Goety focus into a Thaumaturge {@link Spell} that Thaumaturge's
 * own casting can run. The spell is {@code origin -> goety_focuses:<school>}; the node's settings
 * carry the Goety spell's soul cost, cast time, cooldown and shot interval, which
 * {@code SpellAnalyzerMixin} turns into vis cost, charge time, cooldown and pulse interval.
 */
public final class GoetyBridge {
    public static final String SOULS = "goety_souls";
    public static final String CAST = "goety_cast";
    public static final String COOLDOWN = "goety_cooldown";
    public static final String PULSE = "goety_pulse";
    public static final String SHOTS = "goety_shots";

    private static final Map<Item, Optional<Spell>> CACHE = new ConcurrentHashMap<>();
    /**
     * The Thaumaturge caster a Goety spell is being cast from, while it runs. Goety's own checks
     * (crouch abilities via isShifting, focus enchantments) look for a Goety wand in hand; during
     * a cast they get this caster instead (see WandUtilMixin).
     */
    private static final ThreadLocal<ItemStack> CASTING = new ThreadLocal<>();

    /** Runs Goety spell code with {@code caster} standing in for a Goety wand. */
    public static void casting(ItemStack caster, Runnable action) {
        ItemStack previous = CASTING.get();
        CASTING.set(caster);
        try {
            action.run();
        } finally {
            CASTING.set(previous);
        }
    }

    public static @Nullable ItemStack castingFrom() {
        return CASTING.get();
    }

    private GoetyBridge() {}

    public static boolean isGoetyFocus(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof IFocus;
    }

    public static @Nullable ISpell spellOf(ItemStack focus) {
        return focus.getItem() instanceof IFocus f ? f.getSpell() : null;
    }

    public static boolean isGoetyPart(ResourceKey<SpellPart> part) {
        return part != null && GoetyFocuses.MODID.equals(part.location().getNamespace());
    }

    /** The Thaumaturge spell a Goety focus stands for, or null if it holds no spell. */
    public static @Nullable Spell translate(ItemStack focus) {
        return CACHE.computeIfAbsent(focus.getItem(), item -> Optional.ofNullable(build(focus))).orElse(null);
    }

    private static @Nullable Spell build(ItemStack focus) {
        ISpell spell = spellOf(focus);
        if (spell == null) {
            return null;
        }
        String school = schoolId(spell);
        int cast = Math.max(0, spell.defaultCastDuration());
        CastStyle style;
        int pulse = 1;
        int shots = 0;
        if (spell instanceof IChargingSpell charging) {
            // Goety's Dark Wand fires a charging spell once every Cooldown() ticks while held,
            // at most shotsNumber() times unless it charges forever.
            style = CastStyle.CHANNELED;
            pulse = Math.max(1, charging.Cooldown());
            shots = charging.everCharge() ? 0 : Math.max(0, charging.shotsNumber());
        } else if (spell instanceof ITouchSpell || spell instanceof IBlockSpell) {
            style = CastStyle.INSTANT; // aimed at the entity or block under the crosshair
        } else if (cast > 0) {
            style = CastStyle.CHARGED; // released automatically once Goety's cast time is reached
        } else {
            style = CastStyle.INSTANT;
        }
        SpellNode effect = new SpellNode(
                ResourceKey.create(SpellPart.REGISTRY_KEY,
                        ResourceLocation.fromNamespaceAndPath(GoetyFocuses.MODID, school)),
                Optional.empty(),
                Map.of(
                        SOULS, Math.max(0, spell.defaultSoulCost()),
                        CAST, cast,
                        COOLDOWN, Math.max(0, spell.defaultSpellCooldown()),
                        PULSE, pulse,
                        SHOTS, shots),
                List.of());
        SpellNode root = new SpellNode(Spell.ORIGIN, Optional.empty(), Map.of(), List.of(effect));
        return new Spell(style, root);
    }

    /** The translated spell's node carrying the Goety values, or null. */
    public static @Nullable SpellNode goetyNode(ItemStack focus) {
        Spell spell = translate(focus);
        return spell == null || spell.root().children().isEmpty() ? null : spell.root().children().get(0);
    }

    /** The Thaumaturge caster the entity is casting the Goety focus from. */
    public static ItemStack casterStack(LivingEntity entity) {
        if (entity.isUsingItem() && hasGoetyFocus(entity.getUseItem())) {
            return entity.getUseItem();
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = entity.getItemInHand(hand);
            if (hasGoetyFocus(stack)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean hasGoetyFocus(ItemStack stack) {
        return stack.getItem() instanceof FocusCaster caster && isGoetyFocus(caster.socketedFocus(stack));
    }

    /** Stable radial-menu key: focus type, custom name and enchantments. */
    public static String sortKey(ItemStack focus) {
        StringBuilder key = new StringBuilder(focus.getItem().getDescriptionId());
        if (focus.has(DataComponents.CUSTOM_NAME)) {
            key.append('|').append(focus.getHoverName().getString());
        }
        focus.getTagEnchantments().entrySet().stream()
                .map(e -> e.getKey().getRegisteredName() + "=" + e.getIntValue())
                .sorted()
                .forEach(s -> key.append('|').append(s));
        return key.toString();
    }

    /** Spell part for the Goety school; one per school, see tools/make_parts.py. */
    static String schoolId(ISpell spell) {
        SpellType type = spell.getSpellType();
        return type == null ? "none" : type.name().toLowerCase(Locale.ROOT);
    }

    public static int colorOf(ItemStack focus) {
        ISpell spell = spellOf(focus);
        if (spell == null) {
            return 0xFFFFFF;
        }
        return switch (schoolId(spell)) {
            case "necromancy" -> 0x6FD3B5;
            case "nether" -> 0xFF6A1F;
            case "ill" -> 0x8C8C8C;
            case "frost" -> 0x9EE6FF;
            case "geomancy" -> 0x8B6B3D;
            case "wind" -> 0xE8F5F0;
            case "storm" -> 0xFFE45C;
            case "abyss" -> 0x2A6FB0;
            case "wild" -> 0x5DBB3F;
            case "void" -> 0x9B4DCA;
            default -> 0xC8A2FF;
        };
    }

}
