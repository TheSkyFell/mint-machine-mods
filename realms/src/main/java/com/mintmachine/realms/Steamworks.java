package com.mintmachine.realms;

import java.util.Optional;

import com.reggarf.mods.create_dimension.worldgen.teleporter.ModTeleporter;

import net.minecraft.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.dimension.DimensionType;

/**
 * The Steamworks Realm portal (Create: Dimension 2.0.0), for ships only: players use that mod's own portal logic. Its
 * portal is a copy of the Nether portal: the Overworld (or anywhere else) to the Steamworks Realm and back, coordinates
 * scaled by the two dimensions' coordinate_scale, then the closest portal there, or a new one the mod builds. This asks
 * the mod's own teleporter, so a ship arrives at the portal a player would. Only called when Create: Dimension is
 * installed.
 */
final class Steamworks {
    private Steamworks() {}

    static Destination destination(ServerLevel level, PortalShapes.Rect rect) {
        Block portal = PortalShapes.block(Realm.STEAMWORKS_PORTAL);
        boolean toRealm = !level.dimension().location().equals(Realm.STEAMWORKS);
        ResourceLocation dim = toRealm ? Realm.STEAMWORKS : Realm.HOME;
        ServerLevel dst = PortalLinks.level(level, dim);
        if (dst == null) return null;
        double scale = DimensionType.getTeleportationScale(level.dimensionType(), dst.dimensionType());
        WorldBorder border = dst.getWorldBorder();
        BlockPos c = rect.corner();
        double cx = c.getX() + (rect.axis() == Direction.Axis.X ? rect.w() / 2.0 : 0.5);
        double cz = c.getZ() + (rect.axis() == Direction.Axis.Z ? rect.w() / 2.0 : 0.5);
        BlockPos exit = border.clampToBounds(cx * scale, c.getY(), cz * scale);
        ModTeleporter teleporter = new ModTeleporter(dst);
        Optional<BlockPos> found = teleporter.findClosestPortalPosition(exit, toRealm, border);
        if (found.isPresent()) {
            PortalShapes.Rect r = PortalShapes.rect(dst, found.get(), portal);
            if (r != null) return new Destination(dst, r.corner(), r.axis(), portal);
        }
        Optional<BlockUtil.FoundRectangle> made = teleporter.createPortal(exit, rect.axis());
        return made.map(m -> new Destination(dst, m.minCorner, rect.axis(), portal)).orElse(null);
    }
}
