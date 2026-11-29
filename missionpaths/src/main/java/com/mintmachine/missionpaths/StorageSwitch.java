package com.mintmachine.missionpaths;

import com.mojang.logging.LogUtils;
import java.io.File;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;

/**
 * Missions 0.5.2 keeps one DataStorage for the whole game session, with the file path of the first world that used it
 * (a static final field). In single player, opening another world afterwards loaded the first world's missions and
 * saved into the first world's folder; if that folder had been deleted, the save crashed the game. Here the storage is
 * pointed at each world as its server starts. A dedicated server only ever runs one world, so nothing changes there.
 */
public final class StorageSwitch {
    private static final Logger LOG = LogUtils.getLogger();

    /** Missions' storage, once it exists (it's created the first time a world uses missions). */
    private static volatile WorldStorage storage;

    private StorageSwitch() {}

    /** Called from the storage's constructor. */
    public static void track(WorldStorage created) {
        storage = created;
    }

    /** The file Missions uses for a world: the same path its own code builds. */
    public static File fileFor(MinecraftServer server) {
        return new File(server.getWorldPath(LevelResource.ROOT).toFile(), "missions/mission_data.nbt");
    }

    /** Called as a server is about to start, before any player joins. */
    public static void onServerAboutToStart(MinecraftServer server) {
        WorldStorage current = storage;
        if (current == null) return; // first world this session: Missions reads this world's file itself
        File file = fileFor(server);
        if (current.missionsPaths$switchTo(file)) {
            LOG.info("[missions_paths] Missions data now read from and saved to {}", file);
        }
    }
}
