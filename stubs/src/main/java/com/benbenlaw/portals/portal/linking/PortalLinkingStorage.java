package com.benbenlaw.portals.portal.linking;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/** Stub of BBL Portals 1.2.2 (only the methods the mods use). */
public class PortalLinkingStorage extends SavedData {
    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider provider) {
        throw new AssertionError("stub");
    }

    public GlobalPos getDestination(BlockPos portalFramePos, ResourceKey<Level> dimID) {
        throw new AssertionError("stub");
    }

    public void createLink(BlockPos portalFramePos, ResourceKey<Level> dimID, BlockPos destPortalFramePos, ResourceKey<Level> destDimID) {
        throw new AssertionError("stub");
    }
}
