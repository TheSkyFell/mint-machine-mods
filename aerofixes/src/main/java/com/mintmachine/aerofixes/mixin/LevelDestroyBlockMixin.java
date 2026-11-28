package com.mintmachine.aerofixes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mintmachine.aerofixes.AssemblyDropGuard;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** A block broken with drops at an old position of a ship block move breaks without drops. See {@link AssemblyDropGuard}. */
@Mixin(Level.class)
public abstract class LevelDestroyBlockMixin {
    @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"), cancellable = true)
    private void mintmachine_aerofixes$noDropsWhileMoving(BlockPos pos, boolean dropBlock, Entity entity, int recursionLeft,
                                                          CallbackInfoReturnable<Boolean> cir) {
        if (!dropBlock) return;
        Level self = (Level) (Object) this;
        if (AssemblyDropGuard.suppressDrops(self, pos)) {
            cir.setReturnValue(self.destroyBlock(pos, false, entity, recursionLeft));
        }
    }
}
