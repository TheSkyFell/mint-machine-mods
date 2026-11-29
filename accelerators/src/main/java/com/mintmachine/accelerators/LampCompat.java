package com.mintmachine.accelerators;

import java.lang.reflect.Field;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Thaumaturge's Lamp of Growth. Thaumaturge isn't on the compile path, so the lamp is reached by reflection: its
 * block entity class and its private {@code charges} count (each Herba essentia the lamp takes in gives 20 charges,
 * and the lamp spends one for every plant it grows in the world).
 */
final class LampCompat {
    private LampCompat() {}

    static final String CLASS = "com.leclowndu93150.thaumaturge.content.device.BlockEntityLampGrowth";

    private static Class<?> lampClass;
    private static Field charges;

    /** Finds the lamp's class and its charge count. False when Thaumaturge is missing or the lamp has changed. */
    static boolean init() {
        lampClass = null;
        charges = null;
        try {
            Class<?> c = Class.forName(CLASS, false, LampCompat.class.getClassLoader());
            Field f = c.getDeclaredField("charges");
            if (f.getType() != int.class) return false;
            f.setAccessible(true);
            lampClass = c;
            charges = f;
            return true;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return false;
        }
    }

    static boolean isLamp(BlockEntity be) {
        return lampClass != null && lampClass.isInstance(be);
    }

    /**
     * Whether the lamp reaches pos and is lit the way the lamp itself decides (no redstone signal, charges left),
     * with enough charges to pay. The lamp keeps no charges while it is out (it marks that as -1).
     */
    static boolean canHelp(BlockEntity be, BlockPos pos, int cost) {
        Level level = be.getLevel();
        if (level == null || be.isRemoved()) return false;
        BlockPos lamp = be.getBlockPos();
        if (!LampReach.covers(pos.getX() - lamp.getX(), pos.getY() - lamp.getY(), pos.getZ() - lamp.getZ())) return false;
        if (level.hasNeighborSignal(lamp)) return false;
        int left = chargesOf(be);
        return left > 0 && left >= cost;
    }

    static void pay(BlockEntity be, int cost) {
        if (cost <= 0) return;
        try {
            charges.setInt(be, chargesOf(be) - cost);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        be.setChanged();
    }

    private static int chargesOf(BlockEntity be) {
        try {
            return charges.getInt(be);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
