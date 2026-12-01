package com.mintmachine.tweaks.recipe;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.WeakHashMap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.fml.ModList;

/**
 * The game side of the recipe pass. {@link #beforeRead} runs on the recipes' JSON just after it's gathered from the
 * datapacks (before Almost Unified and the game read it): the edit files first, then the {@link #MODULES}.
 * {@link #afterRead} runs when the recipes have been read, for recipes that mods add in code.
 */
public final class RecipePass {
    private RecipePass() {}

    /** The recipe modules, in the order they run. */
    public static final List<RecipeModule> MODULES = new ArrayList<>();

    private static final Map<Object, RecipeEdits.Result> PENDING = Collections.synchronizedMap(new WeakHashMap<>());

    public static void beforeRead(Object manager, Map<ResourceLocation, JsonElement> recipes, ResourceManager resources) {
        long start = System.nanoTime();
        List<RecipeEdits.EditFile> files = loadEditFiles(resources);
        TagFiles tags = new TagFiles(resources);
        RecipeFilter.TAGS = tags::items;
        RecipeEdits.Result result = RecipeEdits.apply(recipes, ResourceLocation::toString, files, RecipePass::modLoaded);
        result.pendingAdds.forEach((id, json) -> recipes.put(ResourceLocation.parse(id), json));
        if (!result.swapsSkipped.isEmpty()) PackTweaks.LOG.info("[Pack Tweaks] swaps left alone (recipe not there): {}", result.swapsSkipped);
        PENDING.put(manager, result);
        int removed = result.removedByFile.values().stream().mapToInt(Integer::intValue).sum();
        int changed = result.changedByFile.values().stream().mapToInt(Integer::intValue).sum();
        PackTweaks.LOG.info("[Pack Tweaks] {} recipe edit file(s): {} recipe(s) removed {}, {} changed {}", files.size(),
                removed, result.removedByFile, changed, result.changedByFile);
        GameRecipeSet set = new GameRecipeSet(recipes, tags);
        for (RecipeModule m : MODULES) {
            long t = System.nanoTime();
            try {
                String line = m.run(set);
                PackTweaks.LOG.info("[Pack Tweaks] {}: {} ({} ms)", m.name(), line, (System.nanoTime() - t) / 1_000_000);
            } catch (Exception e) {
                PackTweaks.LOG.error("[Pack Tweaks] {} failed; its recipe changes are skipped", m.name(), e);
            }
        }
        PackTweaks.LOG.info("[Pack Tweaks] recipe pass took {} ms", (System.nanoTime() - start) / 1_000_000);
    }

    public static void afterRead(RecipeManager manager, HolderLookup.Provider registries) {
        RecipeEdits.Result result = PENDING.remove(manager);
        if (result == null || !result.hasRemovals()) return;
        List<RecipeHolder<?>> keep = new ArrayList<>();
        List<String> gone = new ArrayList<>();
        for (RecipeHolder<?> h : manager.getRecipes()) {
            String id = h.id().toString();
            ResourceLocation typeKey = BuiltInRegistries.RECIPE_TYPE.getKey(h.value().getType());
            String type = typeKey == null ? "" : typeKey.toString();
            if (result.removeAfterReading(id, type, () -> inputs(h), () -> outputs(h, registries))) gone.add(id);
            else keep.add(h);
        }
        if (gone.isEmpty()) return;
        manager.replaceRecipes(keep);
        PackTweaks.LOG.info("[Pack Tweaks] removed {} more recipe(s) once loaded (added in code, or results the JSON pass couldn't read): {}", gone.size(), gone);
    }

    private static Set<String> inputs(RecipeHolder<?> h) {
        Set<String> out = new LinkedHashSet<>();
        try {
            for (Ingredient i : h.value().getIngredients()) {
                for (ItemStack s : i.getItems()) out.add(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
            }
        } catch (RuntimeException ignored) {
            // a recipe that can't list its ingredients yet: no input filter matches it
        }
        return out;
    }

    private static Set<String> outputs(RecipeHolder<?> h, HolderLookup.Provider registries) {
        try {
            ItemStack s = h.value().getResultItem(registries);
            if (s != null && !s.isEmpty()) return Set.of(BuiltInRegistries.ITEM.getKey(s.getItem()).toString());
        } catch (RuntimeException ignored) {
            // a recipe whose result depends on its inputs
        }
        return Set.of();
    }

    static boolean modLoaded(String id) {
        return ModList.get() != null && ModList.get().isLoaded(id);
    }

    static boolean itemExists(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl != null && BuiltInRegistries.ITEM.containsKey(rl);
    }

    private static List<RecipeEdits.EditFile> loadEditFiles(ResourceManager resources) {
        Map<ResourceLocation, Resource> found = new TreeMap<>(resources.listResources(RecipeEdits.FOLDER, rl -> rl.getPath().endsWith(".json")));
        List<RecipeEdits.EditFile> files = new ArrayList<>();
        for (Map.Entry<ResourceLocation, Resource> e : found.entrySet()) {
            String name = e.getKey().getNamespace() + ":" + e.getKey().getPath().substring(RecipeEdits.FOLDER.length() + 1).replace(".json", "");
            try (Reader reader = e.getValue().openAsReader()) {
                files.add(RecipeEdits.parse(name, JsonParser.parseReader(reader).getAsJsonObject()));
            } catch (Exception ex) {
                PackTweaks.LOG.error("[Pack Tweaks] recipe edit file {} skipped: {}", e.getKey(), ex.toString());
            }
        }
        return files;
    }

    /** The JSON map as the modules see it. */
    private static final class GameRecipeSet implements RecipeSet {
        private final Map<ResourceLocation, JsonElement> map;
        private final TagFiles tags;

        GameRecipeSet(Map<ResourceLocation, JsonElement> map, TagFiles tags) {
            this.map = map;
            this.tags = tags;
        }

        public java.util.Set<String> itemTag(String tag) {
            return tags.items(tag);
        }

        public Iterable<Map.Entry<String, JsonObject>> all() {
            List<Map.Entry<String, JsonObject>> list = new ArrayList<>(map.size());
            for (Map.Entry<ResourceLocation, JsonElement> e : map.entrySet()) {
                if (e.getValue().isJsonObject()) list.add(Map.entry(e.getKey().toString(), e.getValue().getAsJsonObject()));
            }
            return list;
        }

        public JsonObject get(String id) {
            ResourceLocation rl = ResourceLocation.tryParse(id);
            JsonElement e = rl == null ? null : map.get(rl);
            return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
        }

        public void add(String id, JsonObject json) {
            map.put(ResourceLocation.parse(id), json);
        }

        public boolean remove(String id) {
            ResourceLocation rl = ResourceLocation.tryParse(id);
            return rl != null && map.remove(rl) != null;
        }

        public boolean itemExists(String id) {
            return RecipePass.itemExists(id);
        }

        public boolean modLoaded(String modId) {
            return RecipePass.modLoaded(modId);
        }

        public boolean conditionsMet(JsonObject json) {
            return Conditions.met(json, RecipePass::modLoaded, RecipePass::itemExists);
        }
    }
}
