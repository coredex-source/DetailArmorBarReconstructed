package com.redlimerl.detailab.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.redlimerl.detailab.DetailArmorBar;
import dev.eclipseui.api.hud.HudAnchor;
import dev.eclipseui.api.hud.HudPlacement;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.awt.Color;

import static com.redlimerl.detailab.config.ConfigEnumType.*;
import com.redlimerl.detailab.config.ConfigEnumType.HudPosition;

public class DetailArmorBarConfig {

    private final File file;
    private Options options = null;
    private static final Gson GSON = new GsonBuilder()
                .setPrettyPrinting()
                .create();

    public DetailArmorBarConfig(File file) {
        this.file = file;
    }

    public Options getOptions() {
        return options;
    }

    public void load() {
        if (file.exists()) {
            try {
                options = GSON.fromJson(Files.readString(file.toPath(), StandardCharsets.UTF_8), Options.class);
            } catch (IOException e) {
                DetailArmorBar.LOGGER.error("Error loading config", e);
            }

            if (options != null && options.replaceInvalidOptions()) {
                save();
            }
        }
        if (options == null) {
            options = new Options();
            save();
        }
    }

    public void save() {
        try {
            Files.writeString(file.toPath(), GSON.toJson(options), StandardCharsets.UTF_8);
        } catch (IOException e) {
            DetailArmorBar.LOGGER.error("Error saving config", e);
        }
    }

    public static class Options {
        public static final Options DEFAULT = new Options();
        public ProtectionEffect effectType = ProtectionEffect.AURA;
        public EffectSpeed effectSpeed = EffectSpeed.NORMAL;
        public Animation effectThorn = Animation.ANIMATION;

        public boolean toggleEnchants = true;
        public boolean toggleArmorTypes = true;
        public boolean toggleThorns = true;
        public boolean toggleMending = true;
        public boolean toggleEmptyBar = true;
        public boolean toggleItemBar = true;
        public boolean toggleHideBarWithoutArmor = true;
        public boolean toggleVanillaTexture = true;
        public boolean toggleCompatibleHeartMod = false;
        public boolean toggleInverseSlot = false;
        public boolean toggleInverseOverflowIcon = false;
        public boolean toggleArmorOverflow = true;
        public boolean toggleStackArmorBars = false;
        public boolean toggleStackUpward = false;
        public boolean toggleSortSpecialItem = true;
        public boolean toggleAlignEnchantments = true;
        public boolean toggleUniformColor = false;
        public Integer uniformColorArgb = 0x5099FFFF;
        public Integer protectionColorGenericArgb = 0x5099FFFF;
        public Integer protectionColorProjectileArgb = 0x507033AD;
        public Integer protectionColorBlastArgb = 0x50FFFF00;
        public Integer protectionColorFireArgb = 0x50D23800;
        @Deprecated
        public UniformColor uniformColorType = UniformColor.AQUA;
        public HudPlacement armorBarPlacement = HudPlacement.auto();
        public boolean toggleArmorTrims = true;
        public boolean toggleDurabilityOverlay = false;
        public boolean toggleDurabilityHudHeldItems = false;
        public DurabilityDisplay durabilityHudDisplay = DurabilityDisplay.PERCENTAGE;
        public HudPlacement durabilityHudPlacement = HudPlacement.of(HudAnchor.BOTTOM_LEFT, 5, -9);
        public boolean toggleDurabilityNotifications = true;
        public boolean toggleRepeatedDurabilityNotifications = false;
        public boolean toggleDurabilitySoundNotification = true;
        public boolean toggleDurabilityToastNotification = true;
        public boolean toggleDurabilityVisualEffect = true;
        public boolean toggleThreshold50 = false;
        public boolean toggleThreshold25 = true;
        public boolean toggleThreshold10 = true;
        public boolean toggleThreshold5 = true;
        public boolean toggleInventoryOverlay = false;

        private Integer armorBarOffsetX;
        private Integer armorBarOffsetY;
        private HudPosition durabilityHudPosition;
        private Integer durabilityHudOffsetX;
        private Integer durabilityHudOffsetY;
        private Float durabilityHudScale;

        public int getUniformColorArgb() {
            if (uniformColorArgb == null) {
                return DEFAULT.uniformColorArgb;
            }
            return uniformColorArgb;
        }

        public void setUniformColorArgb(int uniformColorArgb) {
            this.uniformColorArgb = uniformColorArgb;
        }

        public Color getUniformColor() {
            return new Color(getUniformColorArgb(), true);
        }

        public int getProtectionColorGenericArgb() {
            if (protectionColorGenericArgb == null) {
                return DEFAULT.protectionColorGenericArgb;
            }
            return protectionColorGenericArgb;
        }

        public void setProtectionColorGenericArgb(int protectionColorGenericArgb) {
            this.protectionColorGenericArgb = protectionColorGenericArgb;
        }

        public Color getProtectionColorGeneric() {
            return new Color(getProtectionColorGenericArgb(), true);
        }

        public int getProtectionColorProjectileArgb() {
            if (protectionColorProjectileArgb == null) {
                return DEFAULT.protectionColorProjectileArgb;
            }
            return protectionColorProjectileArgb;
        }

        public void setProtectionColorProjectileArgb(int protectionColorProjectileArgb) {
            this.protectionColorProjectileArgb = protectionColorProjectileArgb;
        }

        public Color getProtectionColorProjectile() {
            return new Color(getProtectionColorProjectileArgb(), true);
        }

        public int getProtectionColorBlastArgb() {
            if (protectionColorBlastArgb == null) {
                return DEFAULT.protectionColorBlastArgb;
            }
            return protectionColorBlastArgb;
        }

        public void setProtectionColorBlastArgb(int protectionColorBlastArgb) {
            this.protectionColorBlastArgb = protectionColorBlastArgb;
        }

        public Color getProtectionColorBlast() {
            return new Color(getProtectionColorBlastArgb(), true);
        }

        public int getProtectionColorFireArgb() {
            if (protectionColorFireArgb == null) {
                return DEFAULT.protectionColorFireArgb;
            }
            return protectionColorFireArgb;
        }

        public void setProtectionColorFireArgb(int protectionColorFireArgb) {
            this.protectionColorFireArgb = protectionColorFireArgb;
        }

        public Color getProtectionColorFire() {
            return new Color(getProtectionColorFireArgb(), true);
        }

        private boolean migratePositions() {
            var migrated = false;
            if (armorBarOffsetX != null || armorBarOffsetY != null) {
                armorBarPlacement = HudPlacement.auto().withOffset(orZero(armorBarOffsetX), orZero(armorBarOffsetY));
                armorBarOffsetX = armorBarOffsetY = null;
                migrated = true;
            }
            if (durabilityHudPosition != null || durabilityHudOffsetX != null || durabilityHudOffsetY != null || durabilityHudScale != null) {
                var position = durabilityHudPosition != null ? durabilityHudPosition : HudPosition.BOTTOM_LEFT;
                var scale = durabilityHudScale != null ? durabilityHudScale : 1.0f;
                var right = position == HudPosition.TOP_RIGHT || position == HudPosition.BOTTOM_RIGHT;
                var bottom = position == HudPosition.BOTTOM_LEFT || position == HudPosition.BOTTOM_RIGHT;
                var x = right ? Math.round(44 * scale) - (int) (50 * scale) - 5 : 5;
                var y = bottom ? -5 - (int) (4 * scale) : 5;
                durabilityHudPlacement = new HudPlacement(
                    HudAnchor.valueOf(position.name()), x + orZero(durabilityHudOffsetX), y + orZero(durabilityHudOffsetY), scale);
                durabilityHudPosition = null;
                durabilityHudOffsetX = durabilityHudOffsetY = null;
                durabilityHudScale = null;
                migrated = true;
            }
            return migrated;
        }

        private static int orZero(Integer value) {
            return value != null ? value : 0;
        }

        boolean replaceInvalidOptions() {
            var invalid = migratePositions();
            if (armorBarPlacement == null) {
                armorBarPlacement = Options.DEFAULT.armorBarPlacement;
                invalid = true;
            }
            if (durabilityHudPlacement == null) {
                durabilityHudPlacement = Options.DEFAULT.durabilityHudPlacement;
                invalid = true;
            }
            if (durabilityHudDisplay == null) {
                durabilityHudDisplay = Options.DEFAULT.durabilityHudDisplay;
                invalid = true;
            }
            if (effectType == null) {
                effectType = Options.DEFAULT.effectType;
                invalid = true;
            }
            if (effectSpeed == null) {
                effectSpeed = Options.DEFAULT.effectSpeed;
                invalid = true;
            }
            if (effectThorn == null) {
                effectThorn = Options.DEFAULT.effectThorn;
                invalid = true;
            }
            if (uniformColorArgb == null) {
                if (uniformColorType != null) {
                    uniformColorArgb = uniformColorType.getColor().getRGB();
                } else {
                    uniformColorArgb = Options.DEFAULT.uniformColorArgb;
                }
                invalid = true;
            }
            if (protectionColorGenericArgb == null) {
                protectionColorGenericArgb = Options.DEFAULT.protectionColorGenericArgb;
                invalid = true;
            }
            if (protectionColorProjectileArgb == null) {
                protectionColorProjectileArgb = Options.DEFAULT.protectionColorProjectileArgb;
                invalid = true;
            }
            if (protectionColorBlastArgb == null) {
                protectionColorBlastArgb = Options.DEFAULT.protectionColorBlastArgb;
                invalid = true;
            }
            if (protectionColorFireArgb == null) {
                protectionColorFireArgb = Options.DEFAULT.protectionColorFireArgb;
                invalid = true;
            }
            return invalid;
        }
    }
}
