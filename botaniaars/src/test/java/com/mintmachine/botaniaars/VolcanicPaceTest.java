package com.mintmachine.botaniaars;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class VolcanicPaceTest {
    @Test
    void matchesAnEndoflameAtSpeedOne() {
        // Coal: 1,600 burn ticks -> 133 Source; an Endoflame burns it for 800 ticks
        assertEquals(798, VolcanicPace.waitTicks(133, 1.0));
    }

    @Test
    void defaultFourTimesAnEndoflame() {
        assertEquals(200, VolcanicPace.waitTicks(133, 4.0));    // coal: 10 s
        assertEquals(2499, VolcanicPace.waitTicks(1666, 4.0));  // lava bucket: ~2 min
        assertEquals(3000, VolcanicPace.waitTicks(2000, 4.0));  // Fire Essence: 2.5 min
    }

    @Test
    void zeroSpeedOrNothingEatenMeansNoWait() {
        assertEquals(0, VolcanicPace.waitTicks(133, 0));
        assertEquals(0, VolcanicPace.waitTicks(0, 4.0));
    }

    @Test
    void severalItemsInOneTickAddUp() {
        long now = 1_000;
        long next = VolcanicPace.nextIntake(0, now, 200);   // first coal: an old saved time counts as now
        assertEquals(1_200, next);
        next = VolcanicPace.nextIntake(next, now, 200);     // a second coal from a pedestal, same tick
        assertEquals(1_400, next);
        next = VolcanicPace.nextIntake(next, now, 2499);    // and a lava bucket
        assertEquals(3_899, next);
    }

    @Test
    void aWaitThatIsOverStartsFromNow() {
        assertEquals(5_200, VolcanicPace.nextIntake(4_000, 5_000, 200));
    }
}
