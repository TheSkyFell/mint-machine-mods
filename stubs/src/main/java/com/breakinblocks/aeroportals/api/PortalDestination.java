package com.breakinblocks.aeroportals.api;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Stub of AeroPortals 1.3.6 (a record there; only the factory the mods use). */
public final class PortalDestination {
    private PortalDestination() {}

    public static PortalDestination of(ServerLevel level, Vec3 subWorldPos, boolean validateLanding, String label) {
        throw new AssertionError("stub");
    }
}
