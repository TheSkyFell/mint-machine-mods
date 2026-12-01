package com.mintmachine.tweaks.recipe;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/**
 * Reads and changes a recipe's JSON without knowing its recipe type, the way KubeJS's input and output filters do for
 * the common formats: ingredients are objects with an {@code "item"} (vanilla, Create, most mods); results sit under
 * {@code result}, {@code results}, {@code output} or {@code outputs}, as an item id string or an object with
 * {@code "id"} or {@code "item"} (or Ars Nouveau's {@code "stack"} wrapper, or Create's {@code "item": {"id": ...}}).
 * Objects with an {@code "amount"} are fluid stacks and are skipped. Load conditions ({@code neoforge:conditions} and
 * the like) aren't ingredients: they're never read or changed. Plain Java (Gson only), so it can be tested without the
 * game.
 */
public final class RecipeJson {
    private RecipeJson() {}

    private static final Set<String> RESULT_KEYS = Set.of("result", "results", "output", "outputs");

    /** {@code neoforge:conditions}, {@code conditions}, {@code fabric:load_conditions}: not part of the recipe. */
    static boolean isConditions(String key) {
        return key.equals("conditions") || key.endsWith(":conditions") || key.endsWith("load_conditions");
    }

    /** Keys whose values are neither ingredients nor results. */
    private static boolean skipForInputs(String key) {
        return RESULT_KEYS.contains(key) || isConditions(key);
    }

    /** Item ids among the recipe's results. Empty when the format isn't one of the common ones. */
    public static Set<String> outputs(JsonObject recipe) {
        Set<String> out = new LinkedHashSet<>();
        for (String key : RESULT_KEYS) {
            JsonElement e = recipe.get(key);
            if (e != null) collectOutputs(e, out);
        }
        return out;
    }

    private static void collectOutputs(JsonElement e, Set<String> out) {
        if (e.isJsonArray()) {
            for (JsonElement x : e.getAsJsonArray()) collectOutputs(x, out);
        } else if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
            out.add(e.getAsString());
        } else if (e.isJsonObject()) {
            JsonObject o = e.getAsJsonObject();
            if (o.has("stack") && o.get("stack").isJsonObject()) {
                collectOutputs(o.get("stack"), out);
                return;
            }
            if (o.has("item") && o.get("item").isJsonObject()) {
                collectOutputs(o.get("item"), out); // Create 6: {"item": {"id": ...}, "chance": ...}
                return;
            }
            if (o.has("amount") || o.has("fluid")) return; // a fluid stack
            String id = string(o, "id");
            if (id == null) id = string(o, "item");
            if (id != null) out.add(id);
        }
    }

    /**
     * Item ids the recipe's ingredients name directly, and the tags they name as {@code #tag} (tags aren't expanded:
     * they aren't loaded yet).
     */
    public static Set<String> inputs(JsonObject recipe) {
        Set<String> in = new LinkedHashSet<>();
        for (Map.Entry<String, JsonElement> e : recipe.entrySet()) {
            if (skipForInputs(e.getKey())) continue;
            collectInputs(e.getValue(), in);
        }
        return in;
    }

    private static void collectInputs(JsonElement e, Set<String> in) {
        if (e.isJsonArray()) {
            for (JsonElement x : e.getAsJsonArray()) collectInputs(x, in);
        } else if (e.isJsonObject()) {
            JsonObject o = e.getAsJsonObject();
            String item = string(o, "item");
            if (item != null) in.add(item);
            if (o.has("item") && o.get("item").isJsonObject()) {
                String nested = string(o.getAsJsonObject("item"), "id");
                if (nested != null) in.add(nested);
            }
            String tag = string(o, "tag");
            if (tag != null) in.add("#" + tag);
            for (Map.Entry<String, JsonElement> x : o.entrySet()) {
                String k = x.getKey();
                if (!k.equals("item") && !k.equals("tag") && !isConditions(k)) collectInputs(x.getValue(), in);
            }
        }
    }

    /**
     * Swaps every ingredient that names {@code from} (an item id, or a {@code #tag} for ingredients that name that tag)
     * for {@code to} (an item id, a {@code #tag}, or a list of item ids and tags), outside the results. Returns how many
     * were swapped.
     */
    public static int replaceInput(JsonObject recipe, String from, JsonElement to) {
        int n = 0;
        for (Map.Entry<String, JsonElement> e : recipe.entrySet()) {
            if (skipForInputs(e.getKey())) continue;
            JsonElement v = e.getValue();
            if (isItem(v, from)) {
                e.setValue(swapped(v.getAsJsonObject(), to));
                n++;
            } else {
                n += replaceInputIn(v, from, to);
            }
        }
        return n;
    }

    private static int replaceInputIn(JsonElement e, String from, JsonElement to) {
        int n = 0;
        if (e.isJsonArray()) {
            JsonArray a = e.getAsJsonArray();
            for (int i = 0; i < a.size(); i++) {
                if (isItem(a.get(i), from)) {
                    a.set(i, swapped(a.get(i).getAsJsonObject(), to));
                    n++;
                } else {
                    n += replaceInputIn(a.get(i), from, to);
                }
            }
        } else if (e.isJsonObject()) {
            for (Map.Entry<String, JsonElement> x : e.getAsJsonObject().entrySet()) {
                if (isConditions(x.getKey())) continue;
                if (isItem(x.getValue(), from)) {
                    x.setValue(swapped(x.getValue().getAsJsonObject(), to));
                    n++;
                } else {
                    n += replaceInputIn(x.getValue(), from, to);
                }
            }
        }
        return n;
    }

    private static boolean isItem(JsonElement e, String id) {
        if (!e.isJsonObject()) return false;
        if (id.startsWith("#")) return id.substring(1).equals(string(e.getAsJsonObject(), "tag"));
        return id.equals(string(e.getAsJsonObject(), "item"));
    }

    /** The ingredient {@code old} with its item swapped for {@code to}; other keys (a count, say) are kept when possible. */
    private static JsonElement swapped(JsonObject old, JsonElement to) {
        JsonElement value = ingredient(to);
        if (old.size() == 1 || !value.isJsonObject()) return value;
        JsonObject copy = old.deepCopy();
        copy.remove("item");
        copy.remove("tag");
        for (Map.Entry<String, JsonElement> e : value.getAsJsonObject().entrySet()) copy.add(e.getKey(), e.getValue());
        return copy;
    }

    /** {@code "a:b"} → {"item":"a:b"}, {@code "#a:b"} → {"tag":"a:b"}, a list → a list of those, an object as it is. */
    public static JsonElement ingredient(JsonElement spec) {
        if (spec.isJsonArray()) {
            JsonArray out = new JsonArray();
            for (JsonElement x : spec.getAsJsonArray()) out.add(ingredient(x));
            return out;
        }
        if (spec.isJsonPrimitive()) {
            String s = spec.getAsString();
            JsonObject o = new JsonObject();
            if (s.startsWith("#")) o.addProperty("tag", s.substring(1));
            else o.addProperty("item", s);
            return o;
        }
        return spec.deepCopy();
    }

    /** Swaps the item {@code from} for {@code to} in the results. Returns how many were swapped. */
    public static int replaceOutput(JsonObject recipe, String from, String to) {
        int n = 0;
        for (String key : RESULT_KEYS) {
            JsonElement e = recipe.get(key);
            if (e == null) continue;
            if (e.isJsonPrimitive() && from.equals(e.getAsString())) {
                recipe.add(key, new JsonPrimitive(to));
                n++;
            } else {
                n += replaceOutputIn(e, from, to);
            }
        }
        return n;
    }

    private static int replaceOutputIn(JsonElement e, String from, String to) {
        int n = 0;
        if (e.isJsonArray()) {
            JsonArray a = e.getAsJsonArray();
            for (int i = 0; i < a.size(); i++) {
                JsonElement x = a.get(i);
                if (x.isJsonPrimitive() && from.equals(x.getAsString())) {
                    a.set(i, new JsonPrimitive(to));
                    n++;
                } else {
                    n += replaceOutputIn(x, from, to);
                }
            }
        } else if (e.isJsonObject()) {
            JsonObject o = e.getAsJsonObject();
            if (o.has("stack") && o.get("stack").isJsonObject()) return replaceOutputIn(o.get("stack"), from, to);
            if (o.has("item") && o.get("item").isJsonObject()) return replaceOutputIn(o.get("item"), from, to);
            if (o.has("amount") || o.has("fluid")) return 0;
            for (String k : new String[] {"id", "item"}) {
                if (from.equals(string(o, k))) {
                    o.addProperty(k, to);
                    n++;
                }
            }
        }
        return n;
    }

    /**
     * Swaps the fluid {@code from} for {@code to} wherever a fluid is named: {@code "fluid": "..."} values, and the id of
     * a fluid stack ({@code "id"} next to an {@code "amount"}). Item ids are left alone, even when an item shares the
     * fluid's id. Returns how many were swapped.
     */
    public static int replaceFluid(JsonElement e, String from, String to) {
        int n = 0;
        if (e.isJsonArray()) {
            for (JsonElement x : e.getAsJsonArray()) n += replaceFluid(x, from, to);
        } else if (e.isJsonObject()) {
            JsonObject o = e.getAsJsonObject();
            if (from.equals(string(o, "fluid"))) {
                o.addProperty("fluid", to);
                n++;
            }
            if (o.has("amount") && from.equals(string(o, "id"))) {
                o.addProperty("id", to);
                n++;
            }
            for (Map.Entry<String, JsonElement> x : o.entrySet()) {
                if (isConditions(x.getKey())) continue;
                if (x.getValue().isJsonArray() || x.getValue().isJsonObject()) n += replaceFluid(x.getValue(), from, to);
            }
        }
        return n;
    }

    /** The recipe's {@code type}, with "minecraft:" added when it has no namespace. */
    public static String type(JsonObject recipe) {
        String t = string(recipe, "type");
        if (t == null) return "";
        return t.indexOf(':') < 0 ? "minecraft:" + t : t;
    }

    static String string(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isString() ? e.getAsString() : null;
    }
}
