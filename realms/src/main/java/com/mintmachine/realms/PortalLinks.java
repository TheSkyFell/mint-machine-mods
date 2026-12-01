package com.mintmachine.realms;

import com.benbenlaw.portals.Portals;
import com.benbenlaw.portals.portal.linking.PortalLinkingStorage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * Where the Ocean and Sky portals lead. The first time anything goes through one, the matching portal is built on the
 * other side and the two are paired in BBL Portals' own pairing list; every later trip uses that pair.
 * <ul>
 * <li>Deep Ocean: on a small raft at the surface (BBL Portals on its own would build it ~240 blocks underwater).</li>
 * <li>Sky Islands: on the island below; over open sky, on the nearest island instead (it can be a few hundred blocks
 * away). A stone pad at Y 128 only if no island can be found.</li>
 * <li>Overworld: on the ground, or on a raft if it is water.</li>
 * </ul>
 * Uses BBL Portals' classes: only called when it's installed.
 */
public final class PortalLinks {
    private PortalLinks() {}

    /** Sky Islands: pad height when no island can be found. */
    static final int SKY_PAD_Y = 128;
    /**
     * Sky Islands builds one island cluster around each "site"; this density function gives the distance to the nearest
     * one (kubejs/data/mintmachine/worldgen/density_function/sky_islands/site_distance.json).
     */
    static final ResourceLocation SKY_SITE_DISTANCE = ResourceLocation.parse("mintmachine:sky_islands/site_distance");
    private static final int[][] SITE_NUDGES = {{0, 0}, {7, -5}, {-9, 6}, {12, 11}, {-14, -12}, {20, -3}, {-3, 21}, {26, 26}};

    static PortalLinkingStorage storage() {
        return Portals.PORTAL_LINKING_STORAGE;
    }

    /** Marks BBL Portals' pairing list for saving. */
    static void markDirty() {
        PortalLinkingStorage s = storage();
        if (s != null) s.setDirty();
    }

    static ServerLevel level(ServerLevel from, ResourceLocation dim) {
        return from.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, dim));
    }

    /** The portal paired with this one, building and pairing it first if there is none; null if that can't be done. */
    public static Destination destination(ServerLevel level, PortalShapes.Rect rect) {
        Realm realm = rect.realm();
        if (realm == null) return null;
        Block portal = PortalShapes.block(Realm.PORTAL);
        ResourceLocation dim = level.dimension().location().equals(realm.dimension) ? Realm.HOME : realm.dimension;
        ServerLevel dst = level(level, dim);
        PortalLinkingStorage storage = storage();
        if (dst == null || storage == null) return null;
        GlobalPos gp = storage.getDestination(rect.corner(), level.dimension());
        if (gp != null && gp.dimension().location().equals(dim)) {
            BlockPos p = gp.pos();
            Direction.Axis axis = PortalShapes.portalAt(dst, realm, portal, p);
            if (axis != null) {
                PortalShapes.light(dst, portal, p, axis);
                return new Destination(dst, p, axis, portal);
            }
        }
        BlockPos spot = dim.equals(Realm.SKY.dimension) ? skyArrival(dst, portal, rect.corner().getX(), rect.corner().getZ()) : null;
        if (spot == null) spot = new BlockPos(rect.corner().getX(), arrivalY(dst, dim, rect.corner().getX(), rect.corner().getZ()), rect.corner().getZ());
        PortalShapes.build(dst, realm, portal, spot, rect.axis());
        storage.createLink(rect.corner(), level.dimension(), spot, dst.dimension());
        storage.setDirty();
        return new Destination(dst, spot, rect.axis(), portal);
    }

    /** Where a new portal's floor goes in this dimension. */
    static int arrivalY(Level level, ResourceLocation dim, int x, int z) {
        if (dim.equals(Realm.OCEAN.dimension)) return level.getSeaLevel();
        int y = PortalShapes.surface(level, x, z);
        if (dim.equals(Realm.SKY.dimension) && y <= level.getMinBuildHeight() + 1) return SKY_PAD_Y;
        return y;
    }

    // ---- Sky Islands: arriving over open sky goes to the nearest island ----

    /** The density function giving the distance to the nearest island site, or null (the older Sky Islands terrain). */
    static DensityFunction siteDistance(Level level) {
        try {
            return level.registryAccess().registryOrThrow(Registries.DENSITY_FUNCTION).get(SKY_SITE_DISTANCE);
        } catch (Exception e) {
            MintMachineRealms.LOG.error("[Realms] Sky Islands sites: {}", e.toString());
            return null;
        }
    }

    static double distance(DensityFunction fn, int x, int z) {
        return fn.compute(new DensityFunction.SinglePointContext(x, 0, z));
    }

    /**
     * The island site nearest (x, z), or null. Three distance readings 4 blocks apart pin the site down exactly:
     * d0² - d1² = 8 (siteX - x) - 16. If the readings straddle the border between two sites the result doesn't check
     * out, so it tries again a few blocks away.
     */
    static int[] nearestSite(Level level, int x, int z) {
        DensityFunction fn = siteDistance(level);
        if (fn == null) return null;
        for (int[] nudge : SITE_NUDGES) {
            int qx = x + nudge[0], qz = z + nudge[1];
            double d0 = distance(fn, qx, qz), d1 = distance(fn, qx + 4, qz), d2 = distance(fn, qx, qz + 4);
            int sx = (int) Math.round(qx + (d0 * d0 - d1 * d1 + 16) / 8);
            int sz = (int) Math.round(qz + (d0 * d0 - d2 * d2 + 16) / 8);
            if (distance(fn, sx, sz) < 1.5) return new int[] {sx, sz};
        }
        return null;
    }

    /**
     * Where to build a new Sky Islands portal for a source portal at (x, z), or null for a pad at Y 128. Ground right
     * below: there. Open sky: the top of the nearest island, at its centre or, if another portal is already there, the
     * first free spot on rings 9, 18 and 27 blocks out.
     */
    static BlockPos skyArrival(Level level, Block portal, int x, int z) {
        int min = level.getMinBuildHeight() + 1;
        String where = "[Realms] Sky Islands portal for (" + x + ", " + z + "): ";
        int y = PortalShapes.surface(level, x, z);
        if (y > min) {
            MintMachineRealms.LOG.info("{}island below, built at Y {}", where, y);
            return new BlockPos(x, y, z);
        }
        int[] site = nearestSite(level, x, z);
        if (site == null) {
            MintMachineRealms.LOG.info("{}open sky and no island sites found (is the new Sky Islands terrain installed?), so a pad at Y {}", where, SKY_PAD_Y);
            return null;
        }
        for (int ring = 0; ring <= 3; ring++)
            for (int i = -ring; i <= ring; i++)
                for (int j = -ring; j <= ring; j++) {
                    if (Math.max(Math.abs(i), Math.abs(j)) != ring) continue;
                    int cx = site[0] + i * 9, cz = site[1] + j * 9;
                    int cy = PortalShapes.surface(level, cx, cz);
                    if (cy > min && !PortalShapes.portalNear(level, portal, cx, cy, cz)) {
                        MintMachineRealms.LOG.info("{}open sky, built on the nearest island at ({}, {}, {}), {} blocks away", where, cx, cy, cz,
                                Math.round(Math.sqrt((double) (cx - x) * (cx - x) + (double) (cz - z) * (cz - z))));
                        return new BlockPos(cx, cy, cz);
                    }
                }
        MintMachineRealms.LOG.info("{}no free ground on the nearest island at ({}, {}), so a pad at Y {}", where, site[0], site[1], SKY_PAD_Y);
        return null;
    }
}
