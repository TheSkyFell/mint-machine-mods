package com.mintmachine.botaniaars.mixin;

import com.hollingsworth.arsnouveau.common.block.tile.VitalicSourcelinkTile;
import com.mintmachine.botaniaars.BalanceConfig;
import com.mintmachine.botaniaars.BotaniaArsBalance;
import com.mintmachine.botaniaars.VitalicPace;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Ars Nouveau 5.13.5's Vitalic Sourcelink earns 200 Source for any death within 15 blocks, 600 for a birth and 10 for
 * each baby it helps grow, with no limit, so a mob farm runs it free at any speed. Every one of those goes through
 * AbstractSourceMachine.addSource(int) (from SourcelinkTile.getManaEvent or the Vitalic's own tick). Here a Vitalic's
 * payout starts a wait (the Volcanic's measure, vitalicSpeedVsEndoflame), and anything arriving during the wait pays
 * nothing. Other source machines are untouched.
 */
@Mixin(targets = "com.hollingsworth.arsnouveau.api.source.AbstractSourceMachine", remap = false)
abstract class VitalicSourceMixin {
    @ModifyVariable(method = "addSource(I)I", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int botaniaars$paceVitalic(int source) {
        if (!((Object) this instanceof VitalicSourcelinkTile)) return source;
        BlockEntity self = (BlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null || level.isClientSide) return source;
        VitalicPace.Payout p = VitalicPace.payout(source, self.getData(BotaniaArsBalance.VITALIC_NEXT_PAYOUT),
                level.getGameTime(), BalanceConfig.vitalicSpeed());
        if (p.paid() > 0 && p.nextPayout() != self.getData(BotaniaArsBalance.VITALIC_NEXT_PAYOUT)) {
            self.setData(BotaniaArsBalance.VITALIC_NEXT_PAYOUT, p.nextPayout());
            self.setChanged();
        }
        return p.paid();
    }
}
