package com.mintmachine.tweaks.modules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mintmachine.tweaks.recipe.RecipeSet;

class EveryCompatShapesTest {
    static JsonObject json(String s) {
        return JsonParser.parseString(s.replace('\'', '"')).getAsJsonObject();
    }

    /** An in-memory recipe set with Every Compat installed. */
    static final class Set_ implements RecipeSet {
        final Map<String, JsonObject> map = new LinkedHashMap<>();

        public Iterable<Map.Entry<String, JsonObject>> all() {
            return map.entrySet();
        }

        public JsonObject get(String id) {
            return map.get(id);
        }

        public void add(String id, JsonObject json) {
            map.put(id, json);
        }

        public boolean remove(String id) {
            return map.remove(id) != null;
        }

        public boolean itemExists(String id) {
            return true;
        }

        public boolean modLoaded(String modId) {
            return true;
        }

        public Set<String> itemTag(String tag) {
            return Set.of();
        }

        public boolean conditionsMet(JsonObject json) {
            return true;
        }
    }

    static final String TWO_SIDE = "{'type':'minecraft:crafting_shaped','category':'misc','pattern':['##'],'key':{'#':{'item':'%s'}},'result':{'id':'%s','count':6}}";

    @Test
    void copiesBuiltFromTheChangedMacawRecipes() {
        Set_ s = new Set_();
        s.add("everycomp:mcp/quark/azalea_planks_path", json(String.format(TWO_SIDE, "quark:azalea_slab", "everycomp:mcp/quark/azalea_planks_path")));
        s.add("everycomp:mcp/botania/livingwood_planks_path", json(String.format(TWO_SIDE, "botania:livingwood_planks_slab", "everycomp:mcp/botania/livingwood_planks_path")));
        s.add("everycomp:mcw/quark/azalea_louvered_shutter", json("{'type':'minecraft:crafting_shaped','pattern':['B','S','B'],"
                + "'key':{'B':{'item':'quark:azalea_slab'},'S':{'tag':'c:rods/wooden'}},'result':{'id':'everycomp:mcw/quark/azalea_louvered_shutter','count':3}}"));
        String line = new EveryCompatShapes().run(s);
        assertEquals("2 plank paths (1 already two slabs, 1 turned upright, 0 reshaped from one slab), 1 louvered shutters (1 already slab-stick-slab, 0 reshaped)", line);
        assertEquals(JsonParser.parseString("[\"#\",\"#\"]"), s.get("everycomp:mcp/botania/livingwood_planks_path").get("pattern"));
        assertEquals(6, s.get("everycomp:mcp/botania/livingwood_planks_path").getAsJsonObject("result").get("count").getAsInt());
        assertEquals(JsonParser.parseString("[\"##\"]"), s.get("everycomp:mcp/quark/azalea_planks_path").get("pattern"));
    }

    @Test
    void copiesInMacawsOldShapes() {
        Set_ s = new Set_();
        s.add("everycomp:mcp/quark/azalea_planks_path", json("{'neoforge:conditions':[{'type':'neoforge:mod_loaded','modid':'quark'}],"
                + "'type':'minecraft:crafting_shapeless','ingredients':[{'item':'quark:azalea_slab'}],'result':{'id':'everycomp:mcp/quark/azalea_planks_path','count':3}}"));
        s.add("everycomp:mcw/quark/azalea_louvered_shutter", json("{'type':'minecraft:crafting_shaped','pattern':['#','#','#'],"
                + "'key':{'#':{'item':'quark:azalea_slab'}},'result':{'id':'everycomp:mcw/quark/azalea_louvered_shutter','count':3}}"));
        s.add("everycomp:mcw/quark/odd_louvered_shutter", json("{'type':'minecraft:crafting_shapeless','ingredients':[],'result':{'id':'x:y'}}"));
        String line = new EveryCompatShapes().run(s);
        assertTrue(line.startsWith("1 plank paths (0 already two slabs, 0 turned upright, 1 reshaped from one slab), 2 louvered shutters (0 already slab-stick-slab, 1 reshaped); 1 left alone"), line);
        JsonObject path = s.get("everycomp:mcp/quark/azalea_planks_path");
        assertEquals(6, path.getAsJsonObject("result").get("count").getAsInt());
        assertTrue(path.has("neoforge:conditions"));
        assertEquals(JsonParser.parseString("[\"B\",\"S\",\"B\"]"), s.get("everycomp:mcw/quark/azalea_louvered_shutter").get("pattern"));
    }

    @Test
    void slabStickSlabWhateverTheStickBecame() {
        Set_ s = new Set_();
        s.add("everycomp:mcw/x/y_louvered_shutter", json("{'type':'minecraft:crafting_shaped','pattern':['B','S','B'],"
                + "'key':{'B':{'item':'x:y_slab'},'S':[{'item':'minecraft:stick'}]},'result':{'id':'everycomp:mcw/x/y_louvered_shutter','count':3}}"));
        assertEquals("0 plank paths (0 already two slabs, 0 turned upright, 0 reshaped from one slab), 1 louvered shutters (1 already slab-stick-slab, 0 reshaped)",
                new EveryCompatShapes().run(s));
        s.add("everycomp:mcw/x/z_louvered_shutter", json("{'type':'minecraft:crafting_shaped','pattern':['BSB'],"
                + "'key':{'B':{'item':'x:z_slab'},'S':{'item':'minecraft:stick'}},'result':{'id':'everycomp:mcw/x/z_louvered_shutter','count':3}}"));
        String line = new EveryCompatShapes().run(s);
        assertTrue(line.contains("1 left alone") && line.contains("everycomp:mcw/x/z_louvered_shutter is {"), line);
    }
}
