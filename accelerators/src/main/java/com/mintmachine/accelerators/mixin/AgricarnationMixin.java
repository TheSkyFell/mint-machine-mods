package com.mintmachine.accelerators.mixin;

import com.mintmachine.accelerators.AgricarnationGrowth;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Botania Revived's Agricarnation grows plants by calling their random tick (or bone meal, for azaleas). While it
 * does, {@link AgricarnationGrowth} is marked, so Ars Nouveau's Agronomic Sourcelink can tell that growth apart.
 */
@Mixin(targets = "velrondevs.botania.common.block.flower.functional.AgricarnationBlockEntity", remap = false)
abstract class AgricarnationMixin {
    @Inject(method = "tickFlower", at = @At("HEAD"))
    private void accelerators$reset(CallbackInfo ci) {
        AgricarnationGrowth.end();
    }

    @Inject(method = "tickFlower", at = @At(value = "INVOKE", shift = At.Shift.BEFORE,
            target = "Lnet/minecraft/world/level/block/state/BlockState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private void accelerators$beforeTick(CallbackInfo ci) {
        AgricarnationGrowth.begin();
    }

    @Inject(method = "tickFlower", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/level/block/state/BlockState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private void accelerators$afterTick(CallbackInfo ci) {
        AgricarnationGrowth.end();
    }

    @Inject(method = "tickFlower", at = @At(value = "INVOKE", shift = At.Shift.BEFORE,
            target = "Lnet/minecraft/world/level/block/BonemealableBlock;performBonemeal(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void accelerators$beforeBonemeal(CallbackInfo ci) {
        AgricarnationGrowth.begin();
    }

    @Inject(method = "tickFlower", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/world/level/block/BonemealableBlock;performBonemeal(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void accelerators$afterBonemeal(CallbackInfo ci) {
        AgricarnationGrowth.end();
    }
}
