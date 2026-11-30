package com.mintmachine.botaniaars;

/**
 * The Vitalic Sourcelink's limit: after a payout (a death, a birth or a baby growing up nearby) it pays nothing until
 * the wait for that payout is over, using the Volcanic's measure (6 ticks per Source ÷ speed). Plain Java, so it can be
 * tested without the game.
 */
public final class VitalicPace {
    private VitalicPace() {}

    /** What one payout gives, and the game time the next one may pay from. */
    public record Payout(int paid, long nextPayout) {}

    public static Payout payout(int source, long nextPayout, long gameTime, double speed) {
        if (source <= 0 || speed <= 0) return new Payout(source, nextPayout);
        if (gameTime < nextPayout) return new Payout(0, nextPayout);
        return new Payout(source, gameTime + VolcanicPace.waitTicks(source, speed));
    }
}
