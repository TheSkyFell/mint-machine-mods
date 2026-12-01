package com.mintmachine.realms.mixin;

import java.util.Collection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mintmachine.realms.locks.RocketLock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

/**
 * Northstar Redux 0.6.5/0.6.6, RocketContraptionEntity.control: the pilot pressed launch and Northstar's own checks
 * passed; just before it straps everyone in (mountPassengers) and starts the countdown, the destination lock is
 * checked. If it holds the launch, the rest of control() is skipped, so hadSpaceDown is set here as control() would
 * have (otherwise the message repeats for as long as the key is held).
 */
@Mixin(targets = "com.lightning.northstar.contraption.rocket.RocketContraptionEntity")
public abstract class RocketLaunchMixin {
    @Shadow
    private boolean hadSpaceDown;

    @Inject(method = "control", at = @At(value = "INVOKE", target = "Lcom/lightning/northstar/contraption/rocket/RocketContraptionEntity;mountPassengers()V"), cancellable = true)
    private void mintmachine_realms$destinationLock(BlockPos controlsLocalPos, Collection<Integer> heldControls, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!RocketLock.allow(this, player)) {
            hadSpaceDown = true;
            cir.setReturnValue(true);
        }
    }
}
