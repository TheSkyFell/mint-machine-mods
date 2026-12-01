package com.mintmachine.tweaks.tags;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Tag edit files: data/&lt;namespace&gt;/mintmachine_tweaks/tag_edits/*.json, from any datapack. Each adds entries to tags
 * of one registry while the tags load, before anything reads them (Almost Unified, recipes, JEI). Plain Java (Gson
 * only), so it can be tested without the game.
 * <pre>
 * {
 *   "registry": "minecraft:item",                 // which registry's tags (default minecraft:item)
 *   "requires_mods": ["almostunified"],           // skip the file unless these are loaded (optional)
 *   "min_members": 2,                             // leave out a tag with fewer existing entries (default 1)
 *   "add": {"unify:blueberry": ["fruitsdelight:blueberry", "@chipped"]},   // ids; "@mod" = every entry of that mod
 *   "add_by_name": {                              // entries of these mods whose path is one of the names
 *     "namespaces": ["farmersdelight", "vinery"],
 *     "tags": {"unify:tomato": ["tomato", "tomatoes"]}
 *   }
 * }
 * </pre>
 * Only ids that exist in the registry are added. Was food_unify.js and jei_hidden_tabs.js.
 */
public final class TagEdits {
    private TagEdits() {}

    public static final String FOLDER = "mintmachine_tweaks/tag_edits";

    /** One edit file, read. */
    public record EditFile(String name, String registry, List<String> requiresMods, int minMembers,
                           Map<String, List<String>> add, List<String> nameNamespaces, Map<String, List<String>> byName) {}

    public static EditFile parse(String name, JsonObject o) {
        String registry = o.has("registry") ? o.get("registry").getAsString() : "minecraft:item";
        if (registry.indexOf(':') < 0) registry = "minecraft:" + registry;
        List<String> requires = strings(o.get("requires_mods"));
        int min = o.has("min_members") ? o.get("min_members").getAsInt() : 1;
        Map<String, List<String>> add = new LinkedHashMap<>();
        if (o.has("add")) for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("add").entrySet()) {
            if (!e.getKey().startsWith("_")) add.put(e.getKey(), strings(e.getValue()));
        }
        List<String> namespaces = List.of();
        Map<String, List<String>> byName = new LinkedHashMap<>();
        if (o.has("add_by_name")) {
            JsonObject b = o.getAsJsonObject("add_by_name");
            namespaces = strings(b.get("namespaces"));
            if (b.has("tags")) for (Map.Entry<String, JsonElement> e : b.getAsJsonObject("tags").entrySet()) {
                if (!e.getKey().startsWith("_")) byName.put(e.getKey(), strings(e.getValue()));
            }
        }
        return new EditFile(name, registry, requires, Math.max(1, min), add, namespaces, byName);
    }

    /**
     * The entries each tag gets from one file, in order: listed ids first (an "@mod" entry expands to every id of that
     * mod, sorted), then name matches (sorted). Ids that don't exist are dropped; tags with fewer than min_members
     * entries left are dropped. entries: every id in the registry.
     */
    public static Map<String, List<String>> resolve(EditFile f, Collection<String> entries, Predicate<String> modLoaded) {
        Map<String, List<String>> out = new LinkedHashMap<>();
        for (String mod : f.requiresMods()) if (!modLoaded.test(mod)) return out;
        Set<String> exists = entries instanceof Set<String> set ? set : new java.util.HashSet<>(entries);
        Map<String, List<String>> byPath = new LinkedHashMap<>();
        Map<String, List<String>> byNamespace = new LinkedHashMap<>();
        for (String id : new TreeSet<>(entries)) {
            int i = id.indexOf(':');
            String ns = id.substring(0, i), path = id.substring(i + 1);
            byNamespace.computeIfAbsent(ns, k -> new ArrayList<>()).add(id);
            if (f.nameNamespaces().contains(ns)) byPath.computeIfAbsent(path, k -> new ArrayList<>()).add(id);
        }
        Set<String> tags = new LinkedHashSet<>(f.add().keySet());
        tags.addAll(f.byName().keySet());
        for (String tag : tags) {
            LinkedHashSet<String> ids = new LinkedHashSet<>();
            for (String id : f.add().getOrDefault(tag, List.of())) {
                if (id.startsWith("@")) ids.addAll(byNamespace.getOrDefault(id.substring(1), List.of()));
                else if (exists.contains(id)) ids.add(id);
            }
            for (String path : f.byName().getOrDefault(tag, List.of())) ids.addAll(byPath.getOrDefault(path, List.of()));
            if (ids.size() >= f.minMembers()) out.put(tag, new ArrayList<>(ids));
        }
        return out;
    }

    public static List<String> strings(JsonElement e) {
        List<String> out = new ArrayList<>();
        if (e == null || e.isJsonNull()) return out;
        if (e.isJsonPrimitive()) {
            out.add(e.getAsString());
            return out;
        }
        for (JsonElement x : e.getAsJsonArray()) out.add(x.getAsString());
        return out;
    }
}
