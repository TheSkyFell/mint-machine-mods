package com.mintmachine.botaniaars;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/botania_ars_balance-common.toml */
public final class BalanceConfig {
    private BalanceConfig() {}

    static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue AGRICARNATION_SOURCE;
    public static final ModConfigSpec.DoubleValue VOLCANIC_SPEED;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        AGRICARNATION_SOURCE = b.comment("Whether growth a Botania Agricarnation causes earns Ars Nouveau Agronomic Sourcelink Source. Off by "
                        + "default: the flower pays 5 mana for a growth chance worth 20 Source, so with Botania Revived's mana-to-Source "
                        + "link it turns mana into several times more mana. Crops still grow either way. (Botany Pots: Growth "
                        + "Accelerators has its own setting for pots.)")
                .define("agricarnationGivesSource", false);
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
