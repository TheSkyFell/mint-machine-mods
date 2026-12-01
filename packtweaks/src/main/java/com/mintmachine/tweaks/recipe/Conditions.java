package com.mintmachine.tweaks.recipe;

import java.util.function.Predicate;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Checks a recipe's {@code neoforge:conditions} before the game does, so the recipe modules can skip recipes that won't
 * load: mod_loaded, item_exists, not, and, or, true, false. Any other condition counts as passing. Plain Java (Gson
 * only), so it can be tested without the game.
 */
public final class Conditions {
    private Conditions() {}

    public static final String KEY = "neoforge:conditions";

    public static boolean met(JsonObject json, Predicate<String> modLoaded, Predicate<String> itemExists) {
        JsonElement c = json.get(KEY);
        if (c == null || !c.isJsonArray()) return true;
        for (JsonElement e : c.getAsJsonArray()) if (!test(e, modLoaded, itemExists)) return false;
        return true;
    }

    static boolean test(JsonElement e, Predicate<String> modLoaded, Predicate<String> itemExists) {
        if (!e.isJsonObject()) return true;
        JsonObject o = e.getAsJsonObject();
        String type = RecipeJson.string(o, "type");
        if (type == null) return true;
        switch (type) {
            case "neoforge:true": return true;
            case "neoforge:false": return false;
            case "neoforge:mod_loaded": return o.has("modid") && modLoaded.test(o.get("modid").getAsString());
            case "neoforge:item_exists": return o.has("item") && itemExists.test(o.get("item").getAsString());
            case "neoforge:not": return o.has("value") && !test(o.get("value"), modLoaded, itemExists);
            case "neoforge:and": {
                JsonArray a = o.getAsJsonArray("values");
                if (a != null) for (JsonElement x : a) if (!test(x, modLoaded, itemExists)) return false;
                return true;
            }
            case "neoforge:or": {
                JsonArray a = o.getAsJsonArray("values");
                if (a == null) return true;
                for (JsonElement x : a) if (test(x, modLoaded, itemExists)) return true;
                return false;
            }
            default: return true;
        }
    }
}
