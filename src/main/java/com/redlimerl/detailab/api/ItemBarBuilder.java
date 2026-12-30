package com.redlimerl.detailab.api;

import com.redlimerl.detailab.DetailArmorBar;
import com.redlimerl.detailab.api.render.CustomArmorBar;
import com.redlimerl.detailab.api.render.ItemBarRenderManager;
import com.redlimerl.detailab.compat.DeprecatedApiUsage;
import com.redlimerl.detailab.data.ArmorBarRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import org.apache.logging.log4j.Level;

import java.util.function.Function;

/**
 * @deprecated This is part of the v1 API, which will be removed in 6.0.0. Icons can be added with JSON files instead.
 */
@Deprecated(since = "5.5.0", forRemoval = true)
@SuppressWarnings("removal")
public class ItemBarBuilder {
    private Item item;
    private Function<ItemStack, ItemBarRenderManager> predicate;


    /**
     * Specifies the {@link Item} on which the armor bar will appear when equipped.
     * @throws IllegalStateException If [item] is not Wearable, an error occurs.
     */
    public ItemBarBuilder item(Item item) {
        this.item = item;
        return this;
    }


    /**
     * Specifies the render options for the Armor Bar.
     * @see ItemBarRenderManager
     */
    public ItemBarBuilder render(Function<ItemStack, ItemBarRenderManager> renderManager) {
        predicate = renderManager;
        return this;
    }

    /**
     * Registers the Custom Armor Bar so that it can be displayed.
     * @throws IllegalStateException Not all items have been initialized. check out item, render.
     * @throws IllegalStateException If {@link #item} is not Wearable, an error occurs.
     */
    public void register() {
        DeprecatedApiUsage.report();
        if (item == null) {
            throw new IllegalStateException("The item is missing");
        }
        if (predicate == null) {
            throw new IllegalStateException("The render options are missing");
        }

        ArmorBarRegistry.getStaticItemBars().put(item, new CustomArmorBar(predicate));
        DetailArmorBar.LOGGER.log(Level.INFO, "Successfully registered '"+ BuiltInRegistries.ITEM.getKey(item) + "'!");
    }
}
