package com.mintmachine.botaniaars;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/botania_ars_balance-common.toml */
public final class BalanceConfig {
    private BalanceConfig() {}

    static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue AGRICARNATION_SOURCE;
    public static final ModConfigSpec.DoubleValue VOLCANIC_SPEED;
    public static final ModConfigSpec.DoubleValue MYCELIAL_SHARE;
    public static final ModConfigSpec.DoubleValue MYCELIAL_SPEED;
    public static final ModConfigSpec.DoubleValue VITALIC_SPEED;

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
        MYCELIAL_SHARE = b.comment("Share of each food's Source an Ars Nouveau Mycelial Sourcelink keeps (Ars gives 11 x hunger + 60 x "
                        + "saturation). At 0.5 it gets about what a Botania Gourmaryllis makes from steak or bread. 1 = Ars's own amount.")
                .defineInRange("mycelialSourceShare", 0.5, 0.0, 10.0);
        MYCELIAL_SPEED = b.comment("How fast an Ars Nouveau Mycelial Sourcelink works through food, compared with a Botania Gourmaryllis "
                        + "eating the same food. After each food it waits as long as a Gourmaryllis would take to make the same "
                        + "power (7 mana a tick per hunger point, up to 12), divided by this; the waits add up across stacks and "
                        + "pedestals. 0 turns the wait off (Ars's own pace: one food every 2 s from every stack and pedestal).")
                .defineInRange("mycelialSpeedVsGourmaryllis", 1.0, 0.0, 1000.0);
        VITALIC_SPEED = b.comment("Limit on an Ars Nouveau Vitalic Sourcelink (200 Source per nearby death, 600 per birth, 10 per baby it "
                        + "helps grow). After a payout it pays nothing for (6 ticks per Source paid) / this, the same measure as the "
                        + "Volcanic: at 4 a death is followed by 15 s of nothing, so one sourcelink earns at most ~800 Source a "
                        + "minute. 0 turns the limit off.")
                .defineInRange("vitalicSpeedVsEndoflame", 4.0, 0.0, 1000.0);
        SPEC = b.build();
    }

    /** The configured speed, or 4 if the config isn't loaded yet. */
    public static double volcanicSpeed() {
        return read(VOLCANIC_SPEED, 4.0);
    }

    /** The Mycelial's share of each food's Source, or 0.5 if the config isn't loaded yet. */
    public static double mycelialSourceShare() {
        return read(MYCELIAL_SHARE, 0.5);
    }

    /** The Mycelial's speed against a Gourmaryllis, or 1 if the config isn't loaded yet. */
    public static double mycelialSpeed() {
        return read(MYCELIAL_SPEED, 1.0);
    }

    /** The Vitalic's limit against an Endoflame, or 4 if the config isn't loaded yet. */
    public static double vitalicSpeed() {
        return read(VITALIC_SPEED, 4.0);
    }

    private static double read(ModConfigSpec.DoubleValue value, double fallback) {
        try {
            return value.get();
        } catch (IllegalStateException e) {
            return fallback;
        }
    }
}
