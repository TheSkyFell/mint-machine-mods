package com.mintmachine.xaerocurios;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import top.theillusivec4.curios.api.CuriosApi;

/** Whether a player has an item in any of their Curios slots. */
public final class CuriosItemCheck {
    private static boolean failed;

    private CuriosItemCheck() {}

    public static boolean isWorn(Player player, Item item) {
        if (player == null || item == null || item == Items.AIR || failed) return false;
        try {
            return CuriosApi.getCuriosInventory(player).map(handler -> handler.isEquipped(item)).orElse(false);
        } catch (RuntimeException | LinkageError e) {
            // Never break the map over this: give up on Curios for the rest of the session
            failed = true;
            org.slf4j.LoggerFactory.getLogger(XaeroMapItemCurios.MOD_ID)
                    .error("Couldn't read Curios slots; the map item now only counts from the hotbar, off hand and armour", e);
            return false;
        }
    }
}
