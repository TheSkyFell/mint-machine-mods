package com.mintmachine.realms;

import com.benbenlaw.portals.api.CustomPortalBuilder;
import com.benbenlaw.portals.util.ShouldTeleport;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * The two portals, made with BBL Portals: build the frame like a Nether portal (2x3 up to 21x21 inside; corners
 * optional) and right-click it with the key. They can be lit in the Overworld or in their own dimension. Was
 * mintmachine_portals.js and the BBL part of mintmachine_portal_logic.js.
 */
final class BblPortals {
    private BblPortals() {}

    static void register() {
        for (Realm realm : Realm.values()) {
            if (!BuiltInRegistries.BLOCK.containsKey(realm.frame) || !BuiltInRegistries.ITEM.containsKey(realm.key)) {
                MintMachineRealms.LOG.error("[Realms] {} portal not made: its frame {} or key {} is not registered", realm.displayName, realm.frame, realm.key);
                continue;
            }
            CustomPortalBuilder.beginPortal()
                    .frameBlock(realm.frameBlock())
                    .lightWithItem(BuiltInRegistries.ITEM.get(realm.key))
                    .destDimID(realm.dimension)
                    .returnDim(Realm.HOME, true)
                    .tintColor(realm.tint)
                    .registerBeforeTPEvent(entity -> before(entity, realm))
                    .registerPostTPEvent(entity -> after(entity, realm))
                    .registerPortal();
            MintMachineRealms.LOG.info("[Realms] {} portal: {} frame, lit with {}", realm.displayName, realm.frame, realm.key);
        }
    }

    /**
     * Just before something goes through: works out where it lands (building and pairing the portal there), so BBL
     * Portals uses that pair. Always lets it go; if this fails, BBL Portals places the arrival portal on its own.
     */
    static ShouldTeleport before(Entity entity, Realm realm) {
        try {
            if (!(entity.level() instanceof ServerLevel level)) return ShouldTeleport.CONTINUE_TP;
            PortalShapes.Rect rect = PortalShapes.rectNear(entity, PortalShapes.block(Realm.PORTAL));
            if (rect == null || rect.realm() != realm) return ShouldTeleport.CONTINUE_TP; // not one we recognise
            Destination d = PortalLinks.destination(level, rect);
            if (d != null && entity instanceof Player player && Realm.ofDimension(level) == null) ReturnPoint.remember(player, level, rect);
        } catch (RuntimeException e) {
            MintMachineRealms.LOG.error("[Realms] {} portal", realm.displayName, e);
        }
        return ShouldTeleport.CONTINUE_TP;
    }

    static void after(Entity entity, Realm realm) {
        try {
            PortalLinks.markDirty();
            entity.resetFallDistance();
            if (!(entity instanceof Player player)) return;
            Realm here = Realm.ofDimension(entity.level());
            if (here != null) player.displayClientMessage(Component.literal("Welcome to " + here.displayName
                    + ". Walk back through the portal, or use a Homeward Compass, to go home.").withStyle(ChatFormatting.GOLD), true);
        } catch (RuntimeException e) {
            MintMachineRealms.LOG.error("[Realms] {} portal", realm.displayName, e);
        }
    }
}
