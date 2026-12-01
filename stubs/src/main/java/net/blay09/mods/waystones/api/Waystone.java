package net.blay09.mods.waystones.api;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Stand-in for Waystones 21.1.47's Waystone (only the methods used). */
public interface Waystone {
    ResourceKey<Level> getDimension();
}
