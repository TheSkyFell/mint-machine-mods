package com.mintmachine.magic;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/mintmachine_magic-common.toml */
public final class MagicConfig {
    private MagicConfig() {}

    static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue VOLCANIC_SPEED;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        VOLCANIC_SPEED = b.comment("How fast an Ars Nouveau Volcanic Sourcelink works through fuel, compared with a Botania Endoflame burning "
                        + "the same fuel. After eating an item it waits (6 ticks per Source the item gave) / this before eating the "
                        + "next, so at 4 it takes a coal every 10 s and a lava bucket every ~2 minutes. Each item is still worth "
                        + "the same (burn time / 12 Source). 0 turns the wait off (Ars's own pace: one item a second).")
                .defineInRange("volcanicSpeedVsEndoflame", 4.0, 0.0, 1000.0);
        SPEC = b.build();
    }

    /** The configured speed, or 4 if the config isn't loaded yet. */
    public static double volcanicSpeed() {
        try {
            return VOLCANIC_SPEED.get();
        } catch (IllegalStateException e) {
            return 4.0;
        }
    }
}
