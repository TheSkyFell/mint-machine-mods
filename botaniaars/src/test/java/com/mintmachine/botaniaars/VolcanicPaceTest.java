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
}
