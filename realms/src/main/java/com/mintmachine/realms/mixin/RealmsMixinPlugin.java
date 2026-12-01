package com.mintmachine.realms.mixin;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.neoforged.fml.loading.LoadingModList;

/** The rocket hook only with Northstar installed; counts whether it landed (its injector is optional). */
public final class RealmsMixinPlugin implements IMixinConfigPlugin {
    static volatile int rocketHooks;

    static boolean loaded(String modId) {
        LoadingModList list = LoadingModList.get();
        return list != null && list.getModFileById(modId) != null;
    }

    /** Calls from Northstar's code into our handler (named mintmachine_realms$...) after the mixin applied. */
    public static int rocketHooks() {
        return rocketHooks;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith("RocketLaunchMixin")) return loaded("northstar");
        return true;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (!mixinClassName.endsWith("RocketLaunchMixin")) return;
        int calls = 0;
        for (MethodNode m : targetClass.methods) {
            if (m.name.contains("mintmachine_realms$")) continue;
            for (AbstractInsnNode insn : m.instructions) {
                if (insn instanceof MethodInsnNode call && call.name.contains("mintmachine_realms$")) calls++;
            }
        }
        rocketHooks += calls;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
