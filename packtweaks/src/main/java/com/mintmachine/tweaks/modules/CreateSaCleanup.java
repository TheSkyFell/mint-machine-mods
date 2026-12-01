package com.mintmachine.tweaks.modules;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mintmachine.tweaks.recipe.RecipeJson;
import com.mintmachine.tweaks.recipe.RecipeModule;
import com.mintmachine.tweaks.recipe.RecipeSet;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * Create Stuff 'N Additions (and its Create Stuff &amp; Netherite Additions add-on), trimmed to what the pack doesn't
 * already have. Uncraftable (and hidden from JEI by {@link CreateSaHidden}): its own netherite jetpack and exoskeleton when the add-on (create_nj) is installed; its copper and brass armor
 * and tools (VanillaBackport has the copper set, Create: Ironworks the brass set); and jetpacks from any mod other than
 * these two. Recipes that used one of them take the kept equivalent instead (VanillaBackport's copper, Ironworks'
 * brass, the add-on's netherite). Items are matched by name, so exact ids don't need to be known. Was the recipe part
 * of create_sa_cleanup.js.
 */
public final class CreateSaCleanup implements RecipeModule {
    private static final String NAMESPACE = "create_sa";
    private static final List<String> KEEP_JETPACKS_FROM = List.of("create_sa", "create_nj");
    private static final Pattern SA_GEAR = Pattern.compile("^(copper|brass)_(helmet|chestplate|leggings|boots|sword|pickaxe|axe|shovel|hoe)$");
    private static final Map<String, String> REPLACED_BY = Map.of(
            "create_sa:netherite_exoskeleton_chestplate", "create_nj:netherite_exoskeleton_chestplate",
            "create_sa:netherite_jetpack_chestplate", "create_nj:netherite_jetpack_chestplate");
    private static final List<String> ARMOR = List.of("helmet", "chestplate", "leggings", "boots");
    private static final List<String> SKIP_MODS = List.of("astralsorcery", "appliedas");

    public String name() {
        return "Create Stuff 'N Additions clean-up";
    }

    /** The items this hides (CreateSaHidden puts the same ones in c:hidden_from_recipe_viewers for JEI). */
    static List<String> hidden(RecipeSet recipes) {
        return hidden(recipes::modLoaded);
    }

    static List<String> hidden(java.util.function.Predicate<String> modLoaded) {
        List<String> out = new ArrayList<>();
        for (ResourceLocation rl : BuiltInRegistries.ITEM.keySet()) {
            String ns = rl.getNamespace(), path = rl.getPath();
            boolean jetpack = path.contains("jetpack") && !KEEP_JETPACKS_FROM.contains(ns);
            boolean dupeGear = ns.equals(NAMESPACE) && SA_GEAR.matcher(path).matches();
            if (jetpack || dupeGear) out.add(rl.toString());
        }
        for (Map.Entry<String, String> e : REPLACED_BY.entrySet()) {
            if (!out.contains(e.getKey()) && modLoaded.test(e.getValue().substring(0, e.getValue().indexOf(':')))) out.add(e.getKey());
        }
        return out;
    }

    static String equivalentOf(String id) {
        if (REPLACED_BY.containsKey(id)) return REPLACED_BY.get(id);
        Matcher m = Pattern.compile("^create_sa:(copper|brass)_(\\w+)$").matcher(id);
        if (!m.matches()) return null;
        if (m.group(1).equals("copper")) return "minecraft:copper_" + m.group(2);
        return ARMOR.contains(m.group(2)) ? "create_ironworks:brass_armor_" + m.group(2) : "create_ironworks:brass_" + m.group(2);
    }

    public String run(RecipeSet recipes) {
        if (!recipes.modLoaded(NAMESPACE)) return "Create Stuff 'N Additions not installed";
        List<String> hidden = hidden(recipes);
        if (hidden.isEmpty()) return "nothing to hide";
        Map<String, String> swaps = new LinkedHashMap<>();
        for (String id : hidden) {
            String eq = equivalentOf(id);
            if (eq != null && recipes.itemExists(eq)) swaps.put(id, eq);
        }
        List<String> removed = new ArrayList<>(), stillNeeded = new ArrayList<>();
        int changed = 0;
        for (Map.Entry<String, JsonObject> e : recipes.all()) {
            JsonObject j = e.getValue();
            if (RecipeJson.outputs(j).stream().anyMatch(hidden::contains)) {
                removed.add(e.getKey());
                continue;
            }
            String mod = e.getKey().substring(0, e.getKey().indexOf(':'));
            String type = RecipeJson.type(j);
            if (SKIP_MODS.contains(mod) || type.startsWith("astralsorcery:")) continue;
            var inputs = RecipeJson.inputs(j);
            boolean any = false;
            for (Map.Entry<String, String> s : swaps.entrySet()) {
                if (inputs.contains(s.getKey())) any |= RecipeJson.replaceInput(j, s.getKey(), new JsonPrimitive(s.getValue())) > 0;
            }
            if (any) changed++;
            if (RecipeJson.inputs(j).stream().anyMatch(hidden::contains)) stillNeeded.add(e.getKey());
        }
        removed.forEach(recipes::remove);
        return "hid " + hidden.size() + " items " + hidden + ", removed " + removed.size() + " recipes, " + changed
                + " recipes take the kept equivalent" + (stillNeeded.isEmpty() ? "" : "; still using a hidden item: " + stillNeeded);
    }
}
