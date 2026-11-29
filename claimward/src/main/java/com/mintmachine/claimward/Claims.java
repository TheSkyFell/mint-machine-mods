package com.mintmachine.claimward;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

/** Answers "is this block in a claimed chunk?" for the mixins. Never throws: on any problem the answer is "no". */
public final class Claims {
    private static final Logger LOG = LogUtils.getLogger();

    /** Looks up whether chunk (x, z) of a level is claimed. */
    @FunctionalInterface
    public interface Lookup {
        boolean claimed(ServerLevel level, int chunkX, int chunkZ);
    }

    private static final Lookup NONE = (level, x, z) -> false;
    private static volatile Lookup lookup;
    private static volatile boolean warned;

    private Claims() {}

    /** True when taint must not touch this position. */
    public static boolean shieldsFromTaint(ServerLevel level, BlockPos pos) {
        return WardConfig.taint() && claimed(level, pos);
    }

    /** True when a hungry node must not eat the block at this position. */
    public static boolean shieldsFromHunger(ServerLevel level, BlockPos pos) {
        return WardConfig.hungryNodes() && claimed(level, pos);
    }

    static boolean claimed(ServerLevel level, BlockPos pos) {
        if (pos == null) return false;
        try {
            return lookup().claimed(level, pos.getX() >> 4, pos.getZ() >> 4);
        } catch (Throwable t) {
            // OPAC's data not ready yet, or an OPAC version with a different API: leave the block unprotected
            if (!warned) {
                warned = true;
                LOG.warn("[claimward] Couldn't read claims; leaving this block unprotected ({})", t.toString());
            }
            return false;
        }
    }

    private static Lookup lookup() {
        Lookup l = lookup;
        if (l == null) {
            ModList mods = ModList.get();
            l = mods != null && mods.isLoaded("openpartiesandclaims") ? new OpacLookup() : NONE;
            lookup = l;
        }
        return l;
    }

    /** For tests: replace the lookup (null restores the default). */
    public static void setLookup(Lookup l) {
        lookup = l;
    }
}
