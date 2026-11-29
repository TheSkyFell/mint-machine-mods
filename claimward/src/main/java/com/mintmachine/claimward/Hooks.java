package com.mintmachine.claimward;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Counts the hooks that actually landed. Every injector is optional ({@code defaultRequire: 0}), so a Thaumaturge
 * update that renames a method skips that hook instead of stopping the game; this finds out which ones are missing
 * so the log can say so. Filled in by {@link WardPlugin} as each mixin is applied.
 */
public final class Hooks {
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

    private Hooks() {}

    /** A hook that landed is a call from the target's own code into one of our handlers (named claimward$...). */
    public static int countIn(ClassNode target) {
        int calls = 0;
        for (MethodNode m : target.methods) {
            if (m.name.contains("claimward$")) continue;
            for (AbstractInsnNode insn : m.instructions) {
                if (insn instanceof MethodInsnNode call && call.name.contains("claimward$")) calls++;
            }
        }
        return calls;
    }

    public static void record(String mixinClassName, int hooks) {
        FOUND.merge(mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1), hooks, Integer::sum);
    }

    /** Hooks in place so far. */
    public static int count() {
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
}
