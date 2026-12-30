package com.redlimerl.detailab.api.render;

import com.redlimerl.detailab.DetailArmorBar;
import com.redlimerl.detailab.render.InGameDrawer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;

import java.awt.*;
import java.util.function.Function;

/**
 * @deprecated This is part of the v1 API, which will be removed in 6.0.0. Icons can be added with JSON files instead.
 */
@Deprecated(since = "5.5.0", forRemoval = true)
@SuppressWarnings("removal")
public class CustomArmorBar {

    public static CustomArmorBar DEFAULT = new CustomArmorBar(itemStack -> new ArmorBarRenderManager(DetailArmorBar.GUI_ARMOR_BAR, 128, 128,
            new TextureOffset(63, 9 + DetailArmorBar.isVanillaTexture()), new TextureOffset(54, 9 + DetailArmorBar.isVanillaTexture()),
            new TextureOffset(9, 0), new TextureOffset(27, 0)));

    public static CustomArmorBar EMPTY = new CustomArmorBar(itemStack -> {
        if (DetailArmorBar.getConfig().getOptions().toggleEmptyBar) {
            return new ArmorBarRenderManager(DetailArmorBar.GUI_ARMOR_BAR, 128, 128,
                    new TextureOffset(45, 0), new TextureOffset(45, 0), new TextureOffset(9, 0), new TextureOffset(27, 0));
        } else {
            return new ArmorBarRenderManager(DetailArmorBar.GUI_ARMOR_BAR, 128, 128,
                    new TextureOffset(0, 0), new TextureOffset(0, 0), new TextureOffset(0, 0), new TextureOffset(0, 0));
        }
    });

    private final Function<ItemStack, ? extends BarRenderManager> predicate;

    public CustomArmorBar(Function<ItemStack, ? extends BarRenderManager> predicate) {
        this.predicate = predicate;
    }

    @ApiStatus.Internal
    public boolean looksLike(ItemStack itemStack, CustomArmorBar other, ItemStack otherStack) {
        if (this == other && itemStack == otherStack) return true;

        BarRenderManager renderInfo = predicate.apply(itemStack);
        BarRenderManager otherInfo = other.predicate.apply(otherStack);
        return renderInfo.isHidden() == otherInfo.isHidden()
                && renderInfo.getTextureFull().equals(otherInfo.getTextureFull())
                && renderInfo.getTextureHalf().equals(otherInfo.getTextureHalf())
                && renderInfo.getColor().equals(otherInfo.getColor());
    }

    public void draw(ItemStack itemStack, GuiGraphicsExtractor context, int xPos, int yPos, boolean isHalf, boolean isMirror) {
        BarRenderManager renderInfo = predicate.apply(itemStack);
        if (renderInfo.isHidden()) return;

        BarRenderManager.Texture textureInfo = (isHalf) ? renderInfo.getTextureHalf() : renderInfo.getTextureFull();

        if (isHalf) {
            InGameDrawer.drawTexture(textureInfo.location(), context, xPos, yPos, textureInfo.offset().x, textureInfo.offset().y,
                    textureInfo.width(), textureInfo.height(), renderInfo.getColor(), isMirror);
        } else {
            InGameDrawer.drawTexture(textureInfo.location(), context, xPos, yPos, textureInfo.offset().x, textureInfo.offset().y,
                    textureInfo.width(), textureInfo.height(), renderInfo.getColor(), false);
        }
    }

    public void drawOutLine(ItemStack itemStack, GuiGraphicsExtractor context, int xPos, int yPos, boolean isHalf, boolean isMirror, Color color) {
        BarRenderManager renderInfo = predicate.apply(itemStack);
        if (renderInfo.isHidden()) return;

        BarRenderManager.Texture textureInfo = isHalf ? renderInfo.getTextureOutlineHalf() : renderInfo.getTextureOutline();
        TextureOffset offset = textureInfo.offset();

        if (isHalf) {
            if (renderInfo instanceof ItemBarRenderManager) {
                InGameDrawer.drawTexture(textureInfo.location(), context, xPos + 4, yPos, offset.x + 4, offset.y, 5, 9,
                        textureInfo.width(), textureInfo.height(), color, false);
            } else {
                InGameDrawer.drawTexture(textureInfo.location(), context, xPos, yPos, offset.x, offset.y,
                        textureInfo.width(), textureInfo.height(), color, isMirror);
            }
        } else {
            InGameDrawer.drawTexture(textureInfo.location(), context, xPos, yPos, offset.x, offset.y,
                    textureInfo.width(), textureInfo.height(), color, false);
        }
    }
}
