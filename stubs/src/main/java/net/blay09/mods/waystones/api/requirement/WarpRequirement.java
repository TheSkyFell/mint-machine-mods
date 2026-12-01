package net.blay09.mods.waystones.api.requirement;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/** Stand-in for Waystones 21.1.47 (all methods, since it is implemented). */
public interface WarpRequirement {
    boolean canAfford(Player player);

    void consume(Player player);

    void rollback(Player player);

    void appendHoverText(Player player, List<Component> tooltip);

    default boolean isEmpty() {
        return false;
    }
}
