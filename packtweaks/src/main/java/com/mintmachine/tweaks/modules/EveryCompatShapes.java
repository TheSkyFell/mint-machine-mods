package com.mintmachine.tweaks.modules;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mintmachine.tweaks.recipe.RecipeJson;
import com.mintmachine.tweaks.recipe.RecipeModule;
import com.mintmachine.tweaks.recipe.RecipeSet;

/**
 * Every Compat copies Macaw's recipes for every wood in the pack. Two of Macaw's own changed shape for Polymorph-free
 * crafting (polymorph_free.js, now kubejs/data/mintmachine/mintmachine_tweaks/recipe_edits/polymorph_free.json and
 * Macaw's recipe files beside it), so the copies change the same way: plank paths are two slabs side by side for 2x
 * the paths (one above the other for Botania's woods, whose two slabs side by side already turn back into the block),
 * and louvered shutters are slab, stick, slab. The copies are made when the game starts, so they're found here rather
 * than listed. Every Compat builds them from the Macaw recipes it finds in the loaded data, so with the changed
 * Macaw files in kubejs/data they usually arrive in the new shape already; then only Botania's paths need turning
 * upright. Copies still in the old shape (one slab; three stacked slabs) are reshaped. Every Compat's oak copies for
 * woods without their own pieces are removed by polymorph_free.json. Was part of polymorph_free.js.
 */
public final class EveryCompatShapes implements RecipeModule {
    private static final Pattern PATH = Pattern.compile("^everycomp:mcp/.+_planks_path$");
    private static final Pattern PATH_UPRIGHT = Pattern.compile("^everycomp:mcp/botania/");
    private static final Pattern LOUVERED = Pattern.compile("^everycomp:mcw/.+_louvered_shutter$");

    public String name() {
        return "Every Compat shapes";
    }

    public String run(RecipeSet recipes) {
        if (!recipes.modLoaded("everycomp")) return "Every Compat not installed";
        List<Map.Entry<String, JsonObject>> changes = new ArrayList<>();
        int paths = 0, pathsReady = 0, pathsReshaped = 0, pathsUpright = 0;
        int louvered = 0, louveredReady = 0, louveredReshaped = 0;
        List<String> unknown = new ArrayList<>();
        for (Map.Entry<String, JsonObject> e : recipes.all()) {
            String id = e.getKey();
            boolean isPath = PATH.matcher(id).find(), isLouvered = LOUVERED.matcher(id).find();
            if (!isPath && !isLouvered) continue;
            if (isPath) paths++;
            else louvered++;
            JsonObject j = e.getValue();
            if (!RecipeJson.type(j).startsWith("minecraft:crafting_") || !j.has("result") || !j.get("result").isJsonObject()) {
                unknown.add(id);
                continue;
            }
            boolean shaped = j.has("key") && j.get("key").isJsonObject() && j.has("pattern") && j.get("pattern").isJsonArray();
            if (isPath) {
                boolean upright = PATH_UPRIGHT.matcher(id).find();
                if (j.has("ingredients") && j.get("ingredients").isJsonArray() && j.getAsJsonArray("ingredients").size() == 1) {
                    // Macaw's old shape: one slab makes the paths
                    JsonObject made = Json.result(j.get("result"));
                    made.addProperty("count", made.get("count").getAsInt() * 2);
                    changes.add(Map.entry(id, Json.withConditionsOf(j, Json.obj("type", "minecraft:crafting_shaped", "category", "misc",
                            "pattern", twoSlabs("#", upright), "key", Json.obj("#", j.getAsJsonArray("ingredients").get(0)), "result", made))));
                    pathsReshaped++;
                } else if (shaped && j.getAsJsonObject("key").size() == 1) {
                    String k = j.getAsJsonObject("key").keySet().iterator().next();
                    JsonArray p = j.getAsJsonArray("pattern");
                    if (p.equals(twoSlabs(k, upright))) {
                        pathsReady++;
                    } else if (p.equals(twoSlabs(k, !upright))) {
                        // built from Macaw's changed recipe: two slabs, but the wrong way round for this wood
                        JsonObject copy = j.deepCopy();
                        copy.add("pattern", twoSlabs(k, upright));
                        changes.add(Map.entry(id, copy));
                        pathsUpright++;
                    } else {
                        unknown.add(id);
                    }
                } else {
                    unknown.add(id);
                }
            } else if (shaped && j.getAsJsonObject("key").size() > 0) {
                JsonObject key = j.getAsJsonObject("key");
                JsonArray p = j.getAsJsonArray("pattern");
                String k = key.keySet().iterator().next();
                if (key.size() == 1 && p.equals(strings(k, k, k))) {
                    // Macaw's old shape: three stacked slabs (Quark's vertical slab recipe)
                    changes.add(Map.entry(id, Json.withConditionsOf(j, Json.obj("type", "minecraft:crafting_shaped", "category", "misc",
                            "pattern", strings("B", "S", "B"), "key", Json.obj("B", key.get(k), "S", Json.obj("tag", "c:rods/wooden")),
                            "result", Json.result(j.get("result"))))));
                    louveredReshaped++;
                } else if (key.size() == 2 && isSlabStickSlab(key, p)) {
                    louveredReady++;
                } else {
                    unknown.add(id);
                }
            } else {
                unknown.add(id);
            }
        }
        for (Map.Entry<String, JsonObject> c : changes) recipes.add(c.getKey(), c.getValue());
        String line = paths + " plank paths (" + pathsReady + " already two slabs, " + pathsUpright + " turned upright, " +
                pathsReshaped + " reshaped from one slab), " + louvered + " louvered shutters (" + louveredReady +
                " already slab-stick-slab, " + louveredReshaped + " reshaped)";
        if (!unknown.isEmpty()) {
            String first = unknown.get(0);
            String json = String.valueOf(recipes.get(first));
            if (json.length() > 700) json = json.substring(0, 700) + "...";
            line += "; " + unknown.size() + " left alone (shape not recognised), e.g. " +
                    unknown.subList(0, Math.min(5, unknown.size())) + "; " + first + " is " + json;
        }
        return line;
    }

    /** Two slabs with key {@code k}: side by side, or one above the other. */
    private static JsonArray twoSlabs(String k, boolean upright) {
        return upright ? strings(k, k) : strings(k + k);
    }

    /**
     * Pattern B, S, B: one column, the same key top and bottom and another in the middle. The middle ingredient isn't
     * checked: it's whatever Every Compat made of Macaw's stick (the {@code c:rods/wooden} tag in the pack's file).
     */
    static boolean isSlabStickSlab(JsonObject key, JsonArray p) {
        if (p.size() != 3) return false;
        for (JsonElement row : p) if (!row.isJsonPrimitive()) return false;
        String top = p.get(0).getAsString(), mid = p.get(1).getAsString(), bottom = p.get(2).getAsString();
        if (top.length() != 1 || mid.length() != 1 || !top.equals(bottom) || top.equals(mid)) return false;
        return key.has(top) && key.has(mid);
    }

    private static JsonArray strings(String... s) {
        JsonArray a = new JsonArray();
        for (String x : s) a.add(x);
        return a;
    }
}
