package com.redlimerl.detailab.loaders;

import com.redlimerl.detailab.DetailArmorBar;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public final class Platform {

    private static final List<Consumer<Minecraft>> CLIENT_TICK_HANDLERS = new ArrayList<>();
    private static final List<KeyMapping> KEY_MAPPINGS = new ArrayList<>();
    private static final List<PreparableReloadListener> RELOAD_LISTENERS = new ArrayList<>();
    private static final Map<Identifier, Consumer<GuiGraphicsExtractor>> HUD_ELEMENTS = new LinkedHashMap<>();

    private Platform() {
    }

    public static Path getConfigDir() {
        //? if fabric {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir();
        //?} else if neoforge {
        /*return net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
        *///?}
    }

    public static boolean isModLoaded(String modId) {
        //? if fabric {
        return net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(modId);
        //?} else if neoforge {
        /*var modList = net.neoforged.fml.ModList.get();
        if (modList != null) {
            return modList.isLoaded(modId);
        }

        var fmlLoader = net.neoforged.fml.loading.FMLLoader.getCurrentOrNull();
        var loadingModList = fmlLoader != null ? fmlLoader.getLoadingModList() : null;
        return loadingModList != null && loadingModList.getModFileById(modId) != null;
        *///?}
    }

    public static Optional<String> getModOf(Class<?> type) {
        String path = type.getName().replace('.', '/') + ".class";
        //? if fabric {
        for (var mod : net.fabricmc.loader.api.FabricLoader.getInstance().getAllMods()) {
            if (mod.findPath(path).isPresent()) {
                var metadata = mod.getMetadata();
                return Optional.of(metadata.getName() + " (" + metadata.getId() + " " + metadata.getVersion().getFriendlyString() + ")");
            }
        }
        //?} else if neoforge {
        /*var modList = net.neoforged.fml.ModList.get();
        if (modList != null) {
            for (var file : modList.getModFiles()) {
                if (!file.getMods().isEmpty() && file.getFile().getContents().containsFile(path)) {
                    var mod = file.getMods().getFirst();
                    return Optional.of(mod.getDisplayName() + " (" + mod.getModId() + " " + mod.getVersion() + ")");
                }
            }
        }
        *///?}
        return Optional.empty();
    }

    public static void registerResourceReloadListener(PreparableReloadListener listener) {
        RELOAD_LISTENERS.add(listener);
        //? if fabric {
        net.fabricmc.fabric.api.resource.ResourceManagerHelper.get(net.minecraft.server.packs.PackType.CLIENT_RESOURCES)
                .registerReloadListener((net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener) listener);
        //?}
    }

    public static KeyMapping registerKeyMapping(KeyMapping keyMapping) {
        KEY_MAPPINGS.add(keyMapping);
        //? if fabric {
        return net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(keyMapping);
        //?} else if neoforge {
        /*return keyMapping;
        *///?}
    }

    public static void registerHudElement(Identifier id, Consumer<GuiGraphicsExtractor> renderer) {
        HUD_ELEMENTS.put(id, renderer);
        //? if fabric {
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.attachElementBefore(
                net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.MOB_EFFECTS, id,
                //? if >=26.4 {
                /*renderer::accept);
                *///?} else {
                (graphics, deltaTracker) -> renderer.accept(graphics));
                //?}
        //?}
    }

    public static void registerClientTick(Consumer<Minecraft> handler) {
        CLIENT_TICK_HANDLERS.add(handler);
        //? if fabric {
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(handler::accept);
        //?}
    }

    public static void runClientTick(Minecraft client) {
        for (Consumer<Minecraft> handler : CLIENT_TICK_HANDLERS) {
            handler.accept(client);
        }
    }

    //? if neoforge {
    /*public static void registerNeoForgeEvents(net.neoforged.bus.api.IEventBus modEventBus) {
        modEventBus.addListener(Platform::registerNeoForgeReloadListeners);
        modEventBus.addListener(Platform::registerNeoForgeKeyMappings);
        modEventBus.addListener(Platform::registerNeoForgeHudElements);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(Platform::onNeoForgeClientTick);
    }

    private static void registerNeoForgeReloadListeners(net.neoforged.neoforge.client.event.AddClientReloadListenersEvent event) {
        for (PreparableReloadListener listener : RELOAD_LISTENERS) {
            event.addListener(net.minecraft.resources.Identifier.fromNamespaceAndPath(DetailArmorBar.MOD_ID, "armor"), listener);
        }
    }

    private static void registerNeoForgeKeyMappings(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        for (KeyMapping keyMapping : KEY_MAPPINGS) {
            event.register(keyMapping);
        }
    }

    //? if >=26.4 {
    /^private static void registerNeoForgeHudElements(net.neoforged.neoforge.client.event.RegisterHudLayersEvent event) {
        HUD_ELEMENTS.forEach((id, renderer) -> event.registerBelow(net.neoforged.neoforge.client.gui.VanillaHudLayers.EFFECTS, id, renderer::accept));
    }
    ^///?} else {
    private static void registerNeoForgeHudElements(net.neoforged.neoforge.client.event.RegisterGuiLayersEvent event) {
        HUD_ELEMENTS.forEach((id, renderer) -> event.registerBelow(net.neoforged.neoforge.client.gui.VanillaGuiLayers.EFFECTS, id, (graphics, deltaTracker) -> renderer.accept(graphics)));
    }
    //?}

    private static void onNeoForgeClientTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        runClientTick(Minecraft.getInstance());
    }
    *///?}
}
