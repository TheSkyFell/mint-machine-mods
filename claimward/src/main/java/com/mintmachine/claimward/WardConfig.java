package com.mintmachine.claimward;

import net.neoforged.neoforge.common.ModConfigSpec;

/** claimward-server.toml. Both protections default to on. */
public final class WardConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue TAINT;
    private static final ModConfigSpec.BooleanValue HUNGRY_NODES;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        TAINT = b.comment("Taint can't grow into claimed chunks, convert their blocks, plant seeds there or turn their biome.")
                .define("protectFromTaint", true);
        HUNGRY_NODES = b.comment("Hungry nodes can't eat blocks in claimed chunks (they can still pull and hurt).")
                .define("protectFromHungryNodes", true);
        SPEC = b.build();
    }

    private WardConfig() {}

    // Before the server config is loaded (very early, or outside a game) both count as on
    public static boolean taint() {
        return !SPEC.isLoaded() || TAINT.get();
    }

    public static boolean hungryNodes() {
        return !SPEC.isLoaded() || HUNGRY_NODES.get();
    }
}
