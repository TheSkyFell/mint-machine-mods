package dev.ryanhcode.sable.sublevel;

import java.util.UUID;

import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import net.minecraft.world.level.Level;

/** Stub of Sable 2.0.6. */
public abstract class SubLevel {
    public Level getLevel() {
        throw new AssertionError("stub");
    }

    public LevelPlot getPlot() {
        throw new AssertionError("stub");
    }

    public Pose3d logicalPose() {
        throw new AssertionError("stub");
    }

    public boolean isRemoved() {
        throw new AssertionError("stub");
    }

    public UUID getUniqueId() {
        throw new AssertionError("stub");
    }
}
