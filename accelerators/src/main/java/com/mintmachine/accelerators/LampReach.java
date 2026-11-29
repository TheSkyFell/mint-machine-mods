package com.mintmachine.accelerators;

/**
 * The reach of Thaumaturge's Lamp of Growth (Thaumaturge 1.1.1, {@code BlockEntityLampGrowth}), kept free of game
 * classes so it can be tested on its own.
 * <p>
 * The lamp works through a 13x13 square of columns around itself. For a column at horizontal offset (dx, dz) it
 * reaches {@code verticalReach(dx² + dz²)} blocks up and down, which makes a ball: a block counts when
 * dx² + dy² + dz² &lt; 36.
 */
final class LampReach {
    private LampReach() {}

    /** The lamp's RADIUS. */
    static final int RADIUS = 6;
    /** The lamp's RANGE_SQR. */
    static final int RANGE_SQR = RADIUS * RADIUS;

    /** Whether a block at this offset from the lamp is within its reach. */
    static boolean covers(int dx, int dy, int dz) {
        return Math.abs(dx) <= RADIUS && Math.abs(dz) <= RADIUS && dx * dx + dy * dy + dz * dz < RANGE_SQR;
    }

    /** The same loop as the lamp's own {@code verticalReach}: how far up and down a column at that distance goes. */
    static int verticalReach(int horizontalSqr) {
        int left = RANGE_SQR - horizontalSqr;
        int reach = -1;
        while ((reach + 1) * (reach + 1) < left && reach < RADIUS) reach++;
        return reach;
    }
}
