package com.mintmachine.tweaks.tags;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class TagEditsTest {
    static JsonObject json(String s) {
        return JsonParser.parseString(s.replace('\'', '"')).getAsJsonObject();
    }

    static final Set<String> ITEMS = Set.of("fruitsdelight:blueberry", "hearthandharvest:blueberries",
            "farmersdelight:tomato", "vinery:tomatoes", "other:tomato", "farmersdelight:onion",
            "chipped:a", "chipped:b", "ae2:facades");

    @Test
    void addsListedIdsThatExist() {
        var f = TagEdits.parse("t", json("{'add':{'unify:blueberry':['fruitsdelight:blueberry','hearthandharvest:blueberries','gone:blueberry']}}"));
        assertEquals("minecraft:item", f.registry());
        assertEquals(Map.of("unify:blueberry", List.of("fruitsdelight:blueberry", "hearthandharvest:blueberries")),
                TagEdits.resolve(f, ITEMS, m -> true));
    }

    @Test
    void matchesNamesOnlyInTheListedMods() {
        var f = TagEdits.parse("t", json("{'add_by_name':{'namespaces':['farmersdelight','vinery'],'tags':{'unify:tomato':['tomato','tomatoes']}}}"));
        assertEquals(Map.of("unify:tomato", List.of("farmersdelight:tomato", "vinery:tomatoes")), TagEdits.resolve(f, ITEMS, m -> true));
    }

    @Test
    void dropsTagsBelowMinMembers() {
        var f = TagEdits.parse("t", json("{'min_members':2,'add':{'unify:blueberry':['fruitsdelight:blueberry']},"
                + "'add_by_name':{'namespaces':['farmersdelight','vinery'],'tags':{'unify:onion':['onion'],'unify:tomato':['tomato','tomatoes']}}}"));
        assertEquals(Set.of("unify:tomato"), TagEdits.resolve(f, ITEMS, m -> true).keySet());
    }

    @Test
    void expandsWholeModsAndReadsTheRegistry() {
        var f = TagEdits.parse("t", json("{'registry':'creative_mode_tab','add':{'c:hidden_from_recipe_viewers':['ae2:facades','@chipped','@missing']}}"));
        assertEquals("minecraft:creative_mode_tab", f.registry());
        assertEquals(List.of("ae2:facades", "chipped:a", "chipped:b"), TagEdits.resolve(f, ITEMS, m -> true).get("c:hidden_from_recipe_viewers"));
    }

    @Test
    void skipsTheFileWhenARequiredModIsMissing() {
        var f = TagEdits.parse("t", json("{'requires_mods':['almostunified'],'add':{'unify:blueberry':['fruitsdelight:blueberry']}}"));
        assertTrue(TagEdits.resolve(f, ITEMS, m -> !m.equals("almostunified")).isEmpty());
        assertEquals(1, TagEdits.resolve(f, ITEMS, m -> true).size());
    }

    @Test
    void ignoresCommentKeys() {
        var f = TagEdits.parse("t", json("{'add':{'_comment':['x'],'unify:blueberry':'fruitsdelight:blueberry'}}"));
        assertEquals(Set.of("unify:blueberry"), TagEdits.resolve(f, ITEMS, m -> true).keySet());
    }
}
