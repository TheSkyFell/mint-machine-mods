package com.mintmachine.claimward.mixin;

import com.mintmachine.claimward.Claims;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Taint seeds, taintacles and bursts repaint biome columns as Tainted Lands. Claimed chunks keep their biome. */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.taint.ecology.TaintBiomeManager", remap = false)
abstract class TaintBiomeManagerMixin {
    @Inject(method = {"taintColumn", "trySpreadColumn"}, at = @At("HEAD"), cancellable = true)
    private static void claimward$keepBiome(ServerLevel level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (Claims.shieldsFromTaint(level, pos)) cir.setReturnValue(false);
    }
}
