package com.mintmachine.tweaks.modules;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mintmachine.tweaks.recipe.RecipeJson;
import com.mintmachine.tweaks.recipe.RecipeModule;
import com.mintmachine.tweaks.recipe.RecipeSet;

/**
 * Every Compat copies Macaw's recipes for every wood in the pack. Two of Macaw's own changed shape for Polymorph-free
 * crafting (polymorph_free.js, now kubejs/data/mintmachine/mintmachine_tweaks/recipe_edits/polymorph_free.json), so
 * the copies change the same way: plank paths are two slabs side by side for 2x the paths (one above the other for
 * Botania's woods, whose two slabs side by side already turn back into the block), and louvered shutters are slab,
 * stick, slab. The copies are made when the game starts, so they're found here rather than listed. Every Compat's
 * oak copies for woods without their own pieces are removed by that edit file. Was part of polymorph_free.js.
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
        int paths = 0, louvered = 0;
        for (Map.Entry<String, JsonObject> e : recipes.all()) {
            String id = e.getKey();
            boolean isPath = PATH.matcher(id).find(), isLouvered = LOUVERED.matcher(id).find();
            if (!isPath && !isLouvered) continue;
            JsonObject j = e.getValue();
            if (!RecipeJson.type(j).startsWith("minecraft:crafting_") || !j.has("result") || !j.get("result").isJsonObject()) continue;
            JsonObject made = Json.result(j.get("result"));
            if (isPath && j.has("ingredients") && j.get("ingredients").isJsonArray() && j.getAsJsonArray("ingredients").size() == 1) {
                JsonArray pattern = PATH_UPRIGHT.matcher(id).find() ? strings("#", "#") : strings("##");
                made.addProperty("count", made.get("count").getAsInt() * 2);
                changes.add(Map.entry(id, Json.withConditionsOf(j, Json.obj("type", "minecraft:crafting_shaped", "category", "misc",
                        "pattern", pattern, "key", Json.obj("#", j.getAsJsonArray("ingredients").get(0)), "result", made))));
                paths++;
            } else if (isLouvered && j.has("key") && j.has("pattern") && j.getAsJsonObject("key").size() == 1) {
                String k = j.getAsJsonObject("key").keySet().iterator().next();
                JsonArray p = j.getAsJsonArray("pattern");
                if (!p.equals(strings(k, k, k))) continue;
                changes.add(Map.entry(id, Json.withConditionsOf(j, Json.obj("type", "minecraft:crafting_shaped", "category", "misc",
                        "pattern", strings("B", "S", "B"), "key", Json.obj("B", j.getAsJsonObject("key").get(k), "S", Json.obj("tag", "c:rods/wooden")),
                        "result", made))));
                louvered++;
            }
        }
        for (Map.Entry<String, JsonObject> c : changes) recipes.add(c.getKey(), c.getValue());
        return "reshaped " + paths + " plank paths and " + louvered + " louvered shutters";
    }

    private static JsonArray strings(String... s) {
        JsonArray a = new JsonArray();
        for (String x : s) a.add(x);
        return a;
    }
}
