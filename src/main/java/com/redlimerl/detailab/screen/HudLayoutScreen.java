package com.redlimerl.detailab.screen;

import com.redlimerl.detailab.config.DetailArmorBarConfig;
import com.redlimerl.detailab.render.ArmorBarRenderer;
import com.redlimerl.detailab.render.DurabilityHud;
import dev.eclipseui.EclipseUI;
import dev.eclipseui.api.Theme;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static com.redlimerl.detailab.DetailArmorBar.getConfig;

public final class HudLayoutScreen {
    private static final float MIN_SCALE = 0.5f;
    private static final float MAX_SCALE = 3.0f;
    private static final float SCALE_STEP = 0.05f;

    private HudLayoutScreen() {
    }

    public static Screen create(Screen parent) {
        var config = getConfig();
        var options = config.getOptions();
        var defaults = DetailArmorBarConfig.Options.DEFAULT;

        var editor = EclipseUI.hudEditor()
                .title(Component.translatable("option.detailarmorbar.hud_layout"))
                .parent(parent)
                .theme(Theme.MODERN)
                .onSave(config::save)
                .element(e -> e
                        .name(Component.translatable("option.detailarmorbar.hud_layout.armor_bar"))
                        .size(ArmorBarRenderer.WIDTH, ArmorBarRenderer.HEIGHT)
                        .preview(ArmorBarRenderer.INSTANCE::renderPreview)
                        .binding(() -> options.armorBarPlacement, v -> options.armorBarPlacement = v)
                        .autoPosition(ArmorBarRenderer::getVanillaPosition)
                        .defaultValue(defaults.armorBarPlacement)
                        .scaleRange(MIN_SCALE, MAX_SCALE, SCALE_STEP)
                );
        if (options.toggleDurabilityOverlay) {
            editor.element(e -> e
                    .name(Component.translatable("option.detailarmorbar.toggle.durability_overlay"))
                    .size(DurabilityHud::getPreviewWidth, DurabilityHud::getPreviewHeight)
                    .preview(DurabilityHud::renderPreview)
                    .binding(() -> options.durabilityHudPlacement, v -> options.durabilityHudPlacement = v)
                    .defaultValue(defaults.durabilityHudPlacement)
                    .scaleRange(MIN_SCALE, MAX_SCALE, SCALE_STEP)
            );
        }
        return editor.build();
    }
}
