package com.mintmachine.claimward;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Counts the hooks that actually landed. Every injector here is optional ({@code defaultRequire: 0}), so a Thaumaturge
 * update that renames a method skips that hook instead of stopping the game; this plugin finds out which ones are
 * missing so the log can say so.
 */
public final class WardPlugin implements IMixinConfigPlugin {
    /** Hooks per mixin when every target is found (Thaumaturge 1.1.1). */
    private static final Map<String, Integer> EXPECTED = new TreeMap<>(Map.of(
            "FibreGrowthMixin", 1,
            "TaintSproutingMixin", 1,
            "TaintGrazeGoalMixin", 1,
            "TaintSplosionMixin", 1,
            "TaintBiomeManagerMixin", 2,
            "BlockEntityNodeMixin", 1));
    public static final int EXPECTED_HOOKS = EXPECTED.values().stream().mapToInt(Integer::intValue).sum();
    private static final Map<String, Integer> FOUND = new ConcurrentHashMap<>();

    /** Hooks in place so far. */
    public static int hookCount() {
        return FOUND.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** "Mixin (found/expected)" for every mixin short of its hooks. */
    public static String missing() {
        StringBuilder b = new StringBuilder();
        EXPECTED.forEach((name, want) -> {
            int got = FOUND.getOrDefault(name, 0);
            if (got < want) b.append(b.isEmpty() ? "" : ", ").append(name).append(" (").append(got).append('/').append(want).append(')');
        });
        return b.toString();
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        // A hook that landed is a call from the target's own code into one of our handlers (named claimward$...)
        int calls = 0;
        for (MethodNode m : targetClass.methods) {
            if (m.name.contains("claimward$")) continue;
            for (AbstractInsnNode insn : m.instructions) {
                if (insn instanceof MethodInsnNode call && call.name.contains("claimward$")) calls++;
            }
        }
        FOUND.merge(mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1), calls, Integer::sum);
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
