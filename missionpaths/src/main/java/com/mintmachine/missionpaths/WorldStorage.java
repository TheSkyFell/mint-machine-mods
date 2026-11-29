package com.mintmachine.missionpaths;

import java.io.File;

/**
 * Added to Missions' DataStorage by {@link com.mintmachine.missionpaths.mixin.DataStorageFileMixin}, so the data can
 * follow the world that is running.
 */
public interface WorldStorage {
    /** The file the data in memory was read from, and is saved to. */
    File missionsPaths$file();

    /**
     * Drops the data in memory and reads {@code file} instead (an empty start if it doesn't exist yet). Does nothing if
     * the data already comes from that file.
     *
     * @return whether the data was switched
     */
    boolean missionsPaths$switchTo(File file);
}
