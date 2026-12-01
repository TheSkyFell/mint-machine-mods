package com.mintmachine.missionpaths;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import com.mojang.logging.LogUtils;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import org.slf4j.Logger;

/**
 * Two half-width buttons in the pause menu (Esc), side by side like Advancements and Statistics: "Missions" opens the
 * Missions mod's mission screen (the H key's), and "Guide" opens the BRNQuest quest book (its key, J by default). The
 * pair takes the place of "Save and Quit to Title" / "Disconnect", which moves down a row; if that isn't found, the
 * pair goes under the lowest button, or in the top-left corner if there's no room. With only one of the two mods, its
 * button gets the whole row. Both mods are reached by name, so neither is needed to build or run this. Turned off with
 * {@code pauseMenuButtons} in config/missions_paths-client.toml. Ported from the pack's missions_pause_button.js.
 */
final class PauseButtons {
    private PauseButtons() {}

    private static final Logger LOG = LogUtils.getLogger();
    private static final int ROW = 24;  // vanilla pause-menu row spacing
    private static final int GAP = 8;   // vanilla gap between two half-width buttons (98 + 8 + 98 = 204)
    private static final List<String> QUIT_KEYS = List.of("menu.returnToMenu", "menu.disconnect");

    private record Spec(String label, String tooltip, Runnable action) {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ScreenEvent.Init.Post.class, PauseButtons::onScreenInit);
    }

    private static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof PauseScreen screen) || !screen.showsPauseMenu()) return;
        if (!ClientConfig.pauseMenuButtons()) return;
        List<Spec> specs = specs();
        if (specs.isEmpty()) return;
        List<AbstractWidget> widgets = new ArrayList<>();
        for (GuiEventListener l : event.getListenersList()) if (l instanceof AbstractWidget w) widgets.add(w);
        if (widgets.isEmpty()) return;

        AbstractWidget quit = null;
        for (AbstractWidget w : widgets) {
            if (w.getMessage().getContents() instanceof TranslatableContents t && QUIT_KEYS.contains(t.getKey())) {
                quit = w;
                break;
            }
        }
        if (quit != null && quit.getY() + quit.getHeight() + ROW <= screen.height - 2) {
            int quitY = quit.getY();
            for (AbstractWidget w : widgets) if (w.getY() >= quitY) w.setY(w.getY() + ROW);
            addRow(event, specs, quit.getX(), quitY, quit.getWidth());
            return;
        }
        int bottom = 0;
        for (AbstractWidget w : widgets) bottom = Math.max(bottom, w.getY() + w.getHeight());
        if (bottom + 4 + 20 <= screen.height - 2) addRow(event, specs, screen.width / 2 - 102, bottom + 4, 204);
        else addRow(event, specs, 6, 6, 80 * specs.size() + (specs.size() - 1) * GAP);
    }

    private static List<Spec> specs() {
        List<Spec> specs = new ArrayList<>();
        if (ModList.get().isLoaded("missions")) {
            specs.add(new Spec("Missions", "Your weekly missions (also opens with H)", PauseButtons::openMissions));
        }
        if (ModList.get().isLoaded("brnquest") && brnQuest() != null) {
            String key = guideKey();
            specs.add(new Spec("Guide", "The quest book" + (key.isEmpty() ? "" : " (also opens with " + key + ")"), PauseButtons::openGuide));
        }
        return specs;
    }

    private static void addRow(ScreenEvent.Init.Post event, List<Spec> specs, int x, int y, int width) {
        if (specs.size() == 1) {
            event.addListener(button(specs.get(0), x, y, width));
            return;
        }
        int half = (width - GAP) / 2;
        event.addListener(button(specs.get(0), x, y, half));
        event.addListener(button(specs.get(1), x + width - half, y, half));
    }

    private static Button button(Spec s, int x, int y, int width) {
        return Button.builder(Component.literal(s.label()), b -> s.action().run()).bounds(x, y, width, 20)
                .tooltip(Tooltip.create(Component.literal(s.tooltip()))).build();
    }

    // ------------------------------------------------------------------------------------------------ Missions
    private static void openMissions() {
        Minecraft mc = Minecraft.getInstance();
        try {
            Class<?> c = Class.forName("com.kryeit.client.screen.MissionScreen");
            mc.setScreen((Screen) c.getDeclaredConstructor().newInstance());
            return;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LOG.warn("[missions_paths] Could not open the mission screen directly ({}); asking the server", e.toString());
        }
        // Fallback: the server's /missions command sends the player the same screen
        if (mc.player != null) mc.player.connection.sendCommand("missions");
    }

    // ------------------------------------------------------------------------------------------------ BRNQuest
    private static Object[] brn; // {requestOpen method, ClientQuestState.get, revision}, or an empty array if missing

    /**
     * BRNQuest's key handler sends an "open" request with the book revision the player has
     * (BrnQuestNetwork.requestOpen(ClientQuestState.get().revision())); the button does the same.
     */
    private static Object[] brnQuest() {
        if (brn == null) {
            try {
                Class<?> network = Class.forName("yourscraft.jasdewstarfield.brnquest.network.BrnQuestNetwork");
                Class<?> state = Class.forName("yourscraft.jasdewstarfield.brnquest.client.ClientQuestState");
                Method get = state.getMethod("get");
                Method revision = get.getReturnType().getMethod("revision");
                Method request = null;
                for (Method m : network.getMethods()) {
                    if (m.getName().equals("requestOpen") && m.getParameterCount() == 1) request = m;
                }
                if (request == null) throw new NoSuchMethodException("BrnQuestNetwork.requestOpen");
                brn = new Object[] {request, get, revision};
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                LOG.error("[missions_paths] BRNQuest classes not found; the Guide button is left out: {}", e.toString());
                brn = new Object[0];
            }
        }
        return brn.length == 0 ? null : brn;
    }

    private static void openGuide() {
        Object[] b = brnQuest();
        if (b == null) return;
        try {
            // Close the pause menu first: in singleplayer the paused integrated server doesn't handle the request
            // until the game runs again. The book then opens on the next tick, as with its key.
            Minecraft.getInstance().setScreen(null);
            Object state = ((Method) b[1]).invoke(null);
            ((Method) b[0]).invoke(null, ((Method) b[2]).invoke(state));
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOG.error("[missions_paths] Could not open the quest book: {}", e.toString());
        }
    }

    /** The key bound to BRNQuest's "open book" (J unless changed), for the tooltip; "" if unbound. */
    private static String guideKey() {
        for (KeyMapping k : Minecraft.getInstance().options.keyMappings) {
            if (k.getName().equals("key.brnquest.open")) return k.isUnbound() ? "" : k.getTranslatedKeyMessage().getString();
        }
        return "J";
    }
}
