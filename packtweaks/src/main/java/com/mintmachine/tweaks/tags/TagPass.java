package com.mintmachine.tweaks.tags;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.google.gson.JsonParser;
import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader;
import net.neoforged.fml.ModList;

/**
 * The game side of the tag edits: runs as each registry's tag files have been gathered and before the tags are built,
 * so everything that reads tags (Almost Unified, recipes, JEI) sees the additions. Edit files ({@link TagEdits}) first,
 * then the Java {@link #MODULES}.
 */
public final class TagPass {
    private TagPass() {}

    /** A tag addition worked out in Java (from the registry's contents) rather than listed in a file. */
    public interface TagModule {
        String name();

        /** The registry whose tags this adds to, like minecraft:item. */
        String registry();

        /** Tag id to the entries to add, from every id in the registry. */
        Map<String, List<String>> tags(Set<String> entries, Predicate<String> modLoaded);
    }

    public static final List<TagModule> MODULES = new ArrayList<>();

    private static final Map<ResourceManager, List<TagEdits.EditFile>> FILES = Collections.synchronizedMap(new WeakHashMap<>());

    /** Returns the map with the additions, or null if this registry has none. */
    public static Map<ResourceLocation, List<TagLoader.EntryWithSource>> afterLoad(String directory, ResourceManager resources,
                                                                               Map<ResourceLocation, List<TagLoader.EntryWithSource>> loaded) {
        List<TagEdits.EditFile> files = FILES.computeIfAbsent(resources, TagPass::loadFiles);
        Map<String, Map<String, List<String>>> bySource = new LinkedHashMap<>();
        Set<String> entries = null;
        Predicate<String> modLoaded = id -> ModList.get() != null && ModList.get().isLoaded(id);
        for (TagEdits.EditFile f : files) {
            if (!directory.equals(dirOf(f.registry()))) continue;
            if (entries == null) entries = entriesOf(f.registry());
            if (entries == null) break;
            bySource.put(f.name(), TagEdits.resolve(f, entries, modLoaded));
        }
        for (TagModule m : MODULES) {
            if (!directory.equals(dirOf(m.registry()))) continue;
            Set<String> e = entries != null ? entries : entriesOf(m.registry());
            if (e == null) continue;
            entries = e;
            try {
                bySource.put(m.name(), m.tags(e, modLoaded));
            } catch (Exception ex) {
                PackTweaks.LOG.error("[Pack Tweaks] tag module {} failed; its tags are skipped", m.name(), ex);
            }
        }
        if (bySource.isEmpty()) return null;
        Map<ResourceLocation, List<TagLoader.EntryWithSource>> out = new HashMap<>(loaded);
        for (Map.Entry<String, Map<String, List<String>>> src : bySource.entrySet()) {
            String source = PackTweaks.MOD_ID + ":" + src.getKey();
            int count = 0;
            for (Map.Entry<String, List<String>> t : src.getValue().entrySet()) {
                ResourceLocation tag = ResourceLocation.tryParse(t.getKey());
                if (tag == null) continue;
                List<TagLoader.EntryWithSource> list = new ArrayList<>(out.getOrDefault(tag, List.of()));
                for (String id : t.getValue()) {
                    ResourceLocation rl = ResourceLocation.tryParse(id);
                    if (rl == null) continue;
                    list.add(new TagLoader.EntryWithSource(TagEntry.optionalElement(rl), source));
                    count++;
                }
                out.put(tag, list);
            }
            PackTweaks.LOG.info("[Pack Tweaks] {} ({}): {} tag(s), {} entries: {}", src.getKey(), directory, src.getValue().size(), count,
                    src.getValue().entrySet().stream().map(e -> e.getKey() + " " + e.getValue()).collect(Collectors.joining("; ")));
        }
        return out;
    }

    private static String dirOf(String registry) {
        ResourceLocation rl = ResourceLocation.tryParse(registry);
        return rl == null ? "" : Registries.tagsDirPath(ResourceKey.createRegistryKey(rl));
    }

    private static Set<String> entriesOf(String registry) {
        ResourceLocation rl = ResourceLocation.tryParse(registry);
        Registry<?> reg = rl == null ? null : BuiltInRegistries.REGISTRY.get(rl);
        if (reg == null) return null;
        Set<String> out = new TreeSet<>();
        for (ResourceLocation key : reg.keySet()) out.add(key.toString());
        return out;
    }

    private static List<TagEdits.EditFile> loadFiles(ResourceManager resources) {
        Map<ResourceLocation, Resource> found = new TreeMap<>(resources.listResources(TagEdits.FOLDER, rl -> rl.getPath().endsWith(".json")));
        List<TagEdits.EditFile> files = new ArrayList<>();
        for (Map.Entry<ResourceLocation, Resource> e : found.entrySet()) {
            String name = e.getKey().getNamespace() + ":" + e.getKey().getPath().substring(TagEdits.FOLDER.length() + 1).replace(".json", "");
            try (Reader reader = e.getValue().openAsReader()) {
                files.add(TagEdits.parse(name, JsonParser.parseReader(reader).getAsJsonObject()));
            } catch (Exception ex) {
                PackTweaks.LOG.error("[Pack Tweaks] tag edit file {} skipped: {}", e.getKey(), ex.toString());
            }
        }
        return files;
    }
}
