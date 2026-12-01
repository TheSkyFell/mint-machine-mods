package com.mintmachine.tweaks.recipe;

import java.io.Reader;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Item tags read straight from the datapacks' tag files, for the recipe pass (the game loads tags alongside recipes,
 * so they aren't ready yet). Follows {@code replace}, nested {@code #tags} and NeoForge's {@code remove} lists; entries
 * may be strings or {@code {"id": ..., "required": false}}.
 */
final class TagFiles {
    private final ResourceManager resources;
    private final Map<String, Set<String>> cache = new HashMap<>();

    TagFiles(ResourceManager resources) {
        this.resources = resources;
    }

    Set<String> items(String tag) {
        Set<String> cached = cache.get(tag);
        if (cached != null) return cached;
        cache.put(tag, Set.of()); // guards against a tag that includes itself
        Set<String> out = new LinkedHashSet<>();
        Set<String> removed = new LinkedHashSet<>();
        ResourceLocation id = ResourceLocation.tryParse(tag);
        if (id != null) {
            ResourceLocation file = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "tags/item/" + id.getPath() + ".json");
            for (Resource r : resources.getResourceStack(file)) {
                try (Reader reader = r.openAsReader()) {
                    JsonObject o = JsonParser.parseReader(reader).getAsJsonObject();
                    if (o.has("replace") && o.get("replace").getAsBoolean()) out.clear();
                    if (o.has("values")) for (JsonElement e : o.getAsJsonArray("values")) add(e, out);
                    if (o.has("remove")) for (JsonElement e : o.getAsJsonArray("remove")) add(e, removed);
                } catch (Exception e) {
                    PackTweaks.LOG.warn("[Pack Tweaks] tag file {} skipped: {}", file, e.toString());
                }
            }
        }
        out.removeAll(removed);
        Set<String> result = Set.copyOf(out);
        cache.put(tag, result);
        return result;
    }

    private void add(JsonElement e, Set<String> into) {
        String v = e.isJsonObject() ? e.getAsJsonObject().get("id").getAsString() : e.getAsString();
        if (v.startsWith("#")) into.addAll(items(v.substring(1)));
        else into.add(v);
    }
}
