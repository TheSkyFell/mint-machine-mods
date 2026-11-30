package com.mintmachine.botaniaars;

/**
 * The Mycelial Sourcelink's share of each food's Source and its wait after eating one. Plain Java, so it can be tested
 * without the game.
 */
public final class MycelialPace {
    private MycelialPace() {}

    /** Botania Revived 2.0.4's Gourmaryllis: hunger² × 70 mana, then a rest of hunger × 10 ticks, so 7 mana a tick per hunger point. */
    public static final double GOURMARYLLIS_MANA_PER_TICK_PER_HUNGER = 70.0 / 10.0;
    /** The Gourmaryllis counts at most 12 hunger points. */
    public static final int GOURMARYLLIS_MAX_HUNGER = 12;
    /** The pack's mana-to-Source rate (Botania Revived's mana_per_source). */
    public static final double MANA_PER_SOURCE = 9.0;

    /** Source the sourcelink keeps from a food worth {@code source}: that times {@code share}, rounded. */
    public static int paidSource(int source, double share) {
        if (source <= 0 || share <= 0) return 0;
        return (int) Math.min(Integer.MAX_VALUE, Math.round(source * share));
    }

    /**
     * Ticks to wait after keeping {@code paid} Source from a food with {@code hunger} points: as long as a Gourmaryllis
     * takes to make the same power from the same food, divided by {@code speed} (0 or less = no wait).
     */
    public static long waitTicks(int paid, int hunger, double speed) {
        if (paid <= 0 || speed <= 0) return 0;
        int counted = Math.max(1, Math.min(hunger, GOURMARYLLIS_MAX_HUNGER));
        return Math.round(paid * MANA_PER_SOURCE / (GOURMARYLLIS_MANA_PER_TICK_PER_HUNGER * counted * speed));
    }
}
