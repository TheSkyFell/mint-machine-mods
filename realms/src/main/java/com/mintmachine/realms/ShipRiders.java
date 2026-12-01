package com.mintmachine.realms;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.breakinblocks.aeroportals.api.PortalDestination;
import com.breakinblocks.aeroportals.portal.PortalTeleport;
import com.breakinblocks.aeroportals.portal.TransferTravelScope;
import com.breakinblocks.aeroportals.util.AabbUtil;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * A player standing on a ship who reaches one of these portals before the ship does goes with the ship, not alone.
 * AeroPortals only takes a ship once its blocks are within about a block of a portal block, checked every 5 ticks,
 * and only stops a rider's own trip while that's true. A player at the bow (or in creative, where a portal takes one
 * tick) got into the portal first and went alone, leaving the ship behind (owner's test, 11-30). Now the player's own
 * trip is stopped and the ship is sent through the same portal at the end of that tick, with everyone on it, to the
 * same place AeroPortals would send it. Only when AeroPortals isn't already moving the player, the player is standing
 * on the ship, and the ship reaches the portal's opening.
 */
final class ShipRiders {
    private ShipRiders() {}

    /** How far (blocks) the ship's bounds may be from the portal's opening. */
    static final double REACH = 2.0;

    private record Pending(ServerLevel level, ServerSubLevel sub, BlockPos portal, ShipPortals type, String player) {}

    private static final Map<UUID, Pending> PENDING = new LinkedHashMap<>();

    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, false, EntityTravelToDimensionEvent.class, ShipRiders::onTravel);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, ShipRiders::onTickEnd);
    }

    private static void onTravel(EntityTravelToDimensionEvent event) {
        try {
            if (!(event.getEntity() instanceof ServerPlayer player) || !(player.level() instanceof ServerLevel level)) return;
            if (TransferTravelScope.isAllowed(player)) return; // AeroPortals carrying its riders
            SubLevel on = Sable.HELPER.getTrackingSubLevel(player);
            if (!(on instanceof ServerSubLevel sub) || sub.isRemoved()) return;
            for (ShipPortals type : ShipPortals.REGISTERED) {
                PortalShapes.Rect rect = PortalShapes.rectNear(player, type.portal());
                if (rect == null) continue;
                if (type.portal() == PortalShapes.block(Realm.PORTAL) && rect.realm() == null) continue; // another BBL portal
                if (!AabbUtil.worldAabb(sub).inflate(REACH).intersects(opening(rect))) continue;
                event.setCanceled(true);
                player.setPortalCooldown();
                PENDING.putIfAbsent(sub.getUniqueId(), new Pending(level, sub, rect.corner(), type, player.getGameProfile().getName()));
                return;
            }
        } catch (RuntimeException e) {
            MintMachineRealms.LOG.error("[Realms] ship check for a player going through a portal", e);
        }
    }

    private static AABB opening(PortalShapes.Rect r) {
        BlockPos c = r.corner();
        return r.axis() == Direction.Axis.X ? new AABB(c.getX(), c.getY(), c.getZ(), c.getX() + r.w(), c.getY() + r.h(), c.getZ() + 1)
                : new AABB(c.getX(), c.getY(), c.getZ(), c.getX() + 1, c.getY() + r.h(), c.getZ() + r.w());
    }

    private static void onTickEnd(ServerTickEvent.Post event) {
        if (PENDING.isEmpty()) return;
        Pending[] todo = PENDING.values().toArray(new Pending[0]);
        PENDING.clear();
        for (Pending p : todo) {
            if (p.sub().isRemoved()) continue; // AeroPortals took it already
            try {
                PortalDestination d = p.type().resolve(p.level(), p.sub(), p.portal());
                boolean moved = d != null && PortalTeleport.dispatchResult(p.level(), p.sub(), d);
                MintMachineRealms.LOG.info("[Realms] {} reached the {} portal at {} before their ship: {}", p.player(), p.type().id(), p.portal(),
                        moved ? "ship sent through with everyone on it" : "the ship couldn't go (see AeroPortals' message), so nobody went");
            } catch (RuntimeException e) {
                MintMachineRealms.LOG.error("[Realms] sending a ship through the portal at {}", p.portal(), e);
            }
        }
    }
}
