package com.mintmachine.realms.locks;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class LockRulesTest {
    @Test
    void defaultsParseWithoutErrors() {
        List<String> errors = new ArrayList<>();
        Map<String, LockRules.Lock> locks = LockRules.parse(LockRules.defaults(), errors);
        assertTrue(errors.isEmpty(), errors.toString());
        assertEquals(9, locks.size());
        assertEquals("mintmachine:space/cleared_for_launch", locks.get("northstar:moon").advancement());
        assertEquals("botania:main/gaia_guardian_kill", locks.get("twilightforest:twilight_forest").advancement());
        assertEquals("northstar:one_small_step", locks.get("northstar:mars_orbit").advancement());
        assertEquals("Set foot on Mars", locks.get("northstar:venus").label());
    }

    @Test
    void stringValuesNotesAndBadEntries() {
        JsonObject root = JsonParser.parseString("""
                {"locks": {
                  "_note": "skipped",
                  "northstar:moon": "minecraft:story/mine_diamond",
                  "Bad Dim": "a:b",
                  "northstar:mars": {"label": "no advancement"},
                  "northstar:venus": {"advancement": "northstar:one_giant_leap", "label": ""}
                }}""").getAsJsonObject();
        List<String> errors = new ArrayList<>();
        Map<String, LockRules.Lock> locks = LockRules.parse(root, errors);
        assertEquals(2, locks.size());
        assertEquals(2, errors.size());
        assertEquals("minecraft:story/mine_diamond", locks.get("northstar:moon").label());
        assertEquals("northstar:one_giant_leap", locks.get("northstar:venus").label());
    }

    @Test
    void missingLocksObject() {
        List<String> errors = new ArrayList<>();
        assertTrue(LockRules.parse(new JsonObject(), errors).isEmpty());
        assertEquals(1, errors.size());
    }

    @Test
    void entriesForMissingModsAreDropped() {
        Map<String, LockRules.Lock> all = LockRules.parse(LockRules.defaults(), new ArrayList<>());
        Map<String, LockRules.Lock> none = LockRules.present(all, ns -> false);
        assertTrue(none.isEmpty());
        Set<String> withNorthstar = Set.of("northstar");
        Map<String, LockRules.Lock> ns = LockRules.present(all, withNorthstar::contains);
        assertEquals(8, ns.size());
        assertFalse(ns.containsKey("twilightforest:twilight_forest"));
        Map<String, LockRules.Lock> tfOnly = LockRules.present(all, Set.of("twilightforest", "botania")::contains);
        assertEquals(1, tfOnly.size());
    }

    @Test
    void ids() {
        assertTrue(LockRules.validId("botania:main/gaia_guardian_kill"));
        assertFalse(LockRules.validId("botania"));
        assertFalse(LockRules.validId("Botania:x"));
        assertFalse(LockRules.validId(null));
    }
}
