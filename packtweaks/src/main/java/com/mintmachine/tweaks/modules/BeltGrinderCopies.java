package com.mintmachine.tweaks.modules;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mintmachine.tweaks.recipe.RecipeJson;
import com.mintmachine.tweaks.recipe.RecipeModule;
import com.mintmachine.tweaks.recipe.RecipeSet;

/**
 * Create: Vintage Grinder Edition's Belt Grinder polishes everything sand paper can: every create:sandpaper_polishing
 * recipe gets a vintage_grinder:polishing copy that works at any speed (at most 4 results, the grinder's limit).
 * Inputs that already have a grinder recipe keep it (the mod's rose quartz one, with its 2% chance of handing the
 * quartz back). Was mintmachine_belt_grinder.js.
 */
public final class BeltGrinderCopies implements RecipeModule {
    private static final int TIME = 100;      // ticks, as the mod's own rose quartz recipe
    private static final int MAX_RESULTS = 4;

    public String name() {
        return "Belt Grinder";
    }

    public String run(RecipeSet recipes) {
        if (!recipes.modLoaded("vintage_grinder")) return "Vintage Grinder not installed";
        Set<String> covered = new HashSet<>();
        List<Map.Entry<String, JsonObject>> sandpaper = new ArrayList<>();
        for (Map.Entry<String, JsonObject> e : recipes.all()) {
            String type = RecipeJson.type(e.getValue());
            if (!recipes.conditionsMet(e.getValue())) continue;
            if (type.equals("vintage_grinder:polishing") && e.getValue().has("ingredients")) covered.add(e.getValue().get("ingredients").toString());
            else if (type.equals("create:sandpaper_polishing")) sandpaper.add(e);
        }
        int added = 0;
        List<String> skipped = new ArrayList<>();
        for (Map.Entry<String, JsonObject> e : sandpaper) {
            JsonObject j = e.getValue();
            JsonArray ings = j.has("ingredients") && j.get("ingredients").isJsonArray() ? j.getAsJsonArray("ingredients") : null;
            JsonArray results = j.has("results") && j.get("results").isJsonArray() ? j.getAsJsonArray("results") : null;
            if (ings == null || results == null || ings.size() != 1 || results.isEmpty()) {
                skipped.add(e.getKey());
                continue;
            }
            if (!covered.add(ings.toString())) continue;
            JsonArray firstResults = new JsonArray();
            for (int i = 0; i < Math.min(MAX_RESULTS, results.size()); i++) firstResults.add(results.get(i).deepCopy());
            int time = Json.num(j, "processing_time", 0);
            JsonObject copy = Json.obj("type", "vintage_grinder:polishing", "ingredients", ings, "results", firstResults,
                    "processing_time", time > 0 ? time : TIME);
            recipes.add("kubejs:belt_grinder/" + e.getKey().replace(':', '/'), Json.withConditionsOf(j, copy));
            added++;
        }
        return added + " sand paper recipes copied" + (skipped.isEmpty() ? "" : "; skipped " + skipped);
    }
}
