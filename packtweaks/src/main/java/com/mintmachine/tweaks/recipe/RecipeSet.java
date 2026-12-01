package com.mintmachine.tweaks.recipe;

import java.util.Map;

import com.google.gson.JsonObject;

/** The recipes' JSON as the modules see it: read, add, remove; plus what's installed. */
public interface RecipeSet {
    /** Every recipe that is a JSON object, id to JSON (live: changes to the objects stick). */
    Iterable<Map.Entry<String, JsonObject>> all();

    JsonObject get(String id);

    void add(String id, JsonObject json);

    boolean remove(String id);

    boolean itemExists(String id);

    boolean modLoaded(String modId);

    /** Whether the recipe's own neoforge:conditions (mod_loaded, item_exists, and/or/not, true/false) pass. */
    boolean conditionsMet(JsonObject json);
}
