package com.mintmachine.magic;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

/**
 * Gives the items in config/mintmachine_magic/forge_essences.json Forbidden &amp; Arcanus's {@code essence_data}
 * component, so they go straight into the Hephaestus Forge. The value is built with the component's own codec, so
 * Forbidden &amp; Arcanus isn't needed to build this mod; without it nothing happens.
 */
public final class ForgeEssences {
    private ForgeEssences() {}

    static final ResourceLocation COMPONENT = ResourceLocation.fromNamespaceAndPath("forbidden_arcanus", "essence_data");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(MagicBalance.MOD_ID).resolve("forge_essences.json");
    }

    static JsonObject load() {
        Path path = file();
        if (Files.exists(path)) {
            try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(r).getAsJsonObject();
            } catch (Exception e) {
                MagicBalance.LOG.error("[Magic Balance] {} can't be read ({}); using the pack's values", path, e.toString());
                return EssenceTable.defaults();
            }
        }
        JsonObject defaults = EssenceTable.defaults();
        try {
            Files.createDirectories(path.getParent());
            try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(defaults, w);
            }
        } catch (Exception e) {
            MagicBalance.LOG.warn("[Magic Balance] couldn't write {}: {}", path, e.toString());
        }
        return defaults;
    }

    static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        DataComponentType<?> type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(COMPONENT);
        if (type == null || type.codec() == null) {
            MagicBalance.LOG.info("[Magic Balance] Forbidden & Arcanus's essence values not found; forge values not set");
            return;
        }
        StringBuilder problems = new StringBuilder();
        Map<String, EssenceTable.Essence> table = EssenceTable.parse(load(), problems);
        if (!problems.isEmpty()) MagicBalance.LOG.warn("[Magic Balance] forge_essences.json: {}", problems);
        int done = 0;
        for (Map.Entry<String, EssenceTable.Essence> e : table.entrySet()) {
            ResourceLocation id = ResourceLocation.tryParse(e.getKey());
            if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) continue;
            Object value = decode(type.codec(), e.getValue().json(), e.getKey());
            if (value == null) continue;
            event.modify(BuiltInRegistries.ITEM.get(id), builder -> set(builder, type, value));
            done++;
        }
        MagicBalance.LOG.info("[Magic Balance] {} items now feed the Hephaestus Forge", done);
    }

    private static Object decode(Codec<?> codec, JsonObject json, String item) {
        var result = codec.parse(JsonOps.INSTANCE, json);
        if (result.error().isPresent()) {
            MagicBalance.LOG.warn("[Magic Balance] {}: forge value {} not accepted: {}", item, json, result.error().get().message());
            return null;
        }
        return result.result().orElse(null);
    }

    @SuppressWarnings("unchecked")
    private static <T> void set(DataComponentPatch.Builder builder, DataComponentType<T> type, Object value) {
        builder.set(type, (T) value);
    }
}
