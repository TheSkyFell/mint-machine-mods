package com.mintmachine.tweaks.mixin;

import java.util.Map;

import com.google.gson.JsonElement;
import com.mintmachine.tweaks.recipe.RecipePass;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** After the recipes are read: recipes mods add in code are checked against the edit files' removals. */
@Mixin(value = RecipeManager.class, priority = 1500)
abstract class RecipeApplyMixin {
    @Shadow
    @Final
    private HolderLookup.Provider registries;

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("TAIL"))
    private void mintmachine_tweaks$afterRead(Map<ResourceLocation, JsonElement> json, ResourceManager resources,
                                              ProfilerFiller profiler, CallbackInfo ci) {
        RecipePass.afterRead((RecipeManager) (Object) this, registries);
    }
}
