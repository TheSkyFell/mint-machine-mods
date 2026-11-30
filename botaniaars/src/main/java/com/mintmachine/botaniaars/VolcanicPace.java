package com.mintmachine.botaniaars;

/** The Volcanic Sourcelink's wait after eating an item. Plain Java, so it can be tested without the game. */
public final class VolcanicPace {
    private VolcanicPace() {}

    /**
     * Botania's Endoflame burns an item for burnTime / 2 ticks; the Volcanic Sourcelink gives burnTime / 12 Source for it.
     * So an Endoflame takes 6 ticks per Source the sourcelink would get.
     */
    public static final double ENDOFLAME_TICKS_PER_SOURCE = 6.0;

    /** Ticks to wait after an item worth {@code source} Source, at {@code speed} times an Endoflame (0 or less = no wait). */
    public static long waitTicks(int source, double speed) {
        if (source <= 0 || speed <= 0) return 0;
        return Math.round(source * ENDOFLAME_TICKS_PER_SOURCE / speed);
    }
}
