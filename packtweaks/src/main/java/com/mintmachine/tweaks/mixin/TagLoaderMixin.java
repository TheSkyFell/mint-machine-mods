package com.mintmachine.tweaks.mixin;

import java.util.List;
import java.util.Map;

import com.mintmachine.tweaks.tags.TagPass;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Each registry's tag files, just gathered and not yet built: the tag edits are added here. */
@Mixin(TagLoader.class)
abstract class TagLoaderMixin {
    @Shadow
    @Final
    private String directory;

    @Inject(method = "load(Lnet/minecraft/server/packs/resources/ResourceManager;)Ljava/util/Map;", at = @At("RETURN"), cancellable = true)
    private void mintmachine_tweaks$tagEdits(ResourceManager resources,
                                             CallbackInfoReturnable<Map<ResourceLocation, List<TagLoader.EntryWithSource>>> cir) {
        Map<ResourceLocation, List<TagLoader.EntryWithSource>> changed = TagPass.afterLoad(directory, resources, cir.getReturnValue());
        if (changed != null) cir.setReturnValue(changed);
    }
}
