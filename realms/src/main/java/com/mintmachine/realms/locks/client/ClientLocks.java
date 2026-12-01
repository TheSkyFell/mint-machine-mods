package com.mintmachine.realms.locks.client;

import com.mintmachine.realms.mixin.ClientAdvancementsAccessor;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;

/**
 * The player's side of a lock check, for the waystone list (Waystones draws it on the player's side). The server sends
 * each player the progress of the advancements they can see, and a finished advancement is always visible, so "not
 * here" means "not done". The server makes the final decision when the teleport is asked for.
 */
public final class ClientLocks {
    private ClientLocks() {}

    public static boolean has(ResourceLocation id) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) return false;
        ClientAdvancements advancements = connection.getAdvancements();
        AdvancementHolder holder = advancements.get(id);
        if (holder == null) return false;
        AdvancementProgress progress = ((ClientAdvancementsAccessor) advancements).mintmachine_realms$progress().get(holder);
        return progress != null && progress.isDone();
    }
}
