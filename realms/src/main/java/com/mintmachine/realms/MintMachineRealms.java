package com.mintmachine.realms;

import org.slf4j.Logger;

import com.mintmachine.realms.locks.DestinationLocks;
import com.mintmachine.realms.locks.WaystoneLocks;
import com.mintmachine.realms.mixin.RealmsMixinPlugin;
import com.mojang.logging.LogUtils;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * Create: Mint &amp; Machine - Realms: the portals to the pack's Deep Ocean and Sky Islands, ships through them and
 * through the Steamworks Realm portal, the Homeward Compass, and where Cataclysm's Deeplings spawn. In place of the
 * KubeJS scripts mintmachine_portals.js, mintmachine_portal_logic.js, mintmachine_portal_travel.js and
 * deep_ocean_deeplings.js; the keys and the compass are still KubeJS items (kubejs/startup_scripts/portal_items.js),
 * so the ids in players' inventories stay the same.
 * <p>
 * Destination locks (1.1.0): an advancement a player needs before a Northstar rocket or a Waystones teleport takes them
 * to a dimension ({@link DestinationLocks}, config/mintmachine_realms/destination_locks.json).
 */
@Mod(MintMachineRealms.MOD_ID)
public final class MintMachineRealms {
    public static final String MOD_ID = "mintmachine_realms";
    public static final Logger LOG = LogUtils.getLogger();

    public MintMachineRealms(IEventBus modBus) {
        modBus.addListener(FMLCommonSetupEvent.class, e -> e.enqueueWork(() -> {
            if (ModList.get().isLoaded("portals")) BblPortals.register();
            else LOG.warn("[Realms] BBL Portals is not installed: the Ocean and Sky portals will not work");
            if (ModList.get().isLoaded("aeroportals")) ShipPortals.register();
            DestinationLocks.load();
            if (ModList.get().isLoaded("waystones")) WaystoneLocks.register();
            if (ModList.get().isLoaded("northstar")) checkRocketHook();
        }));
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, e -> DestinationLocks.load());
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickItem.class, HomewardCompass::onRightClick);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.Clone.class, ReturnPoint::onClone);
        NeoForge.EVENT_BUS.addListener(FinalizeSpawnEvent.class, Deeplings::onFinalizeSpawn);
        if (ModList.get().isLoaded("create_dimension")) NeoForge.EVENT_BUS.addListener(EntityTravelToDimensionEvent.class, MintMachineRealms::onTravel);
    }

    /**
     * Steamworks Realm: Create: Dimension's portal never calls BBL Portals' callbacks, so the Homeward Compass's return
     * point is saved here, just before a player goes through it (NeoForge posts this before any dimension change). The
     * player is standing in the portal then, so they come back 1.5 blocks out of it, as for the other two portals. Not
     * covered: players carried through on a ship, who aren't standing in the portal.
     */
    private static void onTravel(EntityTravelToDimensionEvent event) {
        try {
            if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level)) return;
            if (!event.getDimension().location().equals(Realm.STEAMWORKS) || level.dimension().location().equals(Realm.STEAMWORKS)) return;
            PortalShapes.Rect rect = PortalShapes.rectNear(player, PortalShapes.block(Realm.STEAMWORKS_PORTAL));
            if (rect != null) ReturnPoint.remember(player, level, rect);
        } catch (RuntimeException e) {
            LOG.error("[Realms] Steamworks Realm return point", e);
        }
    }

    /** The rocket hook's mixin applies when Northstar's rocket class loads; load it now to see whether it landed. */
    private static void checkRocketHook() {
        try {
            Class.forName("com.lightning.northstar.contraption.rocket.RocketContraptionEntity", false, MintMachineRealms.class.getClassLoader());
        } catch (ClassNotFoundException | LinkageError e) {
            LOG.error("[Realms] Northstar's rocket class not found: rockets are not locked", e);
            return;
        }
        if (RealmsMixinPlugin.rocketHooks() > 0) LOG.info("[Realms] Rocket destination lock in place");
        else LOG.error("[Realms] Rocket destination lock did not land (RocketContraptionEntity.control changed?): rockets are not locked");
    }
}
