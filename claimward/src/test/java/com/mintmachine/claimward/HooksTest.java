package com.mintmachine.claimward;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The hook counter: a hook that landed is a call from the target's own code into a claimward$ handler. */
class HooksTest {
    private static ClassNode target(int callsFromTarget) {
        ClassNode c = new ClassNode();
        c.name = "x/Target";
        MethodNode own = new MethodNode(Opcodes.ACC_STATIC, "isReachable", "()Z", null, null);
        for (int i = 0; i < callsFromTarget; i++) {
            own.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "x/Target", "handler$zza000$claimward$notInClaims", "()V", false));
        }
        own.instructions.add(new InsnNode(Opcodes.ICONST_1));
        c.methods.add(own);
        // the merged handler itself, which calls into Claims: not a hook
        MethodNode handler = new MethodNode(Opcodes.ACC_STATIC, "handler$zza000$claimward$notInClaims", "()V", null, null);
        handler.instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "com/mintmachine/claimward/Claims", "claimward$fake", "()Z", false));
        c.methods.add(handler);
        return c;
    }

    @Test
    void countsHooksAndNamesTheMissingOnes() {
        int before = Hooks.count();
        Hooks.record("com.mintmachine.claimward.mixin.FibreGrowthMixin", Hooks.countIn(target(1)));
        Hooks.record("com.mintmachine.claimward.mixin.TaintSproutingMixin", Hooks.countIn(target(0)));
        Hooks.record("com.mintmachine.claimward.mixin.TaintBiomeManagerMixin", Hooks.countIn(target(2)));
        assertEquals(before + 3, Hooks.count());
        String missing = Hooks.missing();
        assertTrue(missing.contains("TaintSproutingMixin (0/1)"), missing);
        assertTrue(!missing.contains("FibreGrowthMixin") && !missing.contains("TaintBiomeManagerMixin"), missing);
        assertEquals(7, Hooks.EXPECTED_HOOKS);
    }
}
