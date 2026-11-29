package com.mintmachine.claimward;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

/**
 * Claim Ward: chunks claimed with Open Parties and Claims are safe from Thaumaturge's taint and hungry nodes.
 * <p>
 * The work is done by the mixins in {@link com.mintmachine.claimward.mixin}, which ask {@link Claims} before taint
 * grows, converts a block, plants a seed or turns a biome, and before a hungry node eats a block. This class registers
 * the server config and reports, when a world starts, how many of the hooks are in place.
 */
@Mod(ClaimWard.MOD_ID)
public final class ClaimWard {
    public static final String MOD_ID = "claimward";
    private static final Logger LOG = LogUtils.getLogger();

    public ClaimWard(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, WardConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, e -> report());
    }

    private static void report() {
        if (!ModList.get().isLoaded("thaumaturge")) {
            LOG.info("[claimward] Thaumaturge isn't installed; nothing to do");
            return;
        }
        if (!ModList.get().isLoaded("openpartiesandclaims")) {
            LOG.warn("[claimward] Open Parties and Claims isn't installed, so no land counts as claimed");
            return;
        }
        int found = WardPlugin.hookCount();
        if (found >= WardPlugin.EXPECTED_HOOKS) {
            LOG.info("[claimward] {} of {} Thaumaturge hooks in place: claimed chunks are safe from taint ({}) and hungry nodes ({})",
                    found, WardPlugin.EXPECTED_HOOKS, onOff(WardConfig.taint()), onOff(WardConfig.hungryNodes()));
        } else {
            LOG.warn("[claimward] Only {} of {} Thaumaturge hooks are in place (missing: {}). Thaumaturge has probably changed; "
                    + "claimed land is only partly protected until Claim Ward is updated",
                    found, WardPlugin.EXPECTED_HOOKS, WardPlugin.missing());
        }
    }

    private static String onOff(boolean on) {
        return on ? "on" : "off in claimward-server.toml";
    }
}
