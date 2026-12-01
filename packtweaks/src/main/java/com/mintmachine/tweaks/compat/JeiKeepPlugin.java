package com.mintmachine.tweaks.compat;

import java.util.ArrayList;
import java.util.List;

import com.mintmachine.tweaks.PackTweaks;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Whole creative tabs are kept out of JEI (the creative_mode_tab tag c:hidden_from_recipe_viewers, from the tag edit
 * file jei_hidden_tabs.json): Chipped, Rechiseled and the like. Their workbenches and chisels are in those tabs too, so
 * they're added back here, to be looked up. Was the RecipeViewerEvents part of jei_hidden_tabs.js.
 */
@JeiPlugin
public final class JeiKeepPlugin implements IModPlugin {
    static final List<String> KEEP_IN_JEI = List.of(
            "chipped:botanist_workbench", "chipped:glassblower", "chipped:carpenters_table", "chipped:loom_table",
            "chipped:mason_table", "chipped:alchemy_bench", "chipped:tinkering_table",
            "rechiseled:chisel", "rechiseledcreate:mechanical_chisel", "rechiseledae:chiseling_pattern_encoder");

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "keep_in_jei");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        List<ItemStack> stacks = new ArrayList<>();
        for (String id : KEEP_IN_JEI) {
            ResourceLocation rl = ResourceLocation.tryParse(id);
            if (rl != null && BuiltInRegistries.ITEM.containsKey(rl)) stacks.add(new ItemStack(BuiltInRegistries.ITEM.get(rl)));
        }
        if (stacks.isEmpty()) return;
        runtime.getIngredientManager().addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, stacks);
        PackTweaks.LOG.info("[Pack Tweaks] {} workbenches and chisels from hidden creative tabs added back to JEI", stacks.size());
    }
}
