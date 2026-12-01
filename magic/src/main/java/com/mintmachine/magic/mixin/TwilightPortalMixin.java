package com.mintmachine.magic.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mintmachine.magic.twilight.TwilightPortal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Twilight Forest 4.8 (TFPortalBlock.tryToCreatePortal): once the pool, its rim and the thrown key have passed Twilight
 * Forest's own checks, and just before the key is used up, asks {@link TwilightPortal} for the pack's extra price.
 */
@Mixin(targets = "twilightforest.block.TFPortalBlock")
public abstract class TwilightPortalMixin {
    @Inject(method = "tryToCreatePortal", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"), cancellable = true)
    private void mintmachine_magic$portalPrice(Level level, BlockPos pos, ItemEntity catalyst, Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!TwilightPortal.allow(level, pos, player)) cir.setReturnValue(false);
    }
}
