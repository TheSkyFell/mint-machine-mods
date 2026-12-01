package com.mintmachine.tweaks.modules;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import com.mintmachine.tweaks.tags.TagPass;

/**
 * Hides from JEI the Create Stuff 'N Additions items {@link CreateSaCleanup} makes uncraftable, by adding them to the
 * item tag c:hidden_from_recipe_viewers while the tags load. Was the JEI part of create_sa_cleanup.js.
 */
public final class CreateSaHidden implements TagPass.TagModule {
    public String name() {
        return "Create Stuff 'N Additions hidden from JEI";
    }

    public String registry() {
        return "minecraft:item";
    }

    public Map<String, List<String>> tags(Set<String> entries, Predicate<String> modLoaded) {
        if (!modLoaded.test("create_sa")) return Map.of();
        List<String> hidden = CreateSaCleanup.hidden(modLoaded).stream().filter(entries::contains).toList();
        return hidden.isEmpty() ? Map.of() : Map.of("c:hidden_from_recipe_viewers", hidden);
    }
}
