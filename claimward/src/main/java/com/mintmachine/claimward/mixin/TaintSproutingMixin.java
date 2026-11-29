package com.mintmachine.claimward.mixin;

import com.mintmachine.claimward.Claims;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BooleanSupplier;

/** Every new taint seed (budding, flux goo, flux outbreaks) is planted here. None are planted in claimed chunks. */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.taint.spread.TaintSprouting", remap = false)
abstract class TaintSproutingMixin {
    @Inject(method = "plant(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;FLjava/util/function/BooleanSupplier;)Z",
            at = @At("HEAD"), cancellable = true)
    private static void claimward$noSeedsInClaims(ServerLevel level, BlockPos pos, float flux, BooleanSupplier check,
                                                  CallbackInfoReturnable<Boolean> cir) {
        if (Claims.shieldsFromTaint(level, pos)) cir.setReturnValue(false);
    }
}
