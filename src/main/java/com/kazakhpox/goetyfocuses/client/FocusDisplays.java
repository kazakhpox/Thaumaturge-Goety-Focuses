package com.kazakhpox.goetyfocuses.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.kazakhpox.goetyfocuses.GoetyFocuses;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * Special looks for particular foci inside the case, from {@code assets/<any>/focus_display.json}
 * (resource packs can add or override entries). Each entry maps a focus item id to a display:
 * <pre>
 * "goety:crafting_focus": { "type": "item",  "item": "minecraft:crafting_table", "scale": 0.8 }
 * "goety:biting_focus":   { "type": "fangs", "texture": "minecraft:textures/entity/illager/evoker_fangs.png" }
 * </pre>
 * {@code scale} multiplies the default size; {@code spin} (default true) turns the display.
 */
public final class FocusDisplays {
    public sealed interface Display permits ItemDisplay, FangsDisplay {
        float scale();
        boolean spin();
    }

    public record ItemDisplay(ItemStack stack, float scale, boolean spin) implements Display {}

    public record FangsDisplay(ResourceLocation texture, float scale, boolean spin) implements Display {}

    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(GoetyFocuses.MODID, "focus_display.json");
    private static final ResourceLocation DEFAULT_FANGS =
            ResourceLocation.withDefaultNamespace("textures/entity/illager/evoker_fangs.png");
    private static Map<Item, Display> displays = Map.of();

    private FocusDisplays() {}

    public static @Nullable Display of(ItemStack focus) {
        return displays.get(focus.getItem());
    }

    public static void reload(ResourceManager resources) {
        Map<Item, Display> out = new HashMap<>();
        for (Resource resource : resources.getResourceStack(FILE)) {
            try (Reader reader = resource.openAsReader()) {
                for (Map.Entry<String, JsonElement> e : JsonParser.parseReader(reader).getAsJsonObject().entrySet()) {
                    if (e.getKey().startsWith("_")) {
                        continue;
                    }
                    Item focus = BuiltInRegistries.ITEM.get(ResourceLocation.parse(e.getKey()));
                    Display display = parse(e.getValue().getAsJsonObject());
                    if (focus != Items.AIR && display != null) {
                        out.put(focus, display);
                    }
                }
            } catch (Exception ex) {
                GoetyFocuses.LOGGER.error("Bad focus display file in {}", resource.sourcePackId(), ex);
            }
        }
        displays = Map.copyOf(out);
    }

    private static @Nullable Display parse(JsonObject o) {
        float scale = o.has("scale") ? o.get("scale").getAsFloat() : 1.0F;
        boolean spin = !o.has("spin") || o.get("spin").getAsBoolean();
        String type = o.has("type") ? o.get("type").getAsString() : "item";
        return switch (type) {
            case "item" -> {
                Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(o.get("item").getAsString()));
                yield item == Items.AIR ? null : new ItemDisplay(new ItemStack(item), scale, spin);
            }
            case "fangs" -> new FangsDisplay(
                    o.has("texture") ? ResourceLocation.parse(o.get("texture").getAsString()) : DEFAULT_FANGS, scale, spin);
            default -> null;
        };
    }
}
