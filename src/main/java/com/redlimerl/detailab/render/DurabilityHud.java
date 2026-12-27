package com.redlimerl.detailab.render;

import com.redlimerl.detailab.config.DetailArmorBarConfig;
import dev.eclipseui.EclipseUI;
import dev.eclipseui.api.hud.PreviewItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

import static com.redlimerl.detailab.DetailArmorBar.getConfig;

public final class DurabilityHud {
    private static final int ICON_SIZE = 16;
    private static final int ROW_HEIGHT = 20;
    private static final int TEXT_X = 20;
    private static final int TEXT_Y = 4;

    private static final EquipmentSlot[] ARMOR_SLOTS = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private static final EquipmentSlot[] HELD_SLOTS = { EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND };

    private DurabilityHud() {
    }

    public static void render(GuiGraphicsExtractor context) {
        Minecraft client = Minecraft.getInstance();
        DetailArmorBarConfig.Options options = getConfig().getOptions();
        if (!options.toggleDurabilityOverlay || EclipseUI.isHudEditorOpen() || isHudHidden(client)) {
            return;
        }

        if (client.player == null || client.gameMode == null || !client.gameMode.canHurtPlayer()) {
            return;
        }

        List<ItemStack> items = getItems(client.player);
        if (!items.isEmpty()) {
            options.durabilityHudPlacement.render(context, getWidth(items), getHeight(items), graphics -> renderItems(graphics, items));
        }
    }

    public static void renderPreview(GuiGraphicsExtractor context) {
        renderItems(context, getPreviewItems());
    }

    public static int getPreviewWidth() {
        return getWidth(getPreviewItems());
    }

    public static int getPreviewHeight() {
        return getHeight(getPreviewItems());
    }

    private static boolean isHudHidden(Minecraft client) {
        //? if minecraft_26_1 {
        /*return client.options.hideGui;
        *///?} else {
        return client.gui.hud.isHidden();
        //?}
    }

    private static List<ItemStack> getItems(Player player) {
        List<ItemStack> items = new ArrayList<>();
        addItems(items, player, ARMOR_SLOTS);
        if (getConfig().getOptions().toggleDurabilityHudHeldItems) {
            addItems(items, player, HELD_SLOTS);
        }
        return items;
    }

    private static void addItems(List<ItemStack> items, Player player, EquipmentSlot[] slots) {
        for (EquipmentSlot slot : slots) {
            ItemStack itemStack = player.getItemBySlot(slot);
            if (!itemStack.isEmpty() && itemStack.getMaxDamage() > 0) {
                items.add(itemStack);
            }
        }
    }

    private static List<ItemStack> getPreviewItems() {
        List<ItemStack> items = new ArrayList<>();
        items.add(getPreviewItem(Items.DIAMOND_HELMET, 363, 0));
        items.add(getPreviewItem(Items.NETHERITE_CHESTPLATE, 592, 148));
        items.add(getPreviewItem(Items.DIAMOND_LEGGINGS, 495, 297));
        items.add(getPreviewItem(Items.NETHERITE_BOOTS, 481, 433));
        if (getConfig().getOptions().toggleDurabilityHudHeldItems) {
            items.add(getPreviewItem(Items.DIAMOND_PICKAXE, 1561, 312));
            items.add(getPreviewItem(Items.SHIELD, 336, 0));
        }
        return items;
    }

    private static ItemStack getPreviewItem(Item item, int maxDamage, int damage) {
        ItemStack itemStack = PreviewItems.of(item);
        itemStack.set(DataComponents.MAX_DAMAGE, maxDamage);
        itemStack.set(DataComponents.DAMAGE, damage);
        return itemStack;
    }

    private static int getHeight(List<ItemStack> items) {
        return (items.size() - 1) * ROW_HEIGHT + ICON_SIZE;
    }

    private static int getWidth(List<ItemStack> items) {
        int textWidth = 0;
        for (ItemStack itemStack : items) {
            int maxDamage = itemStack.getMaxDamage();
            textWidth = Math.max(textWidth, Minecraft.getInstance().font.width(getText(maxDamage, maxDamage)));
        }
        return TEXT_X + textWidth;
    }

    private static void renderItems(GuiGraphicsExtractor context, List<ItemStack> items) {
        int y = 0;
        for (ItemStack itemStack : items) {
            int maxDamage = itemStack.getMaxDamage();
            int remaining = maxDamage - itemStack.getDamageValue();
            context.item(itemStack, 0, y);
            context.text(Minecraft.getInstance().font, getText(remaining, maxDamage), TEXT_X, y + TEXT_Y, getColor((float) remaining / maxDamage), true);
            y += ROW_HEIGHT;
        }
    }

    private static String getText(int remaining, int maxDamage) {
        return switch (getConfig().getOptions().durabilityHudDisplay) {
            case PERCENTAGE -> Math.round(remaining * 100f / maxDamage) + "%";
            case REMAINING -> String.valueOf(remaining);
            case REMAINING_AND_MAX -> remaining + "/" + maxDamage;
        };
    }

    /**
     * @return ARGB color
     */
    private static int getColor(float durability) {
        int green = durability > 0.5f ? 255 : (int) (255 * durability * 2);
        int blue = durability > 0.5f ? (int) (255 * (durability - 0.5f) * 2) : 0;
        return 0xFFFF0000 | (green << 8) | blue;
    }
}
