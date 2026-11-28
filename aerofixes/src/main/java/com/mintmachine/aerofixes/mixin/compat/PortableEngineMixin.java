package com.mintmachine.aerofixes.mixin.compat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mintmachine.aerofixes.PortableEngineFix;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Simulated 1.3.3: the Portable Engine's tick no longer puts itself back after Create broke it for a direction clash.
 * See {@link PortableEngineFix}.
 */
@Mixin(targets = "dev.simulated_team.simulated.content.blocks.portable_engine.PortableEngineBlockEntity", remap = false)
public abstract class PortableEngineMixin {
    @Redirect(method = "tick", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean mintmachine_aerofixes$onlyIfStillThere(Level level, BlockPos pos, BlockState state, int flags) {
        return PortableEngineFix.setBlockIfStillThere((BlockEntity) (Object) this, level, pos, state, flags);
    }
}
