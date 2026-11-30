package com.mintmachine.botaniaars.mixin;

import com.mintmachine.botaniaars.BotaniaArsBalance;
import com.mintmachine.botaniaars.BalanceConfig;
import com.mintmachine.botaniaars.VolcanicPace;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ars Nouveau 5.13.5's VolcanicSourcelinkTile.tick(): after the shared sourcelink tick (which hands Source on to jars),
 * once a second it eats one burnable item from every stack on the ground beside it and every pedestal around it, adding
 * all their Source at once. Here the item-eating part is skipped until the waits for everything eaten so far are over
 * (they add up, so pedestals don't multiply the pace); the hand-off part is untouched.
 */
@Mixin(targets = "com.hollingsworth.arsnouveau.common.block.tile.VolcanicSourcelinkTile", remap = false)
abstract class VolcanicSourcelinkMixin {
    @Inject(method = "tick", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lcom/hollingsworth/arsnouveau/common/block/tile/SourcelinkTile;tick()V"))
    private void botaniaars$waitForFuel(CallbackInfo ci) {
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null || level.isClientSide) return;
        if (BalanceConfig.volcanicSpeed() <= 0) return;
        if (level.getGameTime() < self.getData(BotaniaArsBalance.NEXT_INTAKE)) ci.cancel();
    }

    @ModifyArg(method = "tick", index = 0, at = @At(value = "INVOKE",
            target = "Lcom/hollingsworth/arsnouveau/common/block/tile/VolcanicSourcelinkTile;addSource(I)I"))
    private int botaniaars$startWait(int source) {
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        long wait = VolcanicPace.waitTicks(source, BalanceConfig.volcanicSpeed());
        if (level != null && wait > 0) {
            long saved = self.getData(BotaniaArsBalance.NEXT_INTAKE);
            self.setData(BotaniaArsBalance.NEXT_INTAKE, VolcanicPace.nextIntake(saved, level.getGameTime(), wait));
            self.setChanged();
        }
        return source;
    }
}
