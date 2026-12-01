package com.mintmachine.missionpaths;

import com.kryeit.Missions;
import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

/**
 * Missions Paths: splits the Missions mod's 10 weekly missions evenly between paths (by default 2 each of Create,
 * Travel, Magic, Farming and Fishing), and keeps rerolls inside a mission's path. The work is done by
 * {@link com.mintmachine.missionpaths.mixin.DataStorageMixin}; this class only reports the setup when a world starts.
 * <p>
 * It also keeps Missions' saved data with the world that is running ({@link StorageSwitch}): Missions 0.5.2 fixes the
 * file to the first world opened in a game session.
 * <p>
 * In the player's game, {@link PauseButtons} adds Missions (and BRNQuest Guide) buttons to the pause menu.
 */
@Mod(MissionPaths.MOD_ID)
public final class MissionPaths {
    public static final String MOD_ID = "missions_paths";
    private static final Logger LOG = LogUtils.getLogger();

    public MissionPaths(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        if (FMLEnvironment.dist.isClient()) PauseButtons.register();
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, e -> StorageSwitch.onServerAboutToStart(e.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, e -> {
            if (Missions.getConfig() == null) {
                LOG.warn("[missions_paths] The Missions mod has no config loaded; nothing to do");
                return;
            }
            PathAssigner.logSummary(Missions.getConfig().getMissions());
        });
    }
}
