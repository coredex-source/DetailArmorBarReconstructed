package com.redlimerl.detailab.data;

import com.redlimerl.detailab.api.render.ArmorBarRenderManager;
import com.redlimerl.detailab.api.render.CustomArmorBar;
import com.redlimerl.detailab.api.render.ItemBarRenderManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * The registered armor and item icons. The mod reads them from here and not from the deprecated v1 API,
 * which would report the mod itself. Definitions from resource packs win over icons registered from code.
 */
@SuppressWarnings("removal")
public final class ArmorBarRegistry {

    public static final ArmorBarLoader LOADER = new ArmorBarLoader();
    private static final Map<Item, CustomArmorBar> STATIC_ARMOR_BARS = new ConcurrentHashMap<>();
    private static final Map<Item, CustomArmorBar> STATIC_ITEM_BARS = new ConcurrentHashMap<>();

    private ArmorBarRegistry() {
    }

    public static void registerDefaultArmor(Function<ItemStack, ArmorBarRenderManager> render, Item... items) {
        CustomArmorBar armorBar = new CustomArmorBar(render);
        for (Item item : items) {
            STATIC_ARMOR_BARS.putIfAbsent(item, armorBar);
        }
    }

    public static void registerDefaultItem(Function<ItemStack, ItemBarRenderManager> render, Item item) {
        STATIC_ITEM_BARS.putIfAbsent(item, new CustomArmorBar(render));
    }

    public static @Nullable CustomArmorBar getArmorBar(Item item) {
        CustomArmorBar definition = LOADER.getArmorDefinitions().get(item);
        return definition != null ? definition : STATIC_ARMOR_BARS.get(item);
    }

    public static @Nullable CustomArmorBar getItemBar(Item item) {
        CustomArmorBar definition = LOADER.getItemDefinitions().get(item);
        return definition != null ? definition : STATIC_ITEM_BARS.get(item);
    }

    public static Map<Item, CustomArmorBar> getStaticArmorBars() {
        return STATIC_ARMOR_BARS;
    }

    public static Map<Item, CustomArmorBar> getStaticItemBars() {
        return STATIC_ITEM_BARS;
    }
}
