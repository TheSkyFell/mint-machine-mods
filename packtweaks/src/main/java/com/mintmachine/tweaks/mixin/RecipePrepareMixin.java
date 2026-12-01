package com.mintmachine.tweaks.mixin;

import java.util.Map;

import com.google.gson.JsonElement;
import com.mintmachine.tweaks.recipe.RecipePass;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The recipes' JSON, just after it's gathered from the datapacks and before the recipe manager (and Almost Unified,
 * KubeJS) see it: the recipe pass runs here. Only the recipe manager's own gathering is touched.
 */
@Mixin(SimpleJsonResourceReloadListener.class)
abstract class RecipePrepareMixin {
    @Inject(method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Ljava/util/Map;",
            at = @At("RETURN"))
    private void mintmachine_tweaks$recipePass(ResourceManager resources, ProfilerFiller profiler,
                                               CallbackInfoReturnable<Map<ResourceLocation, JsonElement>> cir) {
        if ((Object) this instanceof RecipeManager) RecipePass.beforeRead(this, cir.getReturnValue(), resources);
    }
}
