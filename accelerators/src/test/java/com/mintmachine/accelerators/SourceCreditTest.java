package com.mintmachine.accelerators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SourceCreditTest {
    private static final double REQ = 1200;

    /** Runs checks of the given growth deltas and returns the units paid in total. */
    private static int run(double[] grownPerCheck, double[] flowerTicksPerCheck, int units) {
        double credit = 0;
        int paid = 0;
        for (int i = 0; i < grownPerCheck.length; i++) {
            double[] r = SourceCredit.add(credit, grownPerCheck[i] - flowerTicksPerCheck[i], REQ, units);
            paid += (int) r[0];
            credit = r[1];
        }
        return paid;
    }

    @Test
    void aFullCropOfOwnGrowthPaysAllSevenStages() {
        double[] grown = new double[6];
        java.util.Arrays.fill(grown, 200);
        assertEquals(7, run(grown, new double[6], 7));
    }

    @Test
    void growthPaidByAgricarnationsEarnsNothing() {
        // Own growth 200 a check plus 50 from one Agricarnation: 6 checks = 1,200 own ticks, 300 flower ticks
        double[] grown = new double[6];
        double[] flower = new double[6];
        java.util.Arrays.fill(grown, 250);
        java.util.Arrays.fill(flower, 50);
        assertEquals(7, run(grown, flower, 7)); // the same as without the flower
    }

    @Test
    void creditCarriesAcrossChecks() {
        double[] r = SourceCredit.add(0, 100, REQ, 7);   // 100/1200 * 7 = 0.58 of a stage
        assertEquals(0, (int) r[0]);
        double[] r2 = SourceCredit.add(r[1], 100, REQ, 7); // 1.17 stages
        assertEquals(1, (int) r2[0]);
        assertEquals(1.0 / 6, r2[1], 1e-9);
    }

    @Test
    void harvestCountsAsGrowingToFullFirst() {
        assertEquals(300, SourceCredit.grown(1000, 100, REQ), 1e-9);
        assertEquals(150, SourceCredit.grown(100, 250, REQ), 1e-9);
    }

    @Test
    void aSaplingPaysOneTreePerFullGrowth() {
        double[] grown = {600, 600, 600};
        assertEquals(1, run(grown, new double[3], 1));
    }

    @Test
    void flowerShareOfTheBoost() {
        // +25% accelerator and +50% from two flowers: the flowers paid two thirds of the boost
        assertEquals(100, SourceCredit.agricarnationTicks(150, 0.5, 0.75), 1e-9);
        assertEquals(0, SourceCredit.agricarnationTicks(150, 0, 0.75), 1e-9);
        assertEquals(150, SourceCredit.agricarnationTicks(150, 0.75, 0.75), 1e-9);
    }
}
