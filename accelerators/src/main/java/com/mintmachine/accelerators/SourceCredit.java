package com.mintmachine.accelerators;

/**
 * Turns a pot's growth into Agronomic Sourcelink Source, leaving out growth an Agricarnation paid for. Plain Java, so
 * it can be tested without the game.
 * <p>
 * Credit is kept in whole crops' worth of units (7 stages for a crop, 1 tree for a sapling), carried between checks,
 * so a pot grown partly by Agricarnations earns Source only for the rest of its growth.
 */
final class SourceCredit {
    private SourceCredit() {}

    /** Growth since the last check. A harvest in between (growth went down) counts as growing to full first. */
    static double grown(double before, double now, double required) {
        return now >= before ? now - before : Math.max(0, required - before) + now;
    }

    /** Ticks of this check's boost that the Agricarnations' share paid for. */
    static double agricarnationTicks(double boostTicks, double flowerShare, double totalBonus) {
        if (boostTicks <= 0 || flowerShare <= 0 || totalBonus <= 0) return 0;
        return boostTicks * Math.min(1, flowerShare / totalBonus);
    }

    /**
     * Adds eligible growth to the carried credit. Returns {whole units to pay now, credit carried to next time}.
     *
     * @param unitsPerCrop units a full growth earns (stages for a crop, 1 for a sapling)
     */
    static double[] add(double credit, double eligibleGrowth, double required, int unitsPerCrop) {
        if (required <= 0) return new double[] {0, credit};
        double c = credit + Math.max(0, eligibleGrowth) * unitsPerCrop / required;
        int units = (int) Math.floor(c + 1e-9);
        return new double[] {units, Math.max(0, c - units)};
    }
}
