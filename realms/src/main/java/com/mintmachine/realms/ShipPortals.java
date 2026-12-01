package com.mintmachine.realms;

import java.util.Collection;
import java.util.List;

import org.joml.Vector3d;

import com.breakinblocks.aeroportals.api.AeroPortalType;
import com.breakinblocks.aeroportals.api.AeroPortalsApi;
import com.breakinblocks.aeroportals.api.PortalDestination;
import com.breakinblocks.aeroportals.util.AabbUtil;

import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

/**
 * With AeroPortals, an airship or submarine that touches one of the portals goes through with its crew and comes out
 * in front of the paired portal, still moving the same way: the Ocean and Sky portals (type mintmachine:portals) and
 * Create: Dimension's Steamworks Realm portal (mintmachine:steamworks). Either can be switched off in
 * config/aeroportals-server.toml (travel_methods.disabled). Was the AeroPortals part of the portal scripts.
 */
final class ShipPortals implements AeroPortalType {
    /** Ships come out this far in front of the portal. */
    static final double SHIP_GAP = 3.5;

    private final ResourceLocation id;
    private final ResourceLocation portalId;

    private ShipPortals(String id, ResourceLocation portalId) {
        this.id = ResourceLocation.parse(id);
        this.portalId = portalId;
    }

    /** The portal types this mod registered, for {@link ShipRiders}. */
    static final java.util.List<ShipPortals> REGISTERED = new java.util.ArrayList<>();

    static void register() {
        if (ModList.get().isLoaded("portals")) add(new ShipPortals("mintmachine:portals", Realm.PORTAL));
        if (ModList.get().isLoaded("create_dimension")) add(new ShipPortals("mintmachine:steamworks", Realm.STEAMWORKS_PORTAL));
        ShipRiders.register();
    }

    private static void add(ShipPortals type) {
        AeroPortalsApi.registerPortal(type);
        REGISTERED.add(type);
    }

    Block portal() {
        return PortalShapes.block(portalId);
    }

    @Override
    public ResourceLocation id() {
        return id;
    }

    @Override
    public int priority() {
        return 100; // as the KubeJS portals had
    }

    @Override
    public boolean isEnabled() {
        return portal() != Blocks.AIR;
    }

    @Override
    public Collection<Block> matchedBlocks() {
        return List.of(portal());
    }

    @Override
    public boolean matches(BlockState state) {
        return state.is(portal());
    }

    @Override
    public PortalDestination resolve(ServerLevel level, ServerSubLevel sub, BlockPos hit) {
        try {
            Block portal = portal();
            PortalShapes.Rect rect = PortalShapes.rect(level, hit, portal);
            if (rect == null) return null;
            Destination d = portalId.equals(Realm.STEAMWORKS_PORTAL) ? Steamworks.destination(level, rect)
                    : rect.realm() != null ? PortalLinks.destination(level, rect) : null;
            if (d == null) return null;
            return PortalDestination.of(d.level(), landing(rect, d, AabbUtil.worldAabb(sub), sub.logicalPose().position()), true, "mintmachine");
        } catch (RuntimeException e) {
            MintMachineRealms.LOG.error("[Realms] ship through the portal at {} in {}", hit, level.dimension().location(), e);
            return null;
        }
    }

    /** Where the ship's position goes: out of the destination portal by SHIP_GAP on the far side, centred on it. */
    static Vec3 landing(PortalShapes.Rect rect, Destination d, AABB box, Vector3d pos) {
        // Which way the ship is going through: it comes out on the far side
        double srcPlane = (rect.axis() == Direction.Axis.X ? rect.corner().getZ() : rect.corner().getX()) + 0.5;
        int side = (rect.axis() == Direction.Axis.X ? pos.z() : pos.x()) < srcPlane ? 1 : -1;

        PortalShapes.Rect dr = PortalShapes.rect(d.level(), d.corner(), d.portal());
        int width = dr != null ? dr.w() : 2;
        boolean alongX = d.axis() == Direction.Axis.X;
        double plane = (alongX ? d.corner().getZ() : d.corner().getX()) + 0.5;
        double middle = (alongX ? d.corner().getX() : d.corner().getZ()) + width / 2.0;
        double pMin = alongX ? box.minZ : box.minX, pMax = alongX ? box.maxZ : box.maxX, pPos = alongX ? pos.z() : pos.x();
        double aMin = alongX ? box.minX : box.minZ, aMax = alongX ? box.maxX : box.maxZ, aPos = alongX ? pos.x() : pos.z();
        double across = side > 0 ? plane + SHIP_GAP + (pPos - pMin) : plane - SHIP_GAP - (pMax - pPos);
        double along = middle + (aPos - (aMin + aMax) / 2);

        // Height: submarines float at the surface of the Deep Ocean; everything else arrives 2 blocks above the portal's
        // floor, or above whatever ground is under the ship
        double bottom = d.corner().getY() + (d.level().dimension().location().equals(Realm.OCEAN.dimension) ? 0 : 2);
        double half = Math.max(pMax - pMin, aMax - aMin) / 2;
        for (int i = -1; i <= 1; i++)
            for (int j = -1; j <= 1; j++) {
                int sx = (int) Math.floor(alongX ? along + i * half : across + j * half);
                int sz = (int) Math.floor(alongX ? across + j * half : along + i * half);
                bottom = Math.max(bottom, PortalShapes.surface(d.level(), sx, sz));
            }
        double cy = bottom + (pos.y() - box.minY);
        return alongX ? new Vec3(along, cy, across) : new Vec3(across, cy, along);
    }
}
