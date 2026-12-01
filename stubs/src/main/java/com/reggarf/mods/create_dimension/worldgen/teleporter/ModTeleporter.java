package com.reggarf.mods.create_dimension.worldgen.teleporter;

import java.util.Optional;

import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.border.WorldBorder;

/** Stub of Create: Dimension 2.0.0 (only the methods the mods use). */
public class ModTeleporter {
    public ModTeleporter(ServerLevel level) {
        throw new AssertionError("stub");
    }

    public Optional<BlockPos> findClosestPortalPosition(BlockPos pos, boolean isNether, WorldBorder border) {
        throw new AssertionError("stub");
    }

    public Optional<BlockUtil.FoundRectangle> createPortal(BlockPos pos, Direction.Axis axis) {
        throw new AssertionError("stub");
    }
}
