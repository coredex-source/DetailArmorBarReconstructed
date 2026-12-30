package com.redlimerl.detailab.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.*;
import com.redlimerl.detailab.DetailArmorBar;
import com.redlimerl.detailab.api.render.ArmorBarRenderManager;
import com.redlimerl.detailab.api.render.BarRenderManager;
import com.redlimerl.detailab.render.ArmorTrimHandler;
import com.redlimerl.detailab.api.render.CustomArmorBar;
import com.redlimerl.detailab.api.render.ItemBarRenderManager;
//? if fabric {
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.resources.Identifier;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@SuppressWarnings("removal")
public class ArmorBarLoader extends SimpleJsonResourceReloadListener<JsonElement>
        //? if fabric
        implements IdentifiableResourceReloadListener
{

    private static final Codec<JsonElement> JSON_CODEC = Codec.PASSTHROUGH.xmap(
            dynamic -> dynamic.convert(JsonOps.INSTANCE).getValue(),
            json -> new Dynamic<>(JsonOps.INSTANCE, json)
    );

    private Map<Item, CustomArmorBar> armorDefinitions = Map.of();
    private Map<Item, CustomArmorBar> itemDefinitions = Map.of();
    private boolean loaded = false;

    public ArmorBarLoader() {
        super(JSON_CODEC, FileToIdConverter.json("armor_bar"));
    }

    Map<Item, CustomArmorBar> getArmorDefinitions() {
        return armorDefinitions;
    }

    Map<Item, CustomArmorBar> getItemDefinitions() {
        return itemDefinitions;
    }

    public Map<Item, CustomArmorBar> getArmorList() {
        return merge(ArmorBarRegistry.getStaticArmorBars(), armorDefinitions);
    }

    public Map<Item, CustomArmorBar> getItemList() {
        return merge(ArmorBarRegistry.getStaticItemBars(), itemDefinitions);
    }

    private static Map<Item, CustomArmorBar> merge(Map<Item, CustomArmorBar> registered, Map<Item, CustomArmorBar> definitions) {
        Map<Item, CustomArmorBar> merged = new HashMap<>(registered);
        merged.putAll(definitions);
        return Collections.unmodifiableMap(merged);
    }

    public boolean isLoaded() {
        return loaded;
    }

    //? if fabric {
    @Override
    public Identifier getFabricId() {
        return Identifier.fromNamespaceAndPath(DetailArmorBar.MOD_ID, "armor");
    }
    //?}

    @Override
    protected void apply(Map<Identifier, JsonElement> prepared, ResourceManager manager, ProfilerFiller profiler) {
        Map<Item, CustomArmorBar> armorDefinitions = new HashMap<>();
        Map<Item, CustomArmorBar> itemDefinitions = new HashMap<>();

        prepared.forEach((id, json) -> {
            try {
                JsonObject root = GsonHelper.convertToJsonObject(json, "definition");
                String type = GsonHelper.getAsString(root, "type");
                List<Item> items = readItems(id, GsonHelper.getAsJsonArray(root, "items"));
                JsonObject render = GsonHelper.getAsJsonObject(root, "render");

                switch (type) {
                    case "armor" -> addDefinition(id, armorDefinitions, items, ArmorBarRenderManager.CODEC, render);
                    case "item" -> addDefinition(id, itemDefinitions, items, ItemBarRenderManager.CODEC, render);
                    default -> throw new JsonParseException("Unknown type '" + type + "', expected 'armor' or 'item'");
                }
            } catch (Exception ex) {
                DetailArmorBar.LOGGER.error("Failed to load armor bar definition {}: {}", id, ex.getMessage());
            }
        });

        this.armorDefinitions = armorDefinitions;
        this.itemDefinitions = itemDefinitions;
        loaded = true;

        ArmorTrimHandler.clearCache();
        DetailArmorBar.LOGGER.info("Resource pack reloaded - cleared armor trim texture cache");
    }

    private static List<Item> readItems(Identifier id, JsonArray json) {
        List<Item> items = new ArrayList<>();
        List<String> unknown = new ArrayList<>();
        for (JsonElement element : json) {
            String name = GsonHelper.convertToString(element, "item");
            Identifier itemId = Identifier.tryParse(name);
            Optional<Item> item = itemId == null ? Optional.empty() : BuiltInRegistries.ITEM.getOptional(itemId);
            item.ifPresentOrElse(items::add, () -> unknown.add(name));
        }
        if (!unknown.isEmpty()) {
            DetailArmorBar.LOGGER.warn("Skipped unknown items in armor bar definition {}: {}", id, String.join(", ", unknown));
        }
        return items;
    }

    private static <T extends BarRenderManager> void addDefinition(Identifier id, Map<Item, CustomArmorBar> definitions, List<Item> items,
                                                                   Codec<T> codec, JsonObject json) {
        codec.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> DetailArmorBar.LOGGER.error("Invalid render options in armor bar definition {}: {}", id, error))
                .ifPresent(render -> {
                    CustomArmorBar bar = new CustomArmorBar(stack -> render);
                    items.forEach(item -> definitions.put(item, bar));
                });
    }
}
