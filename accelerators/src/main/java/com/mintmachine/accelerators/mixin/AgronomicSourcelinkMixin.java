package com.mintmachine.accelerators.mixin;

import com.hollingsworth.arsnouveau.api.event.SuccessfulTreeGrowthEvent;
import com.mintmachine.accelerators.AgricarnationGrowth;

import net.neoforged.neoforge.event.level.block.CropGrowEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ars Nouveau's Agronomic Sourcelink pays 20 Source for any crop growth and 50 for any tree, whatever caused it.
 * Growth an Agricarnation paid for with mana is skipped (config: agricarnationGivesSource), so mana can't be turned
 * into more mana through the pool-to-Source link.
 */
@Mixin(targets = "com.hollingsworth.arsnouveau.common.block.tile.AgronomicSourcelinkTile", remap = false)
abstract class AgronomicSourcelinkMixin {
    @Inject(method = "cropGrow", at = @At("HEAD"), cancellable = true)
    private static void accelerators$skipCrop(CropGrowEvent.Post event, CallbackInfo ci) {
        if (AgricarnationGrowth.blocksSource()) ci.cancel();
    }

    @Inject(method = "treeGrow", at = @At("HEAD"), cancellable = true)
    private static void accelerators$skipTree(SuccessfulTreeGrowthEvent event, CallbackInfo ci) {
        if (AgricarnationGrowth.blocksSource()) ci.cancel();
    }
}
