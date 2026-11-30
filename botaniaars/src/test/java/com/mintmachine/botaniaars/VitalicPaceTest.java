package com.mintmachine.botaniaars;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class VitalicPaceTest {
    @Test
    void aDeathPaysThenStartsAWait() {
        VitalicPace.Payout p = VitalicPace.payout(200, 0, 1_000, 4.0);
        assertEquals(200, p.paid());
        assertEquals(1_300, p.nextPayout()); // 200 Source -> 300 ticks (15 s)
    }

    @Test
    void payoutsDuringTheWaitPayNothing() {
        VitalicPace.Payout p = VitalicPace.payout(600, 1_300, 1_100, 4.0); // a birth during the wait
        assertEquals(0, p.paid());
        assertEquals(1_300, p.nextPayout());
    }

    @Test
    void theWaitEndsOnTime() {
        VitalicPace.Payout p = VitalicPace.payout(600, 1_300, 1_300, 4.0);
        assertEquals(600, p.paid());
        assertEquals(2_200, p.nextPayout()); // 600 Source -> 900 ticks
    }

    @Test
    void zeroSpeedMeansNoLimit() {
        VitalicPace.Payout p = VitalicPace.payout(200, 5_000, 1_000, 0);
        assertEquals(200, p.paid());
        assertEquals(5_000, p.nextPayout());
    }
}
