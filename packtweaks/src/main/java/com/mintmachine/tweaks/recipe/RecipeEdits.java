package com.mintmachine.tweaks.recipe;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Recipe edit files: {@code data/<namespace>/mintmachine_tweaks/recipe_edits/<name>.json} in any datapack (a mod's
 * jar, kubejs/data, a world's datapacks). Each file can hold:
 * <pre>
 * {
 *   "required_mods": ["create"],                       // skip the file unless all are loaded
 *   "remove": [ {"id": "a:b"}, {"output": "a:c"}, {"type": "a:d"} ],
 *   "replace_input":  [ {"filter": {...}, "from": "a:x" | "#c:t", "to": "#c:tag" | "a:y" | ["a:y", "#c:z"]} ],
 *   "replace_output": [ {"filter": {...}, "from": "a:x", "to": "a:y"} ],
 *   "replace_fluid":  [ {"filter": {...}, "from": "a:x", "to": "a:y"} ],    // fluid ids, not items
 *   "patch": [ {"filter": {...}, "set": {"heat_requirement": "superheated"}} ],  // top-level keys set on each match
 *   "swap":  [ {"old": "a:b", "id": "c:d", "recipe": {...}} ]   // only if a:b is there: a:b goes, c:d comes in,
 * }                    // with a:b's own neoforge:conditions; "recipes": {"c:d": {...}, "c:e": {...}} brings in several
 * </pre>
 * Filters are written like KubeJS's (see {@link RecipeFilter}). The edits run on the recipes' JSON before the game
 * reads them, so a removed recipe is never read at all. Recipes that a mod adds in code (not from JSON, such as
 * Mystical Agriculture's seed recipes) are checked against the removals again after reading. Plain Java (Gson only),
 * so it can be tested without the game.
 */
public final class RecipeEdits {
    public static final String FOLDER = "mintmachine_tweaks/recipe_edits";

    public record Replace(RecipeFilter filter, String from, JsonElement to) {}

    public record Patch(RecipeFilter filter, JsonObject set) {}

    public record Swap(String old, Map<String, JsonObject> recipes) {}

    public record EditFile(String name, List<String> requiredMods, RecipeFilter remove, List<Replace> replaceInput,
                           List<Replace> replaceOutput, List<Replace> replaceFluid, List<Patch> patch, List<Swap> swap) {}

    /** What the JSON pass did, and what it leaves for the pass after the recipes are read. */
    public static final class Result {
        public final Map<String, Integer> removedByFile = new LinkedHashMap<>();
        public final Map<String, Integer> changedByFile = new LinkedHashMap<>();
        final List<RecipeFilter> removals = new ArrayList<>();
        final Set<String> seen = new HashSet<>();
        final Set<String> unknownOutputs = new HashSet<>();
        /** Swapped-in recipes: id to JSON, for the caller to add (keys are its own type). */
        public final Map<String, JsonObject> pendingAdds = new LinkedHashMap<>();
        public final List<String> swapsSkipped = new ArrayList<>();
        boolean removalsUseOutputs;

        /**
         * After reading: whether a recipe should go too. Only recipes the JSON pass never saw (added in code) are
         * checked, and recipes whose results it couldn't read when a removal looks at results.
         */
        public boolean removeAfterReading(String id, String type, Supplier<Set<String>> inputs, Supplier<Set<String>> outputs) {
            if (removals.isEmpty()) return false;
            boolean unseen = !seen.contains(id);
            if (!unseen && !(removalsUseOutputs && unknownOutputs.contains(id))) return false;
            RecipeFilter.Recipe r = RecipeFilter.of(id, type, inputs, outputs);
            for (RecipeFilter f : removals) if (f.test(r)) return true;
            return false;
        }

        public boolean hasRemovals() {
            return !removals.isEmpty();
        }
    }

    public static EditFile parse(String name, JsonObject o) {
        List<String> mods = new ArrayList<>();
        if (o.has("required_mods")) for (JsonElement m : o.getAsJsonArray("required_mods")) mods.add(m.getAsString());
        RecipeFilter remove = null;
        if (o.has("remove")) {
            JsonElement r = o.get("remove");
            remove = RecipeFilter.parse(r.isJsonArray() ? r : wrap(r));
        }
        List<Patch> patches = new ArrayList<>();
        if (o.has("patch")) for (JsonElement x : o.getAsJsonArray("patch")) {
            JsonObject p = x.getAsJsonObject();
            patches.add(new Patch(RecipeFilter.parse(p.get("filter")), p.getAsJsonObject("set")));
        }
        List<Swap> swaps = new ArrayList<>();
        if (o.has("swap")) for (JsonElement x : o.getAsJsonArray("swap")) {
            JsonObject w = x.getAsJsonObject();
            Map<String, JsonObject> in = new LinkedHashMap<>();
            if (w.has("recipes")) for (Map.Entry<String, JsonElement> r : w.getAsJsonObject("recipes").entrySet()) in.put(r.getKey(), r.getValue().getAsJsonObject());
            if (w.has("id")) in.put(w.get("id").getAsString(), w.getAsJsonObject("recipe"));
            swaps.add(new Swap(w.get("old").getAsString(), in));
        }
        return new EditFile(name, mods, remove, replaces(o.get("replace_input")), replaces(o.get("replace_output")),
                replaces(o.get("replace_fluid")), patches, swaps);
    }

    private static JsonArray wrap(JsonElement e) {
        JsonArray a = new JsonArray();
        a.add(e);
        return a;
    }

    private static List<Replace> replaces(JsonElement e) {
        List<Replace> out = new ArrayList<>();
        if (e == null) return out;
        for (JsonElement x : e.getAsJsonArray()) {
            JsonObject o = x.getAsJsonObject();
            RecipeFilter f = o.has("filter") ? RecipeFilter.parse(o.get("filter")) : null;
            String from = o.get("from").getAsString();
            out.add(new Replace(f, from, o.get("to")));
        }
        return out;
    }

    /**
     * Runs the edit files over the recipes' JSON, in file-name order. {@code idOf} gives each key's recipe id;
     * entries that aren't JSON objects are left alone.
     */
    public static <K> Result apply(Map<K, JsonElement> recipes, Function<K, String> idOf, List<EditFile> files,
                                   Predicate<String> modLoaded) {
        Result result = new Result();
        List<EditFile> active = new ArrayList<>();
        for (EditFile f : files) {
            if (f.requiredMods().stream().allMatch(modLoaded)) active.add(f);
        }
        for (EditFile f : active) if (f.remove() != null) result.removals.add(f.remove());
        result.removalsUseOutputs = result.removals.stream().anyMatch(RecipeFilter::usesOutputs);

        for (EditFile f : active) {
            if (f.swap().isEmpty()) continue;
            Map<String, K> keys = new java.util.HashMap<>();
            for (K k : recipes.keySet()) keys.put(idOf.apply(k), k);
            for (Swap w : f.swap()) {
                K oldKey = keys.get(w.old());
                JsonElement old = oldKey == null ? null : recipes.get(oldKey);
                if (old == null || !old.isJsonObject()) {
                    result.swapsSkipped.add(w.old());
                    continue;
                }
                JsonElement conds = old.getAsJsonObject().get(Conditions.KEY);
                for (Map.Entry<String, JsonObject> in : w.recipes().entrySet()) {
                    JsonObject fresh = in.getValue().deepCopy();
                    if (conds != null && conds.isJsonArray()) {
                        com.google.gson.JsonArray all = conds.getAsJsonArray().deepCopy();
                        JsonElement own = fresh.remove(Conditions.KEY);
                        if (own != null && own.isJsonArray()) all.addAll(own.getAsJsonArray());
                        JsonObject ordered = new JsonObject();
                        ordered.add(Conditions.KEY, all);
                        for (Map.Entry<String, JsonElement> e : fresh.entrySet()) ordered.add(e.getKey(), e.getValue());
                        fresh = ordered;
                    }
                    result.pendingAdds.put(in.getKey(), fresh);
                }
                recipes.remove(oldKey);
                result.changedByFile.merge(f.name(), 1, Integer::sum);
            }
        }

        for (Iterator<Map.Entry<K, JsonElement>> it = recipes.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<K, JsonElement> e = it.next();
            String id = idOf.apply(e.getKey());
            result.seen.add(id);
            if (!e.getValue().isJsonObject()) continue;
            JsonObject json = e.getValue().getAsJsonObject();
            RecipeFilter.Recipe r = RecipeFilter.of(id, json);
            String removedBy = null;
            for (EditFile f : active) {
                if (f.remove() != null && f.remove().test(r)) {
                    removedBy = f.name();
                    break;
                }
            }
            if (removedBy != null) {
                it.remove();
                result.removedByFile.merge(removedBy, 1, Integer::sum);
                continue;
            }
            if (result.removalsUseOutputs && r.outputs().isEmpty()) result.unknownOutputs.add(id);
            for (EditFile f : active) {
                int changed = 0;
                for (Replace rep : f.replaceInput()) {
                    if (r.inputs().contains(rep.from()) && (rep.filter() == null || rep.filter().test(r))) {
                        changed += RecipeJson.replaceInput(json, rep.from(), rep.to());
                    }
                }
                for (Replace rep : f.replaceFluid()) {
                    if (rep.filter() == null || rep.filter().test(r)) {
                        changed += RecipeJson.replaceFluid(json, rep.from(), rep.to().getAsString());
                    }
                }
                for (Patch p : f.patch()) {
                    if (p.filter().test(r)) {
                        for (Map.Entry<String, JsonElement> e2 : p.set().entrySet()) json.add(e2.getKey(), e2.getValue().deepCopy());
                        changed++;
                    }
                }
                for (Replace rep : f.replaceOutput()) {
                    if (rep.from().startsWith("#")) continue;
                    if (r.outputs().contains(rep.from()) && (rep.filter() == null || rep.filter().test(r))) {
                        changed += RecipeJson.replaceOutput(json, rep.from(), rep.to().getAsString());
                    }
                }
                if (changed > 0) result.changedByFile.merge(f.name(), 1, Integer::sum);
            }
        }
        return result;
    }
}
