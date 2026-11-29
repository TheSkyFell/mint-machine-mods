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
class WardPluginTest {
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
        WardPlugin p = new WardPlugin();
        int before = WardPlugin.hookCount();
        p.postApply("x.Target", target(1), "com.mintmachine.claimward.mixin.FibreGrowthMixin", null);
        p.postApply("x.Target", target(0), "com.mintmachine.claimward.mixin.TaintSproutingMixin", null);
        p.postApply("x.Target", target(2), "com.mintmachine.claimward.mixin.TaintBiomeManagerMixin", null);
        assertEquals(before + 3, WardPlugin.hookCount());
        String missing = WardPlugin.missing();
        assertTrue(missing.contains("TaintSproutingMixin (0/1)"), missing);
        assertTrue(!missing.contains("FibreGrowthMixin") && !missing.contains("TaintBiomeManagerMixin"), missing);
        assertEquals(7, WardPlugin.EXPECTED_HOOKS);
    }
}
