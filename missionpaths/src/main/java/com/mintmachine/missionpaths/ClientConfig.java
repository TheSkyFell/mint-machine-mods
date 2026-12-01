package com.mintmachine.missionpaths;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/missions_paths-client.toml */
final class ClientConfig {
    private ClientConfig() {}

    static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue PAUSE_MENU_BUTTONS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        PAUSE_MENU_BUTTONS = b.comment("Add \"Missions\" (the Missions mod's screen) and \"Guide\" (the BRNQuest quest book, if installed) "
                + "buttons to the pause menu, in place of \"Save and Quit to Title\", which moves down a row.")
                .define("pauseMenuButtons", true);
        SPEC = b.build();
    }

    static boolean pauseMenuButtons() {
        try {
            return PAUSE_MENU_BUTTONS.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }
}
