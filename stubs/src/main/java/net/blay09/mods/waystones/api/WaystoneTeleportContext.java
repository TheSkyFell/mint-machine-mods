package net.blay09.mods.waystones.api;

import net.minecraft.world.entity.Entity;

/** Stand-in for Waystones 21.1.47's WaystoneTeleportContext (only the methods used). */
public interface WaystoneTeleportContext {
    Entity getEntity();

    Waystone getTargetWaystone();
}
