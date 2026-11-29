package com.mintmachine.claimward.mixin;

import com.mintmachine.claimward.Claims;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Taint fibres spread by picking a nearby block and asking {@code isReachable} whether they may grow onto it or
 * convert it. Blocks in claimed chunks are never reachable, the same as the {@code taint_conversion_immune} tag.
 */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.taint.spread.FibreGrowth", remap = false)
abstract class FibreGrowthMixin {
    @Inject(method = "isReachable", at = @At("HEAD"), cancellable = true)
    private static void claimward$notInClaims(ServerLevel level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (Claims.shieldsFromTaint(level, pos)) cir.setReturnValue(false);
    }
}
