package com.mintmachine.tweaks.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class RecipeEditsTest {
    static JsonObject json(String s) {
        return JsonParser.parseString(s.replace('\'', '"')).getAsJsonObject();
    }

    static final String SHAPED = "{'type':'minecraft:crafting_shaped','pattern':['CC'],'key':{'C':{'item':'minecraft:chest'}},'result':{'id':'a:box','count':1}}";
    static final String CREATE = "{'type':'create:mixing','ingredients':[{'item':'tfmg:silicon_ingot'},{'tag':'c:sand'}],"
            + "'results':[{'id':'tfmg:silicon_ingot','count':2},{'id':'minecraft:water','amount':250}]}";
    static final String ARS = "{'type':'ars_nouveau:crush','input':{'tag':'x:ores'},'output':[{'chance':1.0,'stack':{'count':1,'id':'x:gem'}}]}";

    @Test
    void readsInputsAndOutputs() {
        assertEquals(Set.of("minecraft:chest"), RecipeJson.inputs(json(SHAPED)));
        assertEquals(Set.of("tfmg:silicon_ingot", "#c:sand"), RecipeJson.inputs(json(CREATE)));
        assertEquals(Set.of("a:box"), RecipeJson.outputs(json(SHAPED)));
        assertEquals(Set.of("tfmg:silicon_ingot"), RecipeJson.outputs(json(CREATE))); // the fluid result is skipped
        assertEquals(Set.of("x:gem"), RecipeJson.outputs(json(ARS)));
        assertEquals("minecraft:smelting", RecipeJson.type(json("{'type':'smelting'}")));
    }

    @Test
    void replacesInputsWithAnItemATagOrAList() {
        JsonObject r = json(SHAPED);
        assertEquals(1, RecipeJson.replaceInput(r, "minecraft:chest", JsonParser.parseString("\"#c:chests\"")));
        assertEquals("c:chests", r.getAsJsonObject("key").getAsJsonObject("C").get("tag").getAsString());
        JsonObject c = json(CREATE);
        assertEquals(1, RecipeJson.replaceInput(c, "tfmg:silicon_ingot", JsonParser.parseString("[\"a:x\",\"#c:y\"]")));
        assertTrue(c.getAsJsonArray("ingredients").get(0).isJsonArray());
        assertEquals(Set.of("tfmg:silicon_ingot"), RecipeJson.outputs(c)); // results untouched
    }

    @Test
    void replacesOutputs() {
        JsonObject c = json(CREATE);
        assertEquals(1, RecipeJson.replaceOutput(c, "tfmg:silicon_ingot", "ae2:silicon"));
        assertEquals(Set.of("ae2:silicon"), RecipeJson.outputs(c));
        assertEquals(Set.of("tfmg:silicon_ingot", "#c:sand"), RecipeJson.inputs(c)); // inputs untouched
    }

    @Test
    void filtersWorkLikeKubeJs() {
        RecipeFilter.Recipe r = RecipeFilter.of("create:mixing/silicon", json(CREATE));
        assertTrue(RecipeFilter.parse(json("{'input':'tfmg:silicon_ingot'}")).test(r));
        assertTrue(RecipeFilter.parse(json("{'output':'tfmg:silicon_ingot','type':'create:mixing'}")).test(r));
        assertFalse(RecipeFilter.parse(json("{'output':'tfmg:silicon_ingot','not':[{'mod':'create'}]}")).test(r));
        assertTrue(RecipeFilter.parse(JsonParser.parseString("[{'id':'x:y'},{'mod':'create'}]".replace('\'', '"'))).test(r));
        assertEquals(List.of("a:b", "c:d"), RecipeFilter.parse(JsonParser.parseString("[{\"id\":\"a:b\"},{\"id\":\"c:d\"}]")).plainIds());
    }

    @Test
    void editFilesRemoveAndReplace() {
        Map<String, JsonElement> recipes = new LinkedHashMap<>();
        recipes.put("a:box", json(SHAPED));
        recipes.put("create:mixing/silicon", json(CREATE));
        recipes.put("x:crush", json(ARS));
        RecipeEdits.EditFile f = RecipeEdits.parse("t:test", json("{'remove':[{'output':'x:gem'}],"
                + "'replace_input':[{'from':'minecraft:chest','to':['minecraft:chest','quark:oak_chest'],'filter':{'type':'minecraft:crafting_shaped'}}],"
                + "'replace_output':[{'from':'tfmg:silicon_ingot','to':'ae2:silicon'}]}"));
        RecipeEdits.Result res = RecipeEdits.apply(recipes, Function.identity(), List.of(f), m -> true);
        assertFalse(recipes.containsKey("x:crush"));
        assertEquals(Map.of("t:test", 1), res.removedByFile);
        assertEquals(Map.of("t:test", 2), res.changedByFile);
        assertTrue(recipes.get("a:box").getAsJsonObject().getAsJsonObject("key").get("C").isJsonArray());
    }

    @Test
    void filesForMissingModsAreSkipped() {
        Map<String, JsonElement> recipes = new LinkedHashMap<>();
        recipes.put("x:crush", json(ARS));
        RecipeEdits.EditFile f = RecipeEdits.parse("t:test", json("{'required_mods':['nope'],'remove':[{'id':'x:crush'}]}"));
        RecipeEdits.apply(recipes, Function.identity(), List.of(f), m -> !m.equals("nope"));
        assertTrue(recipes.containsKey("x:crush"));
    }

    @Test
    void codeAddedRecipesAreCheckedAfterReading() {
        Map<String, JsonElement> recipes = new LinkedHashMap<>();
        recipes.put("a:box", json(SHAPED));
        RecipeEdits.EditFile f = RecipeEdits.parse("t:test", json("{'remove':[{'id':'ma:seed/infusion/starmetal'},{'output':'a:box'}]}"));
        RecipeEdits.Result res = RecipeEdits.apply(recipes, Function.identity(), List.of(f), m -> true);
        assertTrue(res.removeAfterReading("ma:seed/infusion/starmetal", "ma:infusion", Set::of, Set::of));
        assertFalse(res.removeAfterReading("ma:other", "ma:infusion", Set::of, Set::of));
    }

    @Test
    void conditions() {
        JsonObject r = json("{'neoforge:conditions':[{'type':'neoforge:mod_loaded','modid':'create'},"
                + "{'type':'neoforge:not','value':{'type':'neoforge:item_exists','item':'x:y'}}]}");
        assertTrue(Conditions.met(r, m -> m.equals("create"), i -> false));
        assertFalse(Conditions.met(r, m -> false, i -> false));
        assertFalse(Conditions.met(r, m -> true, i -> true));
        assertTrue(Conditions.met(json("{}"), m -> false, i -> false));
    }

    @Test
    void tagIngredientsCanBeSwappedToo() {
        JsonObject r = json("{'type':'minecraft:crafting_shaped','pattern':['C'],'key':{'C':{'tag':'c:chests/wooden'}},'result':{'id':'a:b'}}");
        assertTrue(RecipeJson.inputs(r).contains("#c:chests/wooden"));
        assertTrue(RecipeFilter.parse(json("{'input':'#c:chests/wooden'}")).test(RecipeFilter.of("a:b", r)));
        assertEquals(1, RecipeJson.replaceInput(r, "#c:chests/wooden", JsonParser.parseString("\"#kubejs:chests\"")));
        assertEquals("kubejs:chests", r.getAsJsonObject("key").getAsJsonObject("C").get("tag").getAsString());
    }

    @Test
    void swapsCarryTheOldConditionsAndPatchesSetKeys() {
        Map<String, JsonElement> recipes = new LinkedHashMap<>();
        recipes.put("ma:essence/x", json("{'neoforge:conditions':[{'type':'ma:crop_enabled','crop':'x'}],'type':'minecraft:crafting_shaped'}"));
        recipes.put("uf:mixing/diamond", json("{'type':'create:mixing','results':[{'id':'minecraft:diamond'}]}"));
        RecipeEdits.EditFile f = RecipeEdits.parse("t:t", json("{'swap':[{'old':'ma:essence/x','recipes':{'k:a':{'type':'create:mixing'},'k:b':{'neoforge:conditions':[{'type':'neoforge:mod_loaded','modid':'create'}],'type':'c:d'}}},"
                + "{'old':'ma:missing','id':'k:c','recipe':{'type':'x'}}],"
                + "'patch':[{'filter':{'mod':'uf','output':'minecraft:diamond','type':'create:mixing'},'set':{'heat_requirement':'superheated'}}]}"));
        RecipeEdits.Result res = RecipeEdits.apply(recipes, Function.identity(), List.of(f), m -> true);
        assertFalse(recipes.containsKey("ma:essence/x"));
        assertEquals(List.of("ma:missing"), res.swapsSkipped);
        assertEquals(1, res.pendingAdds.get("k:a").getAsJsonArray("neoforge:conditions").size());
        assertEquals(2, res.pendingAdds.get("k:b").getAsJsonArray("neoforge:conditions").size());
        assertEquals("superheated", recipes.get("uf:mixing/diamond").getAsJsonObject().get("heat_requirement").getAsString());
    }

    @Test
    void fluidsSwapButItemsDont() {
        JsonObject r = json("{'type':'x','ingredients':[{'item':'h:beer'},{'fluid':'h:beer','amount':250}],'results':[{'id':'h:beer','amount':100}]}");
        assertEquals(2, RecipeJson.replaceFluid(r, "h:beer", "b:beer"));
        assertEquals("h:beer", r.getAsJsonArray("ingredients").get(0).getAsJsonObject().get("item").getAsString());
    }

    @Test
    void conditionsAreNotIngredients() {
        // kubejs:silicon/tfmg_ingot_to_ae2: an item_exists condition names the item being swapped
        JsonObject r = json("{'neoforge:conditions':[{'type':'neoforge:item_exists','item':'tfmg:silicon_ingot'}],"
                + "'type':'minecraft:crafting_shapeless','ingredients':[{'item':'tfmg:silicon_ingot'}],'result':{'id':'ae2:silicon','count':1}}");
        assertEquals(Set.of("tfmg:silicon_ingot"), RecipeJson.inputs(r));
        assertEquals(1, RecipeJson.replaceInput(r, "tfmg:silicon_ingot", JsonParser.parseString("\"#c:ingots/silicon\"")));
        assertEquals("tfmg:silicon_ingot", r.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("item").getAsString());
        JsonObject f = json("{'neoforge:conditions':[{'type':'x:fluid_exists','fluid':'h:beer'}],'type':'x','ingredients':[{'fluid':'h:beer','amount':1}]}");
        assertEquals(1, RecipeJson.replaceFluid(f, "h:beer", "b:beer"));
        assertEquals("h:beer", f.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("fluid").getAsString());
    }

    @Test
    void createNestedResults() {
        // Create 6 / Ironworks / Ultimate Factory: {"item": {"id": ...}, "chance": ...}; the fluid entry stays a fluid
        JsonObject r = json("{'type':'create:compacting','heat_requirement':'heated','ingredients':[{'item':'minecraft:coal_block'},"
                + "{'type':'fluid_stack','amount':100,'fluid':'minecraft:lava'}],'results':[{'chance':0.3,'item':{'id':'minecraft:diamond'}},"
                + "{'amount':125,'id':'fruitsdelight:apple_jam'}]}");
        assertEquals(Set.of("minecraft:diamond"), RecipeJson.outputs(r));
        assertEquals(Set.of("minecraft:coal_block"), RecipeJson.inputs(r));
        assertEquals(1, RecipeJson.replaceOutput(r, "minecraft:diamond", "minecraft:emerald"));
        assertEquals("minecraft:emerald", r.getAsJsonArray("results").get(0).getAsJsonObject().getAsJsonObject("item").get("id").getAsString());
        assertEquals(Set.of("x:a"), RecipeJson.inputs(json("{'type':'x','ingredients':[{'item':{'id':'x:a'}}]}")));
        RecipeFilter.Recipe f = RecipeFilter.of("create_ultimate_factory:compacting_coalblock", r);
        assertTrue(RecipeFilter.parse(json("{'mod':'create_ultimate_factory','type':'create:compacting','output':'minecraft:emerald'}")).test(f));
    }
}
