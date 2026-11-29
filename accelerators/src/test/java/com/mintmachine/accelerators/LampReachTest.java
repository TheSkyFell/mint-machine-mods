package com.mintmachine.accelerators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class LampReachTest {
    /** Every offset the lamp itself visits: 13x13 columns, each from +reach down to -reach. */
    private static Set<String> lampCells() {
        Set<String> cells = new HashSet<>();
        for (int column = 0; column < 13 * 13; column++) {
            int dx = column / 13 - 6, dz = column % 13 - 6;
            int reach = LampReach.verticalReach(dx * dx + dz * dz);
            for (int dy = reach; dy >= -reach; dy--) cells.add(dx + "," + dy + "," + dz);
        }
        return cells;
    }

    @Test
    void coversExactlyWhatTheLampVisits() {
        Set<String> cells = lampCells();
        int count = 0;
        for (int dx = -9; dx <= 9; dx++) {
            for (int dy = -9; dy <= 9; dy++) {
                for (int dz = -9; dz <= 9; dz++) {
                    boolean expected = cells.contains(dx + "," + dy + "," + dz);
                    assertEquals(expected, LampReach.covers(dx, dy, dz), dx + "," + dy + "," + dz);
                    if (expected) count++;
                }
            }
        }
        assertEquals(cells.size(), count);
    }

    @Test
    void reachShape() {
        assertEquals(5, LampReach.verticalReach(0));   // straight above and below: 5 blocks
        assertEquals(-1, LampReach.verticalReach(36)); // a column 6 out reaches nothing
        assertTrue(LampReach.covers(5, 0, 0));
        assertTrue(LampReach.covers(0, -5, 0));
        assertTrue(LampReach.covers(3, 3, 3));         // 27 < 36
        assertFalse(LampReach.covers(6, 0, 0));        // 36 is not < 36
        assertFalse(LampReach.covers(4, 4, 2));        // 36
        assertFalse(LampReach.covers(0, 6, 0));
    }
}
