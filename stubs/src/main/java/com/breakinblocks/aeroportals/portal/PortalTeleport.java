package com.breakinblocks.aeroportals.portal;

import com.breakinblocks.aeroportals.api.PortalDestination;

import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.server.level.ServerLevel;

/** Stub of AeroPortals 1.3.6 (only the methods the mods use). */
public final class PortalTeleport {
    private PortalTeleport() {}

    /** Moves the ship and everyone on it; false if it didn't go (landing blocked, ...). */
    public static boolean dispatchResult(ServerLevel srcLevel, ServerSubLevel sub, PortalDestination destination) {
        throw new AssertionError("stub");
    }
}
