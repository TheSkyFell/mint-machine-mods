package com.mintmachine.magic;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * The Hephaestus Forge values (Forbidden &amp; Arcanus's {@code essence_data} component) that other schools' items carry
 * in this pack, read from config/mintmachine_magic/forge_essences.json. Plain Java (Gson only), so it can be tested
 * without the game.
 */
public final class EssenceTable {
    private EssenceTable() {}

    public static final Set<String> TYPES = Set.of("aureal", "souls", "blood", "experience");

    public record Essence(String type, int amount) {
        /** The component's own JSON form, which its codec reads. */
        public JsonObject json() {
            JsonObject o = new JsonObject();
            o.addProperty("type", type);
            o.addProperty("amount", amount);
            return o;
        }
    }

    /** Item id to value, in file order. Entries with an unknown type or an amount below 1 are left out. */
    public static Map<String, Essence> parse(JsonObject file, StringBuilder problems) {
        Map<String, Essence> out = new LinkedHashMap<>();
        JsonObject essences = file.getAsJsonObject("essences");
        if (essences == null) {
            problems.append("no \"essences\" object; ");
            return out;
        }
        for (Map.Entry<String, JsonElement> e : essences.entrySet()) {
            if (!e.getValue().isJsonObject()) {
                problems.append(e.getKey()).append(": not an object; ");
                continue;
            }
            JsonObject o = e.getValue().getAsJsonObject();
            String type = o.has("type") ? o.get("type").getAsString().toLowerCase(java.util.Locale.ROOT) : "";
            int amount = o.has("amount") ? o.get("amount").getAsInt() : 0;
            if (!TYPES.contains(type) || amount < 1) {
                problems.append(e.getKey()).append(": needs a type (aureal, souls, blood, experience) and an amount of 1 or more; ");
                continue;
            }
            out.put(e.getKey(), new Essence(type, amount));
        }
        return out;
    }

    /** The values the pack ships with (the old magic_forge_essences.js, with the Aureal Bottle raised to 120). */
    public static JsonObject defaults() {
        JsonObject file = new JsonObject();
        JsonArray about = new JsonArray();
        for (String line : new String[] {
                "Hephaestus Forge (Forbidden & Arcanus) values for other schools' items. Each item here goes straight into the forge's matching essence slot, and its tooltip shows the value.",
                "Types: aureal, souls, blood, experience. Delete this file to get the pack's values back; changes need a restart, and players and the server need the same file.",
                "Experience: twice the item's experience points, the rate the forge pays for a Bottle o' Enchanting (15 for about 7 points). An Experience Droplet is worth what it bottles into: 15.",
                "Souls: Soulium Dust counts as a Soul (1), like a Lost Soul's drop.",
                "Aureal: the mana or Source that went in, at 500 mana = 55.6 Source = 1 Aureal: Source Gem 9 (500 Source), Mana Pearl 12, Pixie Dust 13, Mana Diamond 20. The Aureal Bottle is 120 (splash 100): at its own 35 it cost 18 times as many Shipping Bin spurs per Aureal as coal through a fuel generator. Drinking one fills the player's own Aureal by the same amount (up to 100).",
                "Astral Sorcery: Stardust 2 (about 0.8 per iron ingot through Create: Astral Sorcery), Illumination Powder 1. Thaumaturge: a Vis Crystal 1, Salis Mundus 3. Enchanted: Whiff of Magic 2.",
                "Blood: Enchanted's Demonic Blood 500 (distilled from Diamond Vapour and a Blaze Rod). Forge rituals ask for 375 to 20,000."}) {
            about.add(line);
        }
        file.add("_about", about);
        JsonObject e = new JsonObject();
        add(e, "ars_nouveau:experience_gem", "experience", 6);
        add(e, "ars_nouveau:greater_experience_gem", "experience", 24);
        add(e, "ars_technica:giant_experience_gem", "experience", 96);
        add(e, "ars_technica:gargantuan_experience_gem", "experience", 384);
        add(e, "mysticalagriculture:experience_droplet", "experience", 15);
        add(e, "create:experience_nugget", "experience", 6);
        add(e, "create:experience_block", "experience", 54);
        add(e, "mysticalagriculture:soulium_dust", "souls", 1);
        add(e, "mysticalagriculture:soulium_block", "souls", 9);
        add(e, "forbidden_arcanus:aureal_bottle", "aureal", 120);
        add(e, "forbidden_arcanus:splash_aureal_bottle", "aureal", 100);
        add(e, "ars_nouveau:source_gem", "aureal", 9);
        add(e, "ars_nouveau:source_gem_block", "aureal", 36);
        add(e, "botania:mana_pearl", "aureal", 12);
        add(e, "botania:pixie_dust", "aureal", 13);
        add(e, "botania:mana_diamond", "aureal", 20);
        add(e, "astralsorcery:stardust", "aureal", 2);
        add(e, "astralsorcery:illumination_powder", "aureal", 1);
        add(e, "enchanted:whiff_of_magic", "aureal", 2);
        add(e, "thaumaturge:essentia_crystal", "aureal", 1);
        add(e, "thaumaturge:salis_mundus", "aureal", 3);
        add(e, "enchanted:demonic_blood", "blood", 500);
        file.add("essences", e);
        return file;
    }

    private static void add(JsonObject o, String id, String type, int amount) {
        o.add(id, new Essence(type, amount).json());
    }

    /** "aureal" → "Aureal", for the tooltip. */
    public static String displayName(String type) {
        return type.isEmpty() ? type : Character.toUpperCase(type.charAt(0)) + type.substring(1).toLowerCase(java.util.Locale.ROOT);
    }
}
