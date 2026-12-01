package com.mintmachine.magic.twilight;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Whether the Twilight Forest portal hook landed (its injector is optional), counted by {@link MagicMixinPlugin}. */
public final class TwilightHooks {
    private TwilightHooks() {}

    static volatile int found;

    /** A hook that landed is a call from the target's own code into our handler (named mintmachine_magic$...). */
    static int countIn(ClassNode target) {
        int calls = 0;
        for (MethodNode m : target.methods) {
            if (m.name.contains("mintmachine_magic$")) continue;
            for (AbstractInsnNode insn : m.instructions) {
                if (insn instanceof MethodInsnNode call && call.name.contains("mintmachine_magic$")) calls++;
            }
        }
        return calls;
    }

    public static int found() {
        return found;
    }
}
