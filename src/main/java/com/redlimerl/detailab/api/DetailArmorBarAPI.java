package com.redlimerl.detailab.api;

import com.redlimerl.detailab.api.render.CustomArmorBar;
import com.redlimerl.detailab.compat.DeprecatedApiUsage;
import com.redlimerl.detailab.data.ArmorBarLoader;
import com.redlimerl.detailab.data.ArmorBarRegistry;
import net.minecraft.world.item.Item;
import java.util.Map;

/**
 * @deprecated This is part of the v1 API, which will be removed in 6.0.0. Icons can be added with JSON files instead.
 */
@Deprecated(since = "5.5.0", forRemoval = true)
@SuppressWarnings("removal")
public class DetailArmorBarAPI {
    public static ArmorBarBuilder customArmorBarBuilder() {
        return new ArmorBarBuilder();
    }
    public static ItemBarBuilder customItemBarBuilder() {
        return new ItemBarBuilder();
    }

    public static final ArmorBarLoader LOADER = ArmorBarRegistry.LOADER;

    public static Map<Item, CustomArmorBar> getArmorBarList() {
        DeprecatedApiUsage.report();
        return LOADER.isLoaded() ? LOADER.getArmorList() : ArmorBarRegistry.getStaticArmorBars();
    }
    public static Map<Item, CustomArmorBar> getItemBarList() {
        DeprecatedApiUsage.report();
        return LOADER.isLoaded() ? LOADER.getItemList() : ArmorBarRegistry.getStaticItemBars();
    }

    public static Map<Item, CustomArmorBar> getStaticArmorBarList() {
        DeprecatedApiUsage.report();
        return ArmorBarRegistry.getStaticArmorBars();
    }
    public static Map<Item, CustomArmorBar> getStaticItemBarList() {
        DeprecatedApiUsage.report();
        return ArmorBarRegistry.getStaticItemBars();
    }
}
