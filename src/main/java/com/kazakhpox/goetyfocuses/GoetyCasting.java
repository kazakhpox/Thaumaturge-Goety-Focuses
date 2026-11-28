package com.kazakhpox.goetyfocuses;

import com.Polarice3.Goety.api.items.magic.IFocus;
import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.api.magic.SpellType;
import com.Polarice3.Goety.common.items.magic.DarkWand;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.casters.FocusCaster;
import com.leclowndu93150.thaumaturge.content.wands.WandVisHelper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Runs Goety's own wand logic ({@link DarkWand}) on a Thaumaturge caster. While it runs, every
 * soul-energy check and payment Goety makes is answered with the caster's vis instead.
 */
public final class GoetyCasting {
    private static final ThreadLocal<ItemStack> CASTER = new ThreadLocal<>();
    private static DarkWand darkWand;

    private GoetyCasting() {}

    public static boolean hasGoetyFocus(ItemStack stack) {
        return stack.getItem() instanceof FocusCaster caster && caster.socketedFocus(stack).getItem() instanceof IFocus;
    }

    public static DarkWand wand() {
        if (darkWand == null) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("goety", "dark_wand"));
            darkWand = item instanceof DarkWand w ? w : new DarkWand();
        }
        return darkWand;
    }

    /** Runs Goety wand code with {@code caster} as the vis source. */
    public static <T> T with(ItemStack caster, Supplier<T> action) {
        ItemStack previous = CASTER.get();
        CASTER.set(caster);
        try {
            return action.get();
        } finally {
            CASTER.set(previous);
        }
    }

    public static void run(ItemStack caster, Runnable action) {
        with(caster, () -> {
            action.run();
            return null;
        });
    }

    /** The caster currently paying in vis, or null outside a Goety cast. */
    public static @Nullable ItemStack activeCaster() {
        return CASTER.get();
    }

    /** Checks (and with {@code doit}, pays) the vis equivalent of {@code souls} soul energy. */
    public static boolean payVis(ItemStack caster, Player player, int souls, boolean doit) {
        if (souls <= 0 || player.getAbilities().instabuild) {
            return true;
        }
        int centivis = (int) Math.ceil(souls * Config.VIS_PER_SOUL.get() * 100.0);
        if (centivis <= 0) {
            return true;
        }
        Map<ResourceKey<IAspect>, Integer> costs = split(centivis, aspectsFor(caster));
        return WandVisHelper.payCosts(caster, player, costs, doit, false);
    }

    private static Map<ResourceKey<IAspect>, Integer> split(int centivis, List<ResourceKey<IAspect>> aspects) {
        Map<ResourceKey<IAspect>, Integer> out = new LinkedHashMap<>();
        int each = centivis / aspects.size();
        int rest = centivis - each * aspects.size();
        for (ResourceKey<IAspect> a : aspects) {
            int amount = each + (rest-- > 0 ? 1 : 0);
            if (amount > 0) {
                out.merge(a, amount, Integer::sum);
            }
        }
        return out;
    }

    /** Primal aspects that pay for each Goety school of magic. */
    static List<ResourceKey<IAspect>> aspectsFor(ItemStack caster) {
        SpellType type = SpellType.NONE;
        ItemStack focus = ((FocusCaster) caster.getItem()).socketedFocus(caster);
        if (focus.getItem() instanceof IFocus f) {
            ISpell spell = f.getSpell();
            if (spell != null && spell.getSpellType() != null) {
                type = spell.getSpellType();
            }
        }
        return switch (type) {
            case NECROMANCY -> List.of(TTAspects.PERDITIO, TTAspects.TERRA);
            case NETHER -> List.of(TTAspects.IGNIS);
            case ILL -> List.of(TTAspects.PERDITIO, TTAspects.ORDO);
            case FROST -> List.of(TTAspects.AQUA);
            case GEOMANCY -> List.of(TTAspects.TERRA);
            case WIND -> List.of(TTAspects.AER);
            case STORM -> List.of(TTAspects.AER, TTAspects.IGNIS);
            case ABYSS -> List.of(TTAspects.AQUA, TTAspects.PERDITIO);
            case WILD -> List.of(TTAspects.TERRA, TTAspects.AQUA);
            case VOID -> List.of(TTAspects.PERDITIO, TTAspects.ORDO);
            default -> List.of(TTAspects.AER, TTAspects.IGNIS, TTAspects.AQUA, TTAspects.TERRA, TTAspects.ORDO,
                    TTAspects.PERDITIO);
        };
    }

    /** Stable radial-menu key for a Goety focus (see FocusItemsMixin#sortKey). */
    public static String sortKey(ItemStack focus) {
        StringBuilder key = new StringBuilder(focus.getItem().getDescriptionId());
        if (focus.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
            key.append('|').append(focus.getHoverName().getString());
        }
        focus.getTagEnchantments().entrySet().stream()
                .map(e -> e.getKey().getRegisteredName() + "=" + e.getIntValue())
                .sorted()
                .forEach(s -> key.append('|').append(s));
        return key.toString();
    }

    /** Focus colour by school, used by Thaumaturge's wand renderer and HUD. */
    public static int colorFor(ItemStack focus) {
        if (!(focus.getItem() instanceof IFocus f) || f.getSpell() == null) {
            return 0xFFFFFF;
        }
        return switch (f.getSpell().getSpellType()) {
            case NECROMANCY -> 0x6FD3B5;
            case NETHER -> 0xFF6A1F;
            case ILL -> 0x8C8C8C;
            case FROST -> 0x9EE6FF;
            case GEOMANCY -> 0x8B6B3D;
            case WIND -> 0xE8F5F0;
            case STORM -> 0xFFE45C;
            case ABYSS -> 0x2A6FB0;
            case WILD -> 0x5DBB3F;
            case VOID -> 0x9B4DCA;
            default -> 0xC8A2FF;
        };
    }
}
