package com.mintmachine.claimward.mixin;

import com.mintmachine.claimward.Claims;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A taint burst places taint blocks all around it; the ones that would land in a claimed chunk are skipped. */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.taint.spread.TaintSplosion", remap = false)
abstract class TaintSplosionMixin {
    @Redirect(method = "burst", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private static boolean claimward$skipClaims(ServerLevel level, BlockPos pos, BlockState state, int flags) {
        if (Claims.shieldsFromTaint(level, pos)) return false;
        return level.setBlock(pos, state, flags);
    }
}
