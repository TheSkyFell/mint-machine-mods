package com.mintmachine.claimward.mixin;

import com.mintmachine.claimward.Claims;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tainted animals spread taint (and the tainted biome) where they graze. Not in claimed chunks. */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.taint.entity.TaintGrazeGoal", remap = false)
abstract class TaintGrazeGoalMixin {
    @Inject(method = "infect", at = @At("HEAD"), cancellable = true)
    private void claimward$noGrazingInClaims(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        if (Claims.shieldsFromTaint(level, pos)) ci.cancel();
    }
}
