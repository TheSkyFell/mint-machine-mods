package com.mintmachine.tweaks.modules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mintmachine.tweaks.PackTweaks;
import com.mintmachine.tweaks.recipe.RecipeJson;
import com.mintmachine.tweaks.recipe.RecipeModule;
import com.mintmachine.tweaks.recipe.RecipeSet;

/**
 * Lets Create machines make the Let's Do foods: every recipe of a Let's Do workstation gets a matching Create recipe,
 * so new or changed Let's Do recipes are covered automatically:
 * <pre>
 *   Farm &amp; Charm cutting board  -> Mechanical Saw (create:cutting)
 *   Farm &amp; Charm mincer         -> Millstone (create:milling)
 *   Farm &amp; Charm drying         -> smoking (Smoker, or an Encased Fan through fire)
 *   crafting bowl, palm bar     -> Mixer over a Basin
 *   cooking pot, roaster        -> Mixer over a heated Basin (with the bowl or other container)
 *   stove                       -> Press over a heated Basin
 *   cutting board assembly      -> Press over a Basin
 *   Bakery jam pot              -> Mixer over a heated Basin, with one jar per jam
 *   Brewery brew kettle         -> Mixer over a heated Basin, 1000 mB water and a mug (bottle for whiskey)
 *   Meadow cooking pot          -> Mixer over a heated Basin with water
 *   Meadow cheese form          -> Press over a Basin (gives the wooden bucket back)
 *   HerbalBrews tea kettle      -> Mixer over a heated Basin with 250 mB water
 *   Vinery apple mashing        -> Millstone; apple fermenting and wine -> Mixer, with juice and a wine bottle
 * </pre>
 * Almost Unified runs afterwards, so these recipes use the merged items too. Skipped where another installed mod
 * already covers it: [Let's Do Addon] Compat turns crafting bowl recipes into Create mixing, and Farm &amp; Charm cooking
 * pot recipes into Farmer's Delight ones that Create: Central Kitchen lets the Mixer make. Corn kernels get no smoker
 * drying recipe (they make popcorn there). Ids: kubejs:letsdo/&lt;machine&gt;/&lt;source id&gt;. Was letsdo_create.js.
 */
public final class LetsDoCreate implements RecipeModule {
    private static final List<String> TYPES = List.of("minecraft:smoking", "minecraft:smelting", "farm_and_charm:cutting_board",
            "farm_and_charm:mincer", "farm_and_charm:drying", "farm_and_charm:crafting_bowl", "farm_and_charm:pot_cooking",
            "farm_and_charm:roaster", "farm_and_charm:stove", "farm_and_charm:cutting_board_assembly", "bakery:jam_cooking",
            "brewery:brewing", "meadow:cooking", "meadow:cheese", "herbalbrews:kettle_brewing", "beachparty:palm_bar_mixing",
            "vinery:apple_mashing", "vinery:apple_fermenting", "vinery:wine_fermentation");
    private static final Set<String> DRYING_SKIP = Set.of("cornexpansion:farm_and_charm/drying/dried_kernels");

    public String name() {
        return "Let's Do in Create";
    }

    private RecipeSet recipes;
    private final Map<String, JsonObject> made = new LinkedHashMap<>();
    private final List<String> failed = new ArrayList<>();

    public String run(RecipeSet recipes) {
        this.recipes = recipes;
        made.clear();
        failed.clear();
        Map<String, List<Map.Entry<String, JsonObject>>> byType = new HashMap<>();
        for (String t : TYPES) byType.put(t, new ArrayList<>());
        for (Map.Entry<String, JsonObject> e : recipes.all()) {
            List<Map.Entry<String, JsonObject>> list = byType.get(RecipeJson.type(e.getValue()));
            if (list != null && recipes.conditionsMet(e.getValue())) list.add(e);
        }
        Set<String> cooked = new HashSet<>();
        for (String t : List.of("minecraft:smoking", "minecraft:smelting")) {
            for (var e : byType.get(t)) {
                for (JsonElement i : Json.list(e.getValue().get("ingredient"))) {
                    String item = i.isJsonObject() ? Json.str(i.getAsJsonObject(), "item") : null;
                    if (item != null) cooked.add(item);
                }
            }
        }
        boolean compat = recipes.modLoaded("letsdocompat");
        boolean kitchen = recipes.modLoaded("create_central_kitchen");

        each(byType, "farm_and_charm:cutting_board", (j, id) -> add("cutting", id, j, Json.obj("type", "create:cutting",
                "ingredients", Json.arr(j.get("ingredient")), "results", results(j.get("result")), "processing_time", 50)));
        each(byType, "farm_and_charm:mincer", (j, id) -> add("milling", id, j, Json.obj("type", "create:milling",
                "ingredients", Json.arr(j.get("ingredient")), "results", results(j.get("result")), "processing_time", 100)));
        each(byType, "farm_and_charm:drying", (j, id) -> {
            JsonElement in = j.get("ingredient");
            String item = in != null && in.isJsonObject() ? Json.str(in.getAsJsonObject(), "item") : null;
            if (item != null && cooked.contains(item)) return;
            if (DRYING_SKIP.contains(id)) return;
            add("drying", id, j, Json.obj("type", "minecraft:smoking", "ingredient", in, "result", Json.result(j.get("result")),
                    "cookingtime", 300, "experience", 0.1));
        });
        if (!compat) each(byType, "farm_and_charm:crafting_bowl", (j, id) -> add("mixing", id, j, Json.obj("type", "create:mixing",
                "ingredients", j.get("ingredients"), "results", Json.arr(Json.result(j.get("result"))))));
        if (!(compat && kitchen)) each(byType, "farm_and_charm:pot_cooking", (j, id) -> heatedWithContainer(j, id,
                !(j.has("requireContainer") && !j.get("requireContainer").getAsBoolean())));
        each(byType, "farm_and_charm:roaster", (j, id) -> heatedWithContainer(j, id, true));
        each(byType, "farm_and_charm:stove", (j, id) -> add("heated_compacting", id, j, Json.obj("type", "create:compacting",
                "ingredients", j.get("ingredients"), "results", Json.arr(Json.result(j.get("result"))), "heat_requirement", "heated")));
        each(byType, "farm_and_charm:cutting_board_assembly", (j, id) -> add("compacting", id, j, Json.obj("type", "create:compacting",
                "ingredients", j.get("ingredients"), "results", Json.arr(Json.result(j.get("result"))))));
        each(byType, "bakery:jam_cooking", (j, id) -> {
            JsonObject res = Json.result(j.get("result"));
            JsonArray ings = Json.list(j.get("ingredients"));
            for (int i = 0; i < res.get("count").getAsInt(); i++) ings.add(Json.item("bakery:jar"));
            add("heated_mixing", id, j, heatedMixing(ings, res));
        });
        each(byType, "brewery:brewing", (j, id) -> {
            JsonObject res = Json.result(j.get("result"));
            String path = res.get("id").getAsString().substring(res.get("id").getAsString().indexOf(':') + 1);
            JsonArray ings = Json.list(j.get("ingredients"));
            ings.add(Json.item(path.startsWith("whiskey_") ? "minecraft:glass_bottle" : "brewery:beer_mug"));
            ings.add(Json.water(1000));
            add("heated_mixing", id, j, heatedMixing(ings, res));
        });
        each(byType, "meadow:cooking", (j, id) -> {
            JsonArray ings = Json.list(j.get("ingredients"));
            if (j.has("liquid") && j.get("liquid").isJsonObject()) {
                JsonObject liquid = j.getAsJsonObject("liquid");
                if (!"meadow:water".equals(Json.str(liquid, "id"))) return; // only water has a Create equivalent
                ings.add(Json.water(250 * Json.num(liquid, "amount", 1)));
            }
            add("heated_mixing", id, j, heatedMixing(ings, Json.result(j.get("result"))));
        });
        each(byType, "meadow:cheese", (j, id) -> add("compacting", id, j, Json.obj("type", "create:compacting",
                "ingredients", Json.arr(j.get("bucket"), j.get("ingredient")),
                "results", Json.arr(Json.result(j.get("result")), Json.obj("id", "meadow:wooden_bucket", "count", 1)))));
        each(byType, "herbalbrews:kettle_brewing", (j, id) -> {
            JsonArray ings = Json.list(j.get("ingredients"));
            ings.add(Json.water(250));
            add("heated_mixing", id, j, heatedMixing(ings, Json.result(j.get("result"))));
        });
        each(byType, "beachparty:palm_bar_mixing", (j, id) -> add("mixing", id, j, Json.obj("type", "create:mixing",
                "ingredients", j.get("ingredients"), "results", Json.arr(Json.result(j.get("result"))))));
        each(byType, "vinery:apple_mashing", (j, id) -> add("milling", id, j, Json.obj("type", "create:milling",
                "ingredients", Json.arr(j.get("input")), "results", Json.arr(Json.result(j.get("output"))), "processing_time", 100)));
        each(byType, "vinery:apple_fermenting", (j, id) -> {
            JsonArray ings = Json.arr(j.get("input"));
            if (bottleRequired(j)) ings.add(Json.item("vinery:wine_bottle"));
            add("mixing", id, j, Json.obj("type", "create:mixing", "ingredients", ings, "results", Json.arr(Json.result(j.get("output")))));
        });
        each(byType, "vinery:wine_fermentation", (j, id) -> {
            JsonArray ings = Json.list(j.get("ingredients"));
            if (j.has("juice") && j.get("juice").isJsonObject() && Json.num(j.getAsJsonObject("juice"), "amount", 0) > 0) {
                String t = String.valueOf(Json.str(j.getAsJsonObject("juice"), "type"));
                ings.add(Json.item(t.equals("apple") ? "vinery:apple_juice" : "vinery:" + t.replace("_general", "") + "_grapejuice"));
            }
            if (bottleRequired(j)) ings.add(Json.item("vinery:wine_bottle"));
            add("mixing", id, j, Json.obj("type", "create:mixing", "ingredients", ings, "results", Json.arr(Json.result(j.get("result")))));
        });

        for (Map.Entry<String, JsonObject> e : made.entrySet()) recipes.add(e.getKey(), e.getValue());
        if (!failed.isEmpty()) PackTweaks.LOG.warn("[Pack Tweaks] Let's Do in Create skipped: {}", failed);
        StringBuilder found = new StringBuilder();
        if (made.isEmpty()) for (String t : TYPES) found.append(t).append(' ').append(byType.get(t).size()).append(", ");
        return "added " + made.size() + " Create recipes for Let's Do workstations" + (made.isEmpty() ? " (found " + found + ")" : "");
    }

    private void each(Map<String, List<Map.Entry<String, JsonObject>>> byType, String type, BiConsumer<JsonObject, String> fn) {
        for (Map.Entry<String, JsonObject> e : byType.get(type)) {
            try {
                fn.accept(e.getValue(), e.getKey());
            } catch (RuntimeException ex) {
                failed.add(type + " " + e.getKey() + ": " + ex.getMessage());
            }
        }
    }

    private void add(String machine, String srcId, JsonObject source, JsonObject json) {
        String id = "kubejs:letsdo/" + machine + "/" + srcId.replaceFirst(":", "_").replace('/', '_');
        made.putIfAbsent(id, Json.withConditionsOf(source, json));
    }

    private void heatedWithContainer(JsonObject j, String id, boolean needContainer) {
        JsonArray ings = Json.list(j.get("ingredients"));
        if (needContainer && j.has("container") && j.get("container").isJsonObject()) {
            JsonObject c = j.getAsJsonObject("container");
            String cid = Json.str(c, "id");
            if (cid == null) cid = Json.str(c, "item");
            if (cid != null) ings.add(Json.item(cid));
        }
        add("heated_mixing", id, j, heatedMixing(ings, Json.result(j.get("result"))));
    }

    private static JsonObject heatedMixing(JsonArray ings, JsonObject result) {
        return Json.obj("type", "create:mixing", "ingredients", ings, "results", Json.arr(result), "heat_requirement", "heated");
    }

    private static JsonArray results(JsonElement r) {
        JsonArray out = new JsonArray();
        for (JsonElement e : Json.list(r)) out.add(Json.result(e));
        return out;
    }

    private static boolean bottleRequired(JsonObject j) {
        return j.has("wine_bottle") && j.get("wine_bottle").isJsonObject()
                && j.getAsJsonObject("wine_bottle").has("required") && j.getAsJsonObject("wine_bottle").get("required").getAsBoolean();
    }
}
