package com.mintmachine.realms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

/** The portal a trip comes out of: its level, lower corner, axis and portal block. */
public record Destination(ServerLevel level, BlockPos corner, Direction.Axis axis, Block portal) {}
