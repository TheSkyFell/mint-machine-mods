package com.mintmachine.claimward.mixin;

import com.mintmachine.claimward.Claims;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A hungry node picks the next block to eat in {@code hungryTarget}. A block in a claimed chunk is never picked. */
@Mixin(targets = "com.leclowndu93150.thaumaturge.content.aura.node.BlockEntityNode", remap = false)
abstract class BlockEntityNodeMixin {
    @Inject(method = "hungryTarget", at = @At("RETURN"), cancellable = true)
    private void claimward$spareClaims(Level level, BlockPos node, RandomSource random, CallbackInfoReturnable<BlockPos> cir) {
        BlockPos target = cir.getReturnValue();
        if (target != null && level instanceof ServerLevel server && Claims.shieldsFromHunger(server, target)) cir.setReturnValue(null);
    }
}
