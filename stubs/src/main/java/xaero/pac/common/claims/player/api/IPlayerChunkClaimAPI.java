package xaero.pac.common.claims.player.api;

import java.util.UUID;

/** Stub of Open Parties and Claims 0.33.0 (1.21.1). */
public interface IPlayerChunkClaimAPI {
    boolean isForceloadable();

    UUID getPlayerId();

    int getSubConfigIndex();

    boolean isSameClaimType(IPlayerChunkClaimAPI other);
}
