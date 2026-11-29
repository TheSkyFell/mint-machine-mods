package com.mintmachine.xaerocurios.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.mintmachine.xaerocurios.CuriosItemCheck;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/**
 * Xaero's World Map 1.47.0: {@code Misc.hasItem(Player, Item)} is the only check behind {@code map_item}
 * ({@code GuiMap} closes the map without it). It looks at the off hand, the armour and hotbar slots 0-8; a Curios
 * slot now counts as well.
 */
@Mixin(targets = "xaero.map.misc.Misc", remap = false)
public abstract class WorldMapItemMixin {
    @Inject(method = "hasItem(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/Item;)Z",
            at = @At("RETURN"), cancellable = true, remap = false)
    private static void xaero_map_item_curios$curios(Player player, Item item, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ() && CuriosItemCheck.isWorn(player, item)) cir.setReturnValue(true);
    }
}
