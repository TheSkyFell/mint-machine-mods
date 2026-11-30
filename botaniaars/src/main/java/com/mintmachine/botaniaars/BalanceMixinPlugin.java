package com.mintmachine.botaniaars;

import java.util.List;
import java.util.Set;

import net.neoforged.fml.loading.LoadingModList;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** The Volcanic, Mycelial and Vitalic mixins need Ars Nouveau; the Agricarnation and Agronomic mixins need both Botania and Ars Nouveau. */
public final class BalanceMixinPlugin implements IMixinConfigPlugin {
    private static boolean loaded(String modId) {
        LoadingModList list = LoadingModList.get();
        return list != null && list.getModFileById(modId) != null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith("VolcanicSourcelinkMixin") || mixinClassName.endsWith("MycelialSourcelinkMixin")
                || mixinClassName.endsWith("VitalicSourceMixin")) return loaded("ars_nouveau");
        return loaded("botania") && loaded("ars_nouveau");
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
