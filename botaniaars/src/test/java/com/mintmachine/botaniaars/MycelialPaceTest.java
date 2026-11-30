package com.mintmachine.botaniaars;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MycelialPaceTest {
    @Test
    void halvesEachFood() {
        assertEquals(428, MycelialPace.paidSource(856, 0.5)); // steak: 11 x 8 + 60 x 12.8
        assertEquals(125, MycelialPace.paidSource(249, 0.5)); // carrot
        assertEquals(208, MycelialPace.paidSource(415, 0.5)); // bread
        assertEquals(856, MycelialPace.paidSource(856, 1.0)); // share 1 = Ars's own amount
        assertEquals(0, MycelialPace.paidSource(856, 0));
        assertEquals(0, MycelialPace.paidSource(0, 0.5));
    }

    @Test
    void waitsAsLongAsAGourmaryllisMakingTheSamePower() {
        // steak: 428 Source = 3,852 mana; a Gourmaryllis makes 56 mana a tick on steak
        assertEquals(69, MycelialPace.waitTicks(428, 8, 1.0));
        assertEquals(54, MycelialPace.waitTicks(125, 3, 1.0)); // carrot: 1,125 mana at 21 a tick
        assertEquals(53, MycelialPace.waitTicks(208, 5, 1.0)); // bread: 1,872 mana at 35 a tick
        assertEquals(34, MycelialPace.waitTicks(428, 8, 2.0)); // twice as fast
    }

    @Test
    void hungerIsCountedLikeTheGourmaryllis() {
        assertEquals(MycelialPace.waitTicks(500, 12, 1.0), MycelialPace.waitTicks(500, 20, 1.0)); // capped at 12
        assertEquals(MycelialPace.waitTicks(10, 1, 1.0), MycelialPace.waitTicks(10, 0, 1.0));     // at least 1
    }

    @Test
    void zeroSpeedOrNothingKeptMeansNoWait() {
        assertEquals(0, MycelialPace.waitTicks(428, 8, 0));
        assertEquals(0, MycelialPace.waitTicks(0, 8, 1.0));
    }
}
