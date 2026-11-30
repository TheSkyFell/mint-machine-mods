package com.mintmachine.botaniaars.mixin;

import com.mintmachine.botaniaars.BalanceConfig;
import com.mintmachine.botaniaars.BotaniaArsBalance;
import com.mintmachine.botaniaars.MycelialPace;
import com.mintmachine.botaniaars.VolcanicPace;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ars Nouveau 5.13.5's MycelialSourcelinkTile.tick(): after the shared sourcelink tick (the hand-off to jars), every
 * 2 seconds it eats one food from every stack on the ground beside it and every pedestal around it, adding each food's
 * Source at once. Here each food keeps only a share of its Source (mycelialSourceShare), and after each one the
 * eating part is skipped for as long as a Botania Gourmaryllis would take to make the same power from the same food.
 * The waits add up, so extra stacks and pedestals don't multiply the pace.
 */
@Mixin(targets = "com.hollingsworth.arsnouveau.common.block.tile.MycelialSourcelinkTile", remap = false)
abstract class MycelialSourcelinkMixin {
    /** Hunger points of the food Ars last priced; its addSource call follows straight after. */
    @Unique
    private int botaniaars$lastHunger;

    @Inject(method = "tick", cancellable = true, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lcom/hollingsworth/arsnouveau/common/block/tile/SourcelinkTile;tick()V"))
    private void botaniaars$waitForFood(CallbackInfo ci) {
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null || level.isClientSide) return;
        if (BalanceConfig.mycelialSpeed() <= 0) return;
        if (level.getGameTime() < self.getData(BotaniaArsBalance.MYCELIAL_NEXT_INTAKE)) ci.cancel();
    }

    @Inject(method = "getSourceValue", at = @At("HEAD"))
    private void botaniaars$noteHunger(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        FoodProperties food = stack.getItem().getFoodProperties(stack, null);
        botaniaars$lastHunger = food == null ? 0 : food.nutrition();
    }

    @ModifyArg(method = "tick", index = 0, at = @At(value = "INVOKE",
            target = "Lcom/hollingsworth/arsnouveau/common/block/tile/MycelialSourcelinkTile;addSource(I)I"))
    private int botaniaars$shareAndWait(int source) {
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        int paid = MycelialPace.paidSource(source, BalanceConfig.mycelialSourceShare());
        long wait = MycelialPace.waitTicks(paid, botaniaars$lastHunger, BalanceConfig.mycelialSpeed());
        if (level != null && wait > 0) {
            long saved = self.getData(BotaniaArsBalance.MYCELIAL_NEXT_INTAKE);
            self.setData(BotaniaArsBalance.MYCELIAL_NEXT_INTAKE, VolcanicPace.nextIntake(saved, level.getGameTime(), wait));
            self.setChanged();
        }
        return paid;
    }
}
