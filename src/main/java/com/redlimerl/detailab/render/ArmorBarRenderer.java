package com.redlimerl.detailab.render;

import com.redlimerl.detailab.DetailArmorBar;
import com.redlimerl.detailab.api.render.CustomArmorBar;
import com.redlimerl.detailab.config.ConfigEnumType.Animation;
import com.redlimerl.detailab.config.ConfigEnumType.DurabilityThreshold;
import net.minecraft.resources.Identifier;
import com.redlimerl.detailab.config.ConfigEnumType.ProtectionEffect;
import com.redlimerl.detailab.data.ArmorBarRegistry;
import dev.eclipseui.EclipseUI;
import dev.eclipseui.api.hud.PreviewItems;
import dev.eclipseui.util.Dim2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if minecraft_26_1 {
/*import net.minecraft.client.gui.Gui;
*///?} else {
import net.minecraft.client.gui.Hud;
//?}
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;

import java.awt.*;
import java.util.List;
import java.util.*;

import static com.redlimerl.detailab.DetailArmorBar.GUI_ARMOR_BAR;
import static com.redlimerl.detailab.DetailArmorBar.getConfig;

@SuppressWarnings("removal")
public class ArmorBarRenderer {
    private static final class Tuple<A, B> {
        private final A a;
        private final B b;

        private Tuple(A a, B b) {
            this.a = a;
            this.b = b;
        }

        private A getA() {
            return a;
        }

        private B getB() {
            return b;
        }
    }

    static class LevelData {
        int level;
        int count;
        LevelData(int level, int count) {
            this.level = level;
            this.count = count;
        }
    }

    public static final ArmorBarRenderer INSTANCE = new ArmorBarRenderer();
    public static long LAST_THORNS = 0L;
    public static long LAST_MENDING = 0L;
    private boolean pendingDurabilityFlash = false;
    private long activeDurabilityStartTick = -1L;
    private long nextDurabilityCanStartTick = -1L;

    private static Color getProtectColor(int g, int p, int e, int f, int a) {
        int alpha = ArmorEffectUtils.getEffectAlpha(80, 0.65f);

        var options = getConfig().getOptions();

        if (g > 0) return ArmorEffectUtils.withAlpha(options.getProtectionColorGeneric(), alpha);
        if (p > 0) return ArmorEffectUtils.withAlpha(options.getProtectionColorProjectile(), alpha);
        if (e > 0) return ArmorEffectUtils.withAlpha(options.getProtectionColorBlast(), alpha);
        if (f > 0) return ArmorEffectUtils.withAlpha(options.getProtectionColorFire(), alpha);
        if (a > 0) return new Color(255, 255, 255, alpha);
        return Color.WHITE;
    }

    // Make sure this method is properly defined
    private static Color getProtectColor(int[] s) {
        if (s == null || s.length < 5) {
            return Color.WHITE;
        }
        return getProtectColor(s[0], s[1], s[2], s[3], s[4]);
    }
    
    // Add this new method to apply animations to uniform color
    private static Color getAnimatedUniformColor(Color baseColor) {
        return ArmorEffectUtils.applyEffectAlpha(baseColor, 80, 0.65f);
    }
    
    private static Color getThornColor() {
        if (getConfig().getOptions().effectThorn == Animation.STATIC) return Color.WHITE;
        
        long currentTime = DetailArmorBar.getTicks();
        long timeSinceLastHit = currentTime - LAST_THORNS;
        int totalDuration;

        switch (getConfig().getOptions().effectSpeed) {
            case VERY_SLOW -> totalDuration = 20;
            case SLOW -> totalDuration = 16;
            case FAST -> totalDuration = 8;
            case VERY_FAST -> totalDuration = 4;
            default -> totalDuration = 12;
        }
        
        // Calculate phase durations proportionally
        int phase1Duration = totalDuration / 2;  // First half: bright red
        int phase2Duration = phase1Duration + (totalDuration / 4);  // Next quarter: slightly dimmer
        
        // If no recent hit or animation completed, return static color
        if (LAST_THORNS == 0 || timeSinceLastHit > totalDuration) {
            return Color.WHITE;
        }
        
        // Create a quick flash effect with duration based on speed setting
        
        // First phase: bright red
        if (timeSinceLastHit < phase1Duration) {
            return new Color(255, 0, 0);
        } 
        // Second phase: slightly dimmer
        else if (timeSinceLastHit < phase2Duration) {
            return new Color(255, 60, 60);
        }
        // Last phase: fading out
        else {
            return new Color(255, 150, 150);
        }
    }

    private static Map<ResourceKey<Enchantment>, LevelData> getEnchantments(Iterable<ItemStack> equipment) {
        HashMap<ResourceKey<Enchantment>, LevelData> result = new HashMap<>();

        for (ItemStack itemStack : equipment) {
            if (!itemStack.isEmpty()) {
                EnchantmentHelper.getEnchantmentsForCrafting(itemStack).entrySet().forEach(enchantment -> {
                    ResourceKey<Enchantment> enchantType = enchantment.getKey().unwrapKey().orElse(null);
                    LevelData enchantData = result.getOrDefault(enchantType, new LevelData(0, 0));
                    enchantData.count++;
                    enchantData.level += enchantment.getIntValue();
                    if (enchantType == Enchantments.THORNS) enchantData.level += enchantment.getIntValue() - 1;
                    result.put(enchantType, enchantData);
                });
            }
        }

        return result;
    }

    private static LevelData getEnchantLevel(Iterable<ItemStack> equipment, ResourceKey<Enchantment> type) {
        return getEnchantments(equipment).getOrDefault(type, new LevelData(0, 0));
    }

    private static final Set<Identifier> EQUIPMENT_ARMOR_MODIFIER_IDS = new HashSet<>();

    private static CustomArmorBar getArmorBar(ItemStack itemStack) {
        CustomArmorBar armorBar = getConfig().getOptions().toggleArmorTypes ? ArmorBarRegistry.getArmorBar(itemStack.getItem()) : null;
        return armorBar != null ? armorBar : CustomArmorBar.DEFAULT;
    }

    private static List<Tuple<ItemStack, CustomArmorBar>> getArmorPoints(Player player) {
        ArrayList<Tuple<ItemStack, CustomArmorBar>> armorPoints = new ArrayList<>();
        ArrayList<Tuple<ItemStack, CustomArmorBar>> itemPoints = new ArrayList<>();
        Set<Identifier> equippedArmorModifierIds = new HashSet<>();

        // Stats from equipment
        for (var slot : EquipmentSlot.VALUES) {
            var itemStack = player.getItemBySlot(slot);
            if(itemStack.isEmpty()){
                continue;
            }

            var component = itemStack.get(DataComponents.ATTRIBUTE_MODIFIERS);
            if (component != null) {
                // Handle regular armor items (assign a type based on their material)
                CustomArmorBar barData = getArmorBar(itemStack);

                var armorModifier = ArmorBarUtils.getArmorModifier(itemStack, slot);
                int defense = 0;
                if (armorModifier != null) {
                    defense = (int) armorModifier.amount();
                    equippedArmorModifierIds.add(armorModifier.id());
                }
                for (int i = 0; i < defense; i++) {
                    armorPoints.add(new Tuple<>(itemStack, barData));
                }
            }

            // Special items (equippable with effects not described by the attribute system).
            CustomArmorBar itemBar = getConfig().getOptions().toggleItemBar ? ArmorBarRegistry.getItemBar(itemStack.getItem()) : null;
            if (itemBar != null) {
                // Only show items on the bar if they are unequippable or equipped to the correct slot.
                var equippableComponent = itemStack.get(DataComponents.EQUIPPABLE);
                if(!(equippableComponent == null || equippableComponent.slot() == slot)){ continue; }

                var pair = new Tuple<>(itemStack, itemBar);
                if(getConfig().getOptions().toggleSortSpecialItem){ // add later
                    itemPoints.add(pair); // left half
                    itemPoints.add(pair); // right half
                }else{ // add now
                    if (armorPoints.size() % 2 == 1) armorPoints.add(new Tuple<>(ItemStack.EMPTY, CustomArmorBar.EMPTY));
                    armorPoints.add(pair); // left half
                    armorPoints.add(pair); // right half
                }
            }
        }

        // Base stats
        int baseArmor = Mth.floor(player.getAttributeBaseValue(Attributes.ARMOR));
        for (int i = 0; i < baseArmor; i++) {
            armorPoints.add(new Tuple<>(ItemStack.EMPTY, CustomArmorBar.DEFAULT));
        }

        int syncedEquipmentArmor = 0;
        var armorAttribute = player.getAttribute(Attributes.ARMOR);
        if (armorAttribute != null) {
            EQUIPMENT_ARMOR_MODIFIER_IDS.removeIf(id -> !equippedArmorModifierIds.contains(id) && !armorAttribute.hasModifier(id));
            EQUIPMENT_ARMOR_MODIFIER_IDS.addAll(equippedArmorModifierIds);
            for (var modifier : armorAttribute.getModifiers()) {
                if (EQUIPMENT_ARMOR_MODIFIER_IDS.contains(modifier.id())) {
                    syncedEquipmentArmor += (int) modifier.amount();
                }
            }
        }

        int unrepresentedArmor = Math.max(0, player.getArmorValue() - baseArmor - syncedEquipmentArmor);
        for (int i = 0; i < unrepresentedArmor; i++) {
            armorPoints.add(new Tuple<>(ItemStack.EMPTY, CustomArmorBar.DEFAULT));
        }

        // Add items on second if that was the set option
        if(getConfig().getOptions().toggleSortSpecialItem){
            if (armorPoints.size() % 2 == 1) armorPoints.add(new Tuple<>(ItemStack.EMPTY, CustomArmorBar.EMPTY));
            armorPoints.addAll(itemPoints);
        }

        return armorPoints;
    }

    private final Minecraft client = Minecraft.getInstance();
    //? if minecraft_26_1 {
    /*private final Gui hud = client.gui;
    *///?} else {
    private final Hud hud = client.gui.hud;
    //?}
    private static final int ARMOR_POINTS_PER_ROW = 20;
    private static final int ARMOR_SLOTS_PER_ROW = 10;
    private static final int ARMOR_ROW_HEIGHT = 10;
    public static final int WIDTH = ARMOR_SLOTS_PER_ROW * 8 + 1;
    public static final int HEIGHT = 9;
    private static final int DEFAULT_DISTANCE_TO_BOTTOM = 49;
    private static int vanillaDistanceToBottom = DEFAULT_DISTANCE_TO_BOTTOM;
    private static final Map<Item, Integer> PREVIEW_ARMOR = new LinkedHashMap<>();

    static {
        PREVIEW_ARMOR.put(Items.NETHERITE_BOOTS, 3);
        PREVIEW_ARMOR.put(Items.DIAMOND_LEGGINGS, 6);
        PREVIEW_ARMOR.put(Items.NETHERITE_CHESTPLATE, 8);
        PREVIEW_ARMOR.put(Items.DIAMOND_HELMET, 3);
    }

    private boolean hasSameProtectionEnchantments(Iterable<ItemStack> equipment) {
        if (!getConfig().getOptions().toggleUniformColor) {
            return false;
        }
        
        int[] firstLevels = null;
        
        for (ItemStack item : equipment) {
            if (!item.isEmpty()) {
                int[] levels = ArmorEffectUtils.getProtectionLevels(item);
                if (firstLevels == null) {
                    firstLevels = levels;
                } else {
                    if (levels[0] != firstLevels[0] || levels[1] != firstLevels[1] ||
                        levels[2] != firstLevels[2] || levels[3] != firstLevels[3]) {
                        return false;
                    }
                }
            }
        }
        
        return firstLevels != null;
    }

    private int getRenderedArmorRows(int totalArmorPoint, boolean stackArmorBars) {
        if (totalArmorPoint <= 0) {
            return 0;
        }
        return stackArmorBars ? Mth.ceil(totalArmorPoint / (float) ARMOR_POINTS_PER_ROW) : 1;
    }

    private int getArmorRowStart(int totalArmorPoint, int rowIndex, boolean stackArmorBars) {
        int highestRowStart = Math.max(0, ((Math.max(totalArmorPoint, 1) - 1) / ARMOR_POINTS_PER_ROW) * ARMOR_POINTS_PER_ROW);
        if (!stackArmorBars || totalArmorPoint <= ARMOR_POINTS_PER_ROW) {
            return highestRowStart;
        }
        if (getConfig().getOptions().toggleStackUpward) {
            return rowIndex * ARMOR_POINTS_PER_ROW;
        }
        return Math.max(0, highestRowStart - (rowIndex * ARMOR_POINTS_PER_ROW));
    }

    private int getArmorRowY(int baseYPos, int rowIndex) {
        return baseYPos - (rowIndex * ARMOR_ROW_HEIGHT);
    }

    private int getArmorSlotX(int barX, int slotIndex, boolean inverseSlotOrder) {
        if (inverseSlotOrder) {
            return barX + (ARMOR_SLOTS_PER_ROW - 1 - slotIndex) * 8;
        }
        return barX + slotIndex * 8;
    }

    private boolean isRightHalf(boolean secondPoint, boolean inverseSlotOrder) {
        return secondPoint ^ inverseSlotOrder;
    }

    private int getEnchantHalf(boolean secondPoint, boolean inverseSlotOrder) {
        return isRightHalf(secondPoint, inverseSlotOrder) ? 1 : 2;
    }

    /**
     * Draws the armor bar where the player placed it.
     *
     * @param y Where the game would draw the armor bar
     */
    public void render(GuiGraphicsExtractor context, Player player, int y) {
        vanillaDistanceToBottom = context.guiHeight() - y;
        if (EclipseUI.isHudEditorOpen()) {
            return;
        }

        var options = getConfig().getOptions();
        var armorPoints = getArmorPoints(player);
        if (!options.toggleArmorOverflow && armorPoints.size() > ARMOR_POINTS_PER_ROW) {
            armorPoints = armorPoints.subList(0, ARMOR_POINTS_PER_ROW);
        }

        // Hide armor bar completely when no armor is worn to maintain vanilla parity
        if (armorPoints.isEmpty() && options.toggleHideBarWithoutArmor) {
            return;
        }

        var points = armorPoints;
        int renderedArmorRows = getRenderedArmorRows(points.size(), shouldStackArmorBars(points.size()));
        int height = HEIGHT + Math.max(0, renderedArmorRows - 1) * ARMOR_ROW_HEIGHT;
        options.armorBarPlacement.render(context, WIDTH, height, ArmorBarRenderer::getVanillaPosition,
            graphics -> renderArmorBar(graphics, ArmorBarUtils.getArmorItems(player), points, height - HEIGHT));
    }

    public void renderPreview(GuiGraphicsExtractor context) {
        var armorPoints = new ArrayList<Tuple<ItemStack, CustomArmorBar>>();
        PREVIEW_ARMOR.forEach((item, defense) -> {
            var itemStack = PreviewItems.of(item);
            armorPoints.addAll(Collections.nCopies(defense, new Tuple<>(itemStack, getArmorBar(itemStack))));
        });
        renderArmorPoints(context, armorPoints, 0, 0);
    }

    public static Dim2i getVanillaPosition(int screenWidth, int screenHeight, int width, int height) {
        int distanceToBottom = Minecraft.getInstance().player != null ? vanillaDistanceToBottom : DEFAULT_DISTANCE_TO_BOTTOM;
        return Dim2i.ofPosition(screenWidth / 2 - 91, screenHeight - distanceToBottom + HEIGHT - height);
    }

    private boolean shouldStackArmorBars(int totalArmorPoint) {
        return getConfig().getOptions().toggleStackArmorBars && totalArmorPoint > ARMOR_POINTS_PER_ROW;
    }

    private void renderArmorPoints(GuiGraphicsExtractor context, List<Tuple<ItemStack, CustomArmorBar>> armorPoints, int barX, int baseYPos) {
        var options = getConfig().getOptions();
        var totalArmorPoint = armorPoints.size();
        boolean stackArmorBars = shouldStackArmorBars(totalArmorPoint);
        int totalArmorRows = totalArmorPoint > 0 ? Mth.ceil(totalArmorPoint / (float) ARMOR_POINTS_PER_ROW) : 0;
        int renderedArmorRows = getRenderedArmorRows(totalArmorPoint, stackArmorBars);
        int overflowRowCount = Math.max(0, totalArmorRows - 1);

        // Render empty armor bar if no armor is worn but toggleEmptyBar is true
        if (totalArmorPoint == 0 && options.toggleEmptyBar) {
            for (int count = 0; count < ARMOR_SLOTS_PER_ROW; count++) {
                int xPos = getArmorSlotX(barX, count, options.toggleInverseSlot);
                CustomArmorBar.EMPTY.draw(ItemStack.EMPTY, context, xPos, baseYPos, false, false);
            }
        }

        //Default
        if (totalArmorPoint > 0) {
            for (int rowIndex = 0; rowIndex < renderedArmorRows; rowIndex++) {
                int rowStart = getArmorRowStart(totalArmorPoint, rowIndex, stackArmorBars);
                int rowEnd = Math.min(totalArmorPoint, rowStart + ARMOR_POINTS_PER_ROW);
                int rowYPos = getArmorRowY(baseYPos, rowIndex);

                for (int count = 0; count < ARMOR_SLOTS_PER_ROW; count++) {
                    int xPos = getArmorSlotX(barX, count, options.toggleInverseSlot);
                    int armorIndex = rowStart + count * 2;
                    int nextArmorIndex = armorIndex + 1;

                    if (nextArmorIndex < rowEnd) {
                        Tuple<ItemStack, CustomArmorBar> am1 = armorPoints.get(armorIndex);
                        Tuple<ItemStack, CustomArmorBar> am2 = armorPoints.get(nextArmorIndex);
                        if (am1.getB().looksLike(am1.getA(), am2.getB(), am2.getA())) {
                            am1.getB().draw(am1.getA(), context, xPos, rowYPos, false, false);
                        } else {
                            am2.getB().draw(am2.getA(), context, xPos, rowYPos, true, isRightHalf(true, options.toggleInverseSlot));
                            am1.getB().draw(am1.getA(), context, xPos, rowYPos, true, isRightHalf(false, options.toggleInverseSlot));
                        }
                        if (options.toggleMending && (hasMendingEnchant(am1.getA()) || hasMendingEnchant(am2.getA()))) {
                            drawSparkleOverlay(context, xPos, rowYPos);
                        }
                    } else if (armorIndex < rowEnd) {
                        CustomArmorBar.EMPTY.draw(ItemStack.EMPTY, context, xPos, rowYPos, false, false);
                        Tuple<ItemStack, CustomArmorBar> am = armorPoints.get(armorIndex);
                        am.getB().draw(am.getA(), context, xPos, rowYPos, true, isRightHalf(false, options.toggleInverseSlot));
                        if (options.toggleMending && hasMendingEnchant(am.getA())) {
                            drawSparkleOverlay(context, xPos, rowYPos);
                        }
                    } else {
                        CustomArmorBar.EMPTY.draw(ItemStack.EMPTY, context, xPos, rowYPos, false, false);
                    }
                }
            }

            if (!stackArmorBars && overflowRowCount > 0) {
                for (int i = 0; i < overflowRowCount; i++) {
                    int overflowXPos;
                    if (options.toggleInverseOverflowIcon) {
                        overflowXPos = barX + 79 + ((overflowRowCount - i) * 3);
                    } else {
                        overflowXPos = barX - 7 - ((overflowRowCount - i) * 3);
                    }
                    CustomArmorBar.DEFAULT.draw(ItemStack.EMPTY, context, overflowXPos, baseYPos, false, false);
                }
            }
        }
    }

    private void renderArmorBar(GuiGraphicsExtractor context, List<ItemStack> armorItems, List<Tuple<ItemStack, CustomArmorBar>> armorPoints, int baseYPos) {
        var options = getConfig().getOptions();
        int barX = 0;

        var generic = getEnchantLevel(armorItems, Enchantments.PROTECTION);
        var projectile = getEnchantLevel(armorItems, Enchantments.PROJECTILE_PROTECTION);
        var explosive = getEnchantLevel(armorItems, Enchantments.BLAST_PROTECTION);
        var fire = getEnchantLevel(armorItems, Enchantments.FIRE_PROTECTION);
        var protectArr = new int[] { generic.level + generic.count, projectile.level, explosive.level, fire.level, 0 };
        var thorns = getEnchantLevel(armorItems, Enchantments.THORNS);

        var totalArmorPoint = armorPoints.size();
        var totalEnchants = Arrays.stream(protectArr).sum();
        boolean stackArmorBars = shouldStackArmorBars(totalArmorPoint);
        int renderedArmorRows = getRenderedArmorRows(totalArmorPoint, stackArmorBars);

        renderArmorPoints(context, armorPoints, barX, baseYPos);

        // Armor Trim Overlay
        if (options.toggleArmorTrims && totalArmorPoint > 0) {
            for (int rowIndex = 0; rowIndex < renderedArmorRows; rowIndex++) {
                int rowStart = getArmorRowStart(totalArmorPoint, rowIndex, stackArmorBars);
                int rowEnd = Math.min(totalArmorPoint, rowStart + ARMOR_POINTS_PER_ROW);
                int rowYPos = getArmorRowY(baseYPos, rowIndex);

                for (int count = 0; count < ARMOR_SLOTS_PER_ROW; count++) {
                    int xPos = getArmorSlotX(barX, count, options.toggleInverseSlot);
                    int armorIndex = rowStart + count * 2;
                    int nextArmorIndex = armorIndex + 1;
                    boolean hasFirstPoint = armorIndex < rowEnd;
                    boolean hasSecondPoint = nextArmorIndex < rowEnd;

                    if (hasFirstPoint || hasSecondPoint) {
                        ArmorTrimHandler.TrimMaterial firstTrimMaterial = null;
                        ArmorTrimHandler.TrimMaterial secondTrimMaterial = null;

                        if (hasFirstPoint) {
                            ItemStack armorItem = armorPoints.get(armorIndex).getA();
                            firstTrimMaterial = ArmorTrimHandler.getTrimMaterial(armorItem);
                        }

                        if (hasSecondPoint) {
                            ItemStack nextArmorItem = armorPoints.get(nextArmorIndex).getA();
                            secondTrimMaterial = ArmorTrimHandler.getTrimMaterial(nextArmorItem);
                        }

                        if (firstTrimMaterial != null && secondTrimMaterial != null) {
                            if (firstTrimMaterial == secondTrimMaterial) {
                                drawTrimOverlay(context, xPos, rowYPos, firstTrimMaterial, false, false);
                            } else {
                                drawTrimOverlay(context, xPos, rowYPos, firstTrimMaterial, true, isRightHalf(false, options.toggleInverseSlot));
                                drawTrimOverlay(context, xPos, rowYPos, secondTrimMaterial, true, isRightHalf(true, options.toggleInverseSlot));
                            }
                        } else if (firstTrimMaterial != null) {
                            drawTrimOverlay(context, xPos, rowYPos, firstTrimMaterial, true, isRightHalf(false, options.toggleInverseSlot));
                        } else if (secondTrimMaterial != null) {
                            drawTrimOverlay(context, xPos, rowYPos, secondTrimMaterial, true, isRightHalf(true, options.toggleInverseSlot));
                        }
                    }
                }
            }
        }

        //Mending Color
        if (options.toggleMending && totalArmorPoint != 0) {
            var mendingTime = DetailArmorBar.getTicks() - LAST_MENDING;
            var mendingSpeed = 3;

            if (mendingTime < (mendingSpeed * 4)) {
                if (mendingTime % (mendingSpeed * 2) < mendingSpeed) {
                    for (int rowIndex = 0; rowIndex < renderedArmorRows; rowIndex++) {
                        int rowStart = getArmorRowStart(totalArmorPoint, rowIndex, stackArmorBars);
                        int rowEnd = Math.min(totalArmorPoint, rowStart + ARMOR_POINTS_PER_ROW);
                        int rowYPos = getArmorRowY(baseYPos, rowIndex);

                        for (int count = 0; count < ARMOR_SLOTS_PER_ROW; count++) {
                            int xPos = getArmorSlotX(barX, count, options.toggleInverseSlot);
                            int armorIndex = rowStart + count * 2;

                            if (armorIndex >= rowEnd) {
                                if (options.toggleEmptyBar) {
                                    CustomArmorBar.DEFAULT.drawOutLine(ItemStack.EMPTY, context, xPos, rowYPos, false, false, Color.WHITE);
                                }
                            } else {
                                Tuple<ItemStack, CustomArmorBar> am = armorPoints.get(armorIndex);
                                am.getB().drawOutLine(am.getA(), context, xPos, rowYPos, false, false, Color.WHITE);
                            }
                        }
                    }
                }
            }
        }
        
        boolean protectionAnimationAvailable = options.toggleEnchants && totalEnchants > 0 && totalArmorPoint > 0;

        // Repeat alerts ON  → continuous pulsing while any item is at a threshold.
        // Repeat alerts OFF → single-shot flash driven by the event queue (once per crossing).
        boolean durabilityVisualApplicable = options.toggleDurabilityVisualEffect
            && totalArmorPoint > 0
            && hasAnyItemAtThreshold(armorPoints);

        int durabilityNotificationAlpha = -1;
        if (durabilityVisualApplicable && options.toggleRepeatedDurabilityNotifications) {
            // Continuous mode: drain queue (irrelevant here), pulse freely on the clock.
            while (com.redlimerl.detailab.events.DurabilityNotificationHandler.pollVisualWarning() != null) {}
            int speed = ArmorEffectUtils.getAnimationSpeed();
            durabilityNotificationAlpha = ArmorEffectUtils.getPulsingAlpha(DetailArmorBar.getTicks(), speed, 0.85f, false);
        } else if (options.toggleDurabilityVisualEffect) {
            // Single-shot mode: event queue drives the animation.
            updateDurabilityAnimationQueue(totalArmorPoint != 0, protectionAnimationAvailable);
            durabilityNotificationAlpha = getActiveDurabilityNotificationAlpha();
        } else {
            // Visual effects off: just drain the queue so it doesn't back up.
            while (com.redlimerl.detailab.events.DurabilityNotificationHandler.pollVisualWarning() != null) {}
        }
        // Only suppress protection when durability is actually visible (alpha > 0).
        boolean durabilityNotificationActive = durabilityNotificationAlpha > 0;

        //Armor Enchantments
        if (!durabilityNotificationActive && protectionAnimationAvailable) {
            if (options.toggleAlignEnchantments) {
                // New behavior - align with armor points
                // Check if uniform color is enabled
                boolean useUniformColor = options.toggleUniformColor;
                Color baseUniformColor = useUniformColor ? options.getUniformColor() : null;
                // Apply animation to the uniform color
                Color animatedUniformColor = baseUniformColor != null ? getAnimatedUniformColor(baseUniformColor) : null;

                for (int rowIndex = 0; rowIndex < renderedArmorRows; rowIndex++) {
                    int rowStart = getArmorRowStart(totalArmorPoint, rowIndex, stackArmorBars);
                    int rowEnd = Math.min(totalArmorPoint, rowStart + ARMOR_POINTS_PER_ROW);
                    int rowYPos = getArmorRowY(baseYPos, rowIndex);
                    int displayedArmorIcons = Math.min(ARMOR_SLOTS_PER_ROW, (int) Math.ceil((rowEnd - rowStart) / 2.0));

                    for (int count = 0; count < displayedArmorIcons; count++) {
                        int xPos = getArmorSlotX(barX, count, options.toggleInverseSlot);
                        int armorIndex = rowStart + count * 2;
                        int nextArmorIndex = armorIndex + 1;
                        boolean hasFirstPoint = armorIndex < rowEnd;
                        boolean hasSecondPoint = nextArmorIndex < rowEnd;

                        if (hasFirstPoint || hasSecondPoint) {
                            if (useUniformColor) {
                                if (hasFirstPoint && hasSecondPoint) {
                                    drawEnchantTexture(context, xPos, rowYPos, animatedUniformColor, 0);
                                } else if (hasFirstPoint) {
                                    drawEnchantTexture(context, xPos, rowYPos, animatedUniformColor, getEnchantHalf(false, options.toggleInverseSlot));
                                } else if (hasSecondPoint) {
                                    drawEnchantTexture(context, xPos, rowYPos, animatedUniformColor, getEnchantHalf(true, options.toggleInverseSlot));
                                }
                            } else {
                                if (hasFirstPoint) {
                                    ItemStack armorItem = armorPoints.get(armorIndex).getA();
                                    if (!armorItem.isEmpty()) {
                                        var armorGeneric = getEnchantLevel(Collections.singleton(armorItem), Enchantments.PROTECTION);
                                        var armorProjectile = getEnchantLevel(Collections.singleton(armorItem), Enchantments.PROJECTILE_PROTECTION);
                                        var armorExplosive = getEnchantLevel(Collections.singleton(armorItem), Enchantments.BLAST_PROTECTION);
                                        var armorFire = getEnchantLevel(Collections.singleton(armorItem), Enchantments.FIRE_PROTECTION);
                                        var armorProtectArr = new int[] { armorGeneric.level, armorProjectile.level, armorExplosive.level, armorFire.level, 0 };
                                        if (Arrays.stream(armorProtectArr).sum() > 0) {
                                            if (hasSecondPoint) {
                                                ItemStack nextArmorItem = armorPoints.get(nextArmorIndex).getA();
                                                if (!nextArmorItem.isEmpty()) {
                                                    var nextGeneric = getEnchantLevel(Collections.singleton(nextArmorItem), Enchantments.PROTECTION);
                                                    var nextProjectile = getEnchantLevel(Collections.singleton(nextArmorItem), Enchantments.PROJECTILE_PROTECTION);
                                                    var nextExplosive = getEnchantLevel(Collections.singleton(nextArmorItem), Enchantments.BLAST_PROTECTION);
                                                    var nextFire = getEnchantLevel(Collections.singleton(nextArmorItem), Enchantments.FIRE_PROTECTION);
                                                    if (armorGeneric.level == nextGeneric.level && 
                                                        armorProjectile.level == nextProjectile.level &&
                                                        armorExplosive.level == nextExplosive.level &&
                                                        armorFire.level == nextFire.level) {
                                                        drawEnchantTexture(context, xPos, rowYPos, getProtectColor(armorProtectArr), 0);
                                                    } else {
                                                        drawEnchantTexture(context, xPos, rowYPos, getProtectColor(armorProtectArr), getEnchantHalf(false, options.toggleInverseSlot));
                                                    }
                                                } else {
                                                    drawEnchantTexture(context, xPos, rowYPos, getProtectColor(armorProtectArr), getEnchantHalf(false, options.toggleInverseSlot));
                                                }
                                            } else {
                                                drawEnchantTexture(context, xPos, rowYPos, getProtectColor(armorProtectArr), getEnchantHalf(false, options.toggleInverseSlot));
                                            }
                                        }
                                    }
                                }

                                if (hasSecondPoint) {
                                    ItemStack nextArmorItem = armorPoints.get(nextArmorIndex).getA();
                                    if (!nextArmorItem.isEmpty()) {
                                        var nextGeneric = getEnchantLevel(Collections.singleton(nextArmorItem), Enchantments.PROTECTION);
                                        var nextProjectile = getEnchantLevel(Collections.singleton(nextArmorItem), Enchantments.PROJECTILE_PROTECTION);
                                        var nextExplosive = getEnchantLevel(Collections.singleton(nextArmorItem), Enchantments.BLAST_PROTECTION);
                                        var nextFire = getEnchantLevel(Collections.singleton(nextArmorItem), Enchantments.FIRE_PROTECTION);
                                        var nextProtectArr = new int[] { nextGeneric.level, nextProjectile.level, nextExplosive.level, nextFire.level, 0 };

                                        if (Arrays.stream(nextProtectArr).sum() > 0) {
                                            if (hasFirstPoint) {
                                                ItemStack armorItem = armorPoints.get(armorIndex).getA();
                                                if (!armorItem.isEmpty()) {
                                                    var armorGeneric = getEnchantLevel(Collections.singleton(armorItem), Enchantments.PROTECTION);
                                                    var armorProjectile = getEnchantLevel(Collections.singleton(armorItem), Enchantments.PROJECTILE_PROTECTION);
                                                    var armorExplosive = getEnchantLevel(Collections.singleton(armorItem), Enchantments.BLAST_PROTECTION);
                                                    var armorFire = getEnchantLevel(Collections.singleton(armorItem), Enchantments.FIRE_PROTECTION);

                                                    if (armorGeneric.level != nextGeneric.level || 
                                                        armorProjectile.level != nextProjectile.level ||
                                                        armorExplosive.level != nextExplosive.level ||
                                                        armorFire.level != nextFire.level) {
                                                        drawEnchantTexture(context, xPos, rowYPos, getProtectColor(nextProtectArr), getEnchantHalf(true, options.toggleInverseSlot));
                                                    }
                                                }
                                            } else {
                                                drawEnchantTexture(context, xPos, rowYPos, getProtectColor(nextProtectArr), getEnchantHalf(true, options.toggleInverseSlot));
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Original behavior - based on enchantment levels
                int maxSlots = stackArmorBars ? renderedArmorRows * ARMOR_SLOTS_PER_ROW : ARMOR_SLOTS_PER_ROW;

                for (int count = 0; count * 2 + 1 <= totalEnchants; count++) {
                    if (count >= maxSlots) break;

                    int rowIndex = stackArmorBars ? count / ARMOR_SLOTS_PER_ROW : 0;
                    int slotIndex = count % ARMOR_SLOTS_PER_ROW;
                    int xPos = getArmorSlotX(barX, slotIndex, options.toggleInverseSlot);
                    int rowYPos = getArmorRowY(baseYPos, rowIndex);
                    
                    if (count * 2 + 1 < totalEnchants) {
                        var min = -1;
                        var max = -1;
                        for (int pw = 0; pw < 5; pw++) {
                            if (min == -1 && protectArr[pw] > 1) {
                                min = pw;
                                break;
                            } else if (min == -1 && protectArr[pw] == 1) {
                                min = pw;
                            } else if (min != -1 && max == -1 && protectArr[pw] >= 1) max = pw;
                        }
                        if (min != -1 && max != -1) {
                            drawEnchantTexture(context, xPos, rowYPos, getProtectColor(protectArr), getEnchantHalf(false, options.toggleInverseSlot));
                            protectArr[min] = 0;
                            drawEnchantTexture(context, xPos, rowYPos, getProtectColor(protectArr), getEnchantHalf(true, options.toggleInverseSlot));
                            protectArr[max] -= 1;
                        } else {
                            drawEnchantTexture(context, xPos, rowYPos, getProtectColor(protectArr), 0);
                            protectArr[min] -= 2;
                        }
                    }
                    if (count * 2 + 1 == totalEnchants) {
                        drawEnchantTexture(context, xPos, rowYPos, getProtectColor(protectArr), getEnchantHalf(false, options.toggleInverseSlot));
                    }
                }
            }
        }

        //Thorns Check
        if (options.toggleThorns && thorns.level > 0 && totalArmorPoint > 0) {
            Color thornsColor = getThornColor();
            
            if (options.toggleAlignEnchantments) {
                // New behavior - align thorns with armor points (similar to protection overlay)

                for (int rowIndex = 0; rowIndex < renderedArmorRows; rowIndex++) {
                    int rowStart = getArmorRowStart(totalArmorPoint, rowIndex, stackArmorBars);
                    int rowEnd = Math.min(totalArmorPoint, rowStart + ARMOR_POINTS_PER_ROW);
                    int rowYPos = getArmorRowY(baseYPos, rowIndex);
                    int displayedArmorIcons = Math.min(ARMOR_SLOTS_PER_ROW, (int) Math.ceil((rowEnd - rowStart) / 2.0));

                    for (int count = 0; count < displayedArmorIcons; count++) {
                        int xPos = getArmorSlotX(barX, count, options.toggleInverseSlot);
                        int armorIndex = rowStart + count * 2;
                        int nextArmorIndex = armorIndex + 1;
                        boolean hasFirstPoint = armorIndex < rowEnd;
                        boolean hasSecondPoint = nextArmorIndex < rowEnd;

                        if (hasFirstPoint || hasSecondPoint) {
                            boolean firstHasThorns = false;
                            boolean secondHasThorns = false;

                            if (hasFirstPoint) {
                                ItemStack armorItem = armorPoints.get(armorIndex).getA();
                                if (!armorItem.isEmpty()) {
                                    var thornLevel = getEnchantLevel(Collections.singleton(armorItem), Enchantments.THORNS);
                                    firstHasThorns = thornLevel.level > 0;
                                }
                            }

                            if (hasSecondPoint) {
                                ItemStack nextArmorItem = armorPoints.get(nextArmorIndex).getA();
                                if (!nextArmorItem.isEmpty()) {
                                    var thornLevel = getEnchantLevel(Collections.singleton(nextArmorItem), Enchantments.THORNS);
                                    secondHasThorns = thornLevel.level > 0;
                                }
                            }

                            if (firstHasThorns && secondHasThorns) {
                                InGameDrawer.drawTexture(GUI_ARMOR_BAR, context, xPos, rowYPos, 36, 18, thornsColor, false);
                            } else if (firstHasThorns) {
                                InGameDrawer.drawTexture(GUI_ARMOR_BAR, context, xPos, rowYPos, 27, 18, thornsColor, isRightHalf(false, options.toggleInverseSlot));
                            } else if (secondHasThorns) {
                                InGameDrawer.drawTexture(GUI_ARMOR_BAR, context, xPos, rowYPos, 27, 18, thornsColor, isRightHalf(true, options.toggleInverseSlot));
                            }
                        }
                    }
                }
            } else {
                // Original behavior - based on total thorns level
                int maxSlots = stackArmorBars ? renderedArmorRows * ARMOR_SLOTS_PER_ROW : ARMOR_SLOTS_PER_ROW;

                for (int count = 0; count < maxSlots; count++) {
                    if (count * 2 + 1 > thorns.level) break;

                    int rowIndex = stackArmorBars ? count / ARMOR_SLOTS_PER_ROW : 0;
                    int slotIndex = count % ARMOR_SLOTS_PER_ROW;
                    int xPos = getArmorSlotX(barX, slotIndex, options.toggleInverseSlot);
                    int rowYPos = getArmorRowY(baseYPos, rowIndex);
                    
                    if (count * 2 + 1 < thorns.level) {
                        InGameDrawer.drawTexture(GUI_ARMOR_BAR, context, xPos, rowYPos, 36, 18, thornsColor, false);
                    }
                    if (count * 2 + 1 == thorns.level) {
                        InGameDrawer.drawTexture(GUI_ARMOR_BAR, context, xPos, rowYPos, 27, 18, thornsColor, isRightHalf(false, options.toggleInverseSlot));
                    }
                }
            }
        }

        if (durabilityNotificationActive) {
            drawDurabilityNotificationEffect(
                context,
                armorPoints,
                barX,
                baseYPos,
                renderedArmorRows,
                totalArmorPoint,
                stackArmorBars,
                durabilityNotificationAlpha
            );
        }
    }

    private void updateDurabilityAnimationQueue(boolean hasArmorBar, boolean protectionAnimationAvailable) {
        var options = getConfig().getOptions();
        if (!hasArmorBar || !options.toggleDurabilityNotifications || !options.toggleDurabilityVisualEffect) {
            resetDurabilityAnimationQueue();
            return;
        }

        long currentTick = DetailArmorBar.getTicks();
        long animationDuration = getDurabilityAnimationDuration();

        if (activeDurabilityStartTick >= 0 && currentTick - activeDurabilityStartTick >= animationDuration) {
            if (protectionAnimationAvailable) {
                nextDurabilityCanStartTick = currentTick + animationDuration;
            }
            activeDurabilityStartTick = -1L;
        }

        // Consume all pending visual warnings; any new one marks a flash as pending
        while (com.redlimerl.detailab.events.DurabilityNotificationHandler.pollVisualWarning() != null) {
            pendingDurabilityFlash = true;
        }

        if (activeDurabilityStartTick < 0 && pendingDurabilityFlash &&
            canStartDurabilityAnimation(protectionAnimationAvailable)) {
            activeDurabilityStartTick = currentTick;
            pendingDurabilityFlash = false;
        }
    }

    private boolean canStartDurabilityAnimation(boolean protectionAnimationAvailable) {
        if (!protectionAnimationAvailable) {
            return true;
        }

        long currentTick = DetailArmorBar.getTicks();
        if (nextDurabilityCanStartTick > 0 && currentTick < nextDurabilityCanStartTick) {
            return false;
        }

        return switch (getConfig().getOptions().effectType) {
            case OUTLINE -> ArmorEffectUtils.getEffectAlpha(80, 0.65f) == 0;
            case AURA -> !isAuraProtectionFrameVisible();
            case STATIC, NONE -> true;
        };
    }

    private boolean isAuraProtectionFrameVisible() {
        float speedFactor = ArmorEffectUtils.getAnimationSpeedMultiplier();
        int tickDivisor = Math.max(1, Math.round(3.0f / speedFactor));
        long frame = (hud.getGuiTicks() / tickDivisor) % 36;
        return frame < 12;
    }

    private long getDurabilityAnimationDuration() {
        return ArmorEffectUtils.getAnimationSpeed() * 2L;
    }

    private int getActiveDurabilityNotificationAlpha() {
        if (activeDurabilityStartTick < 0) return -1;

        long elapsed = DetailArmorBar.getTicks() - activeDurabilityStartTick;
        if (elapsed < 0 || elapsed >= getDurabilityAnimationDuration()) {
            activeDurabilityStartTick = -1L;
            return -1;
        }

        int speed = ArmorEffectUtils.getAnimationSpeed();
        return ArmorEffectUtils.getPulsingAlpha(elapsed, speed, 0.85f, true);
    }

    private void resetDurabilityAnimationQueue() {
        pendingDurabilityFlash = false;
        activeDurabilityStartTick = -1L;
        nextDurabilityCanStartTick = -1L;
        // drain stale warnings so they don't fire after re-enable
        while (com.redlimerl.detailab.events.DurabilityNotificationHandler.pollVisualWarning() != null) {}
    }

    private void clearActiveDurabilityAnimation() {
        activeDurabilityStartTick = -1L;
    }

    private boolean hasAnyItemAtThreshold(List<Tuple<ItemStack, CustomArmorBar>> armorPoints) {
        for (Tuple<ItemStack, CustomArmorBar> tuple : armorPoints) {
            if (getItemDurabilityThreshold(tuple.getA()) != null) return true;
        }
        return false;
    }

    private DurabilityThreshold getItemDurabilityThreshold(ItemStack item) {
        if (item.isEmpty() || item.getMaxDamage() <= 0) return null;
        float pct = (1.0f - ((float) item.getDamageValue() / item.getMaxDamage())) * 100f;
        var options = getConfig().getOptions();
        DurabilityThreshold result = null;
        for (DurabilityThreshold t : DurabilityThreshold.values()) {
            boolean enabled = switch (t) {
                case HALF     -> options.toggleThreshold50;
                case QUARTER  -> options.toggleThreshold25;
                case LOW      -> options.toggleThreshold10;
                case CRITICAL -> options.toggleThreshold5;
            };
            if (enabled && pct <= t.getPercentage()) result = t;
        }
        return result;
    }

    private void drawDurabilityNotificationEffect(GuiGraphicsExtractor context,
                                                  List<Tuple<ItemStack, CustomArmorBar>> armorPoints,
                                                  int barX,
                                                  int baseYPos,
                                                  int renderedArmorRows,
                                                  int totalArmorPoint,
                                                  boolean stackArmorBars,
                                                  int notificationAlpha) {
        var options = getConfig().getOptions();

        for (int rowIndex = 0; rowIndex < renderedArmorRows; rowIndex++) {
            int rowStart = getArmorRowStart(totalArmorPoint, rowIndex, stackArmorBars);
            int rowEnd = Math.min(totalArmorPoint, rowStart + ARMOR_POINTS_PER_ROW);
            int rowYPos = getArmorRowY(baseYPos, rowIndex);
            int maxSlots = Math.min(ARMOR_SLOTS_PER_ROW, (int) Math.ceil((rowEnd - rowStart) / 2.0));

            for (int count = 0; count < maxSlots; count++) {
                int xPos = getArmorSlotX(barX, count, options.toggleInverseSlot);
                int armorIndex = rowStart + count * 2;
                int nextArmorIndex = armorIndex + 1;
                boolean hasFirst = armorIndex < rowEnd;
                boolean hasSecond = nextArmorIndex < rowEnd;

                DurabilityThreshold firstThreshold = hasFirst ? getItemDurabilityThreshold(armorPoints.get(armorIndex).getA()) : null;
                DurabilityThreshold secondThreshold = hasSecond ? getItemDurabilityThreshold(armorPoints.get(nextArmorIndex).getA()) : null;

                if (firstThreshold == null && secondThreshold == null) continue;

                Color firstColor = firstThreshold != null ? firstThreshold.getColorWithAlpha(notificationAlpha) : null;
                Color secondColor = secondThreshold != null ? secondThreshold.getColorWithAlpha(notificationAlpha) : null;

                if (firstThreshold != null && secondThreshold != null && firstThreshold == secondThreshold) {
                    armorPoints.get(armorIndex).getB().drawOutLine(armorPoints.get(armorIndex).getA(), context, xPos, rowYPos, false, false, firstColor);
                } else if (firstThreshold != null && secondThreshold != null) {
                    armorPoints.get(armorIndex).getB().drawOutLine(armorPoints.get(armorIndex).getA(), context, xPos, rowYPos, true, isRightHalf(false, options.toggleInverseSlot), firstColor);
                    armorPoints.get(nextArmorIndex).getB().drawOutLine(armorPoints.get(nextArmorIndex).getA(), context, xPos, rowYPos, true, isRightHalf(true, options.toggleInverseSlot), secondColor);
                } else if (firstThreshold != null) {
                    armorPoints.get(armorIndex).getB().drawOutLine(armorPoints.get(armorIndex).getA(), context, xPos, rowYPos, true, isRightHalf(false, options.toggleInverseSlot), firstColor);
                } else {
                    armorPoints.get(nextArmorIndex).getB().drawOutLine(armorPoints.get(nextArmorIndex).getA(), context, xPos, rowYPos, true, isRightHalf(true, options.toggleInverseSlot), secondColor);
                }
            }
        }
    }

    private void drawEnchantTexture(GuiGraphicsExtractor context, int x, int y, Color color, int half) {
        // Apply the animation speed calculation for aura mode as well
        int u = 0;
        int v = 0;
        
        // Calculate animation speed factor based on the config
        float speedFactor = ArmorEffectUtils.getAnimationSpeedMultiplier();
        
        // Apply speed factor to the animation timing
        var tickDivisor = Math.max(1, Math.round(3.0f / speedFactor));
        var t = (hud.getGuiTicks() / tickDivisor) % 36;

        if (getConfig().getOptions().effectType == ProtectionEffect.AURA) {
            if (t < 12) {
                u = (t % 12) * 9;
                v = 27 + (half * 9);
            }
        } else if (getConfig().getOptions().effectType == ProtectionEffect.OUTLINE) {
            u = 9 + (half * 9);
        } else if (getConfig().getOptions().effectType == ProtectionEffect.STATIC) {
            u = 9 + (half * 9); // Same texture position as outline
        } else return;

        InGameDrawer.drawTexture(GUI_ARMOR_BAR, context, x, y, u, v, color, false);
    }

    // Returns true if the item has the mending enchantment
    private boolean hasMendingEnchant(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return getEnchantLevel(Collections.singleton(stack), Enchantments.MENDING).level > 0;
    }

    // Draws a sparkle overlay at the given position
    private void drawSparkleOverlay(GuiGraphicsExtractor context, int x, int y) {
        long currentTicks = DetailArmorBar.getTicks();
        double fastAnimationSpeed = ArmorEffectUtils.getAnimationSpeed() / 2.5; // 2.5x faster than normal effects
        
        // Star 1: Top-left area, slower animation
        int star1Cycle = (int) ((currentTicks / fastAnimationSpeed) % 12);
        if (star1Cycle < 6) {
            drawStar(context, x + 1, y + 1, star1Cycle % 3);
        }
        
        // Star 2: Center-right area, medium speed (offset by 4 ticks)
        int star2Cycle = (int) (((currentTicks + 4) / (fastAnimationSpeed * 0.8)) % 12);
        if (star2Cycle < 6) {
            drawStar(context, x + 6, y + 3, star2Cycle % 3);
        }
        
        // Star 3: Bottom-left area, faster animation (offset by 8 ticks)
        int star3Cycle = (int) (((currentTicks + 8) / (fastAnimationSpeed * 0.6)) % 12);
        if (star3Cycle < 6) {
            drawStar(context, x + 2, y + 6, star3Cycle % 3);
        }
    }
    
    private void drawStar(GuiGraphicsExtractor context, int x, int y, int frame) {
        int alpha = 255;
        if (frame == 0) alpha = 100;
        else if (frame == 1) alpha = 200;
        else if (frame == 2) alpha = 255;
        
        int color = (alpha << 24) | 0xFFFFFF; // White with varying alpha
        
        // Draw a 5-pointed star pattern
        // Center pixel
        context.fill(x + 1, y + 1, x + 2, y + 2, color);
        
        // Cross pattern
        context.fill(x + 1, y, x + 2, y + 1, color);     // Top
        context.fill(x + 1, y + 2, x + 2, y + 3, color); // Bottom
        context.fill(x, y + 1, x + 1, y + 2, color);     // Left
        context.fill(x + 2, y + 1, x + 3, y + 2, color); // Right
    }
    
    /**
     * A description for my or anyone else's future reference as I tend to forget details over time(sooner rather than later).
     * Draws the armor trim overlay on an armor bar icon.
     * The overlay texture (armor_trim.png) is 18x18 with 4 parts:
     * - (0,0): Full armor overlay (9x9)
     * - (9,0): Half armor overlay (9x9)
     * - (0,9): Elytra/special overlay (9x9)
     * - (9,9): Reserved/unused (9x9)
     *
     * @param context The draw context
     * @param x X position
     * @param y Y position
     * @param material The trim material (used to get colored texture)
     * @param isHalf Whether to draw half overlay
     * @param isMirror Whether to mirror the overlay (for right half)
     */
    private void drawTrimOverlay(GuiGraphicsExtractor context, int x, int y, ArmorTrimHandler.TrimMaterial material, boolean isHalf, boolean isMirror) {
        int u = isHalf ? 9 : 0;
        int v = 0;
        Identifier textureId = ArmorTrimHandler.getColoredTexture(material);
        InGameDrawer.drawTexture(textureId, context, x, y, u, v, 18, 18, Color.WHITE, isMirror);
    }
}
