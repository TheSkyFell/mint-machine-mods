package com.mintmachine.accelerators;

/** Marks growth an Agricarnation is causing right now, on the thread doing it (set by AgricarnationMixin). */
public final class AgricarnationGrowth {
    private AgricarnationGrowth() {}

    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    public static void begin() {
        ACTIVE.set(Boolean.TRUE);
    }

    public static void end() {
        ACTIVE.set(Boolean.FALSE);
    }

    /** True while an Agricarnation is growing a plant and the config says that growth earns no Source. */
    public static boolean blocksSource() {
        if (!ACTIVE.get()) return false;
        try {
            return !AcceleratorConfig.AGRICARNATION_SOURCE.get();
        } catch (IllegalStateException e) { // config not loaded yet
            return true;
        }
    }
}
