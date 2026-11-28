package com.mintmachine.aerofixes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Portable Engine dupe (Simulated #881, #907, #1139). {@code PortableEngineBlockEntity.tick} recalculates its rotation
 * ({@code updateGeneratedRotation}), and when that clashes with the direction of the network it's on, Create breaks the
 * engine and drops it. The same tick then carries on and sets the engine's "lit" state with
 * {@code level.setBlock(pos, getBlockState().setValue(LIT, ...))}, from the state it remembers, which puts the broken
 * engine straight back: one engine dropped, one still standing. Here those {@code setBlock} calls only go ahead while
 * the engine is still there. Used by {@link com.mintmachine.aerofixes.mixin.compat.PortableEngineMixin}.
 */
public final class PortableEngineFix {
    private PortableEngineFix() {}

    public static boolean setBlockIfStillThere(BlockEntity engine, Level level, BlockPos pos, BlockState state, int flags) {
        if (AeroFixesConfig.portableEngine()
                && (engine.isRemoved() || level.getBlockState(pos).getBlock() != state.getBlock())) {
            AeroFixes.LOG.debug("[{}] Kept a broken Portable Engine at {} from being put back", AeroFixes.MOD_ID, pos);
            return false;
        }
        return level.setBlock(pos, state, flags);
    }
}
