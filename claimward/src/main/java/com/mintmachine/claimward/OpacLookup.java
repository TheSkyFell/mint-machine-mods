package com.mintmachine.claimward;

import net.minecraft.server.level.ServerLevel;
import xaero.pac.common.server.api.OpenPACServerAPI;

/** Claims from Open Parties and Claims. Only loaded when OPAC is installed. Any claim counts, the server's included. */
final class OpacLookup implements Claims.Lookup {
    @Override
    public boolean claimed(ServerLevel level, int chunkX, int chunkZ) {
        if (level == null) return false;
        return OpenPACServerAPI.get(level.getServer()).getServerClaimsManager()
                .get(level.dimension().location(), chunkX, chunkZ) != null;
    }
}
