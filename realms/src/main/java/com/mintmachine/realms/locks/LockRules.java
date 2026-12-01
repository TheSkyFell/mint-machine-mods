package com.mintmachine.realms.locks;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * The destination lock table without any Minecraft classes, so it can be tested on its own. A lock says which
 * advancement a player needs before a rocket (Northstar) or any Waystones teleport takes them to a dimension.
 */
public final class LockRules {
    private LockRules() {}

    /** One table entry: the advancement needed, and a short name for it in messages. */
    public record Lock(String dimension, String advancement, String label) {}

    private static final Pattern ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

    static boolean validId(String s) {
        return s != null && ID.matcher(s).matches();
    }

    /**
     * Reads {@code locks} from the file's root: each key is a dimension id, each value either an advancement id or
     * {@code {"advancement": id, "label": text}}. Keys starting with "_" are notes. A broken entry is skipped and
     * described in {@code errors}.
     */
    public static Map<String, Lock> parse(JsonObject root, List<String> errors) {
        Map<String, Lock> out = new LinkedHashMap<>();
        if (root == null || !root.has("locks") || !root.get("locks").isJsonObject()) {
            errors.add("no \"locks\" object");
            return out;
        }
        for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("locks").entrySet()) {
            String dim = e.getKey();
            if (dim.startsWith("_")) continue;
            if (!validId(dim)) {
                errors.add("not a dimension id: " + dim);
                continue;
            }
            String adv = null;
            String label = null;
            JsonElement v = e.getValue();
            if (v.isJsonPrimitive()) {
                adv = v.getAsString();
            } else if (v.isJsonObject()) {
                JsonObject o = v.getAsJsonObject();
                if (o.has("advancement")) adv = o.get("advancement").getAsString();
                if (o.has("label")) label = o.get("label").getAsString();
            }
            if (!validId(adv)) {
                errors.add(dim + ": not an advancement id: " + adv);
                continue;
            }
            out.put(dim, new Lock(dim, adv, label == null || label.isBlank() ? adv : label));
        }
        return out;
    }

    /**
     * Drops the entries whose dimension or advancement belongs to a mod that isn't installed (namespaces "minecraft"
     * and "mintmachine" always count as present): such a place can't be reached, or the advancement can't be earned.
     */
    public static Map<String, Lock> present(Map<String, Lock> locks, Predicate<String> modLoaded) {
        Map<String, Lock> out = new LinkedHashMap<>();
        for (Lock l : locks.values()) {
            if (loaded(l.dimension(), modLoaded) && loaded(l.advancement(), modLoaded)) out.put(l.dimension(), l);
        }
        return out;
    }

    private static boolean loaded(String id, Predicate<String> modLoaded) {
        String ns = id.substring(0, id.indexOf(':'));
        return ns.equals("minecraft") || ns.equals("mintmachine") || modLoaded.test(ns);
    }

    /** The table written on first use (owner, 12-01: "refer to our conversation on advancements"). */
    public static JsonObject defaults() {
        JsonObject root = new JsonObject();
        root.addProperty("_about", "Which advancement a player needs before a Northstar rocket or any Waystones teleport "
                + "(waystone, sharestone, warp plate, scroll, feather) takes them to a dimension. Key: dimension id. Value: "
                + "an advancement id, or {\"advancement\": id, \"label\": name shown in messages}. Rockets check the pilot "
                + "and every player inside the rocket. Waystones only does it with the line "
                + "\"[mintmachine_realms:destination_locked] mintmachine_realms:destination_lock()\" in warpRequirements "
                + "(config/waystones-common.toml). Players in creative are never stopped. Entries for mods that aren't "
                + "installed are skipped. Keep the client and server copies the same.");
        JsonObject locks = new JsonObject();
        lock(locks, "twilightforest:twilight_forest", "botania:main/gaia_guardian_kill", "Defeat the Gaia Guardian");
        String cleared = "mintmachine:space/cleared_for_launch";
        lock(locks, "northstar:earth_orbit", cleared, "Cleared for Launch");
        lock(locks, "northstar:moon", cleared, "Cleared for Launch");
        lock(locks, "northstar:mars", "northstar:one_small_step", "Set foot on the Moon");
        lock(locks, "northstar:mars_orbit", "northstar:one_small_step", "Set foot on the Moon");
        for (String p : new String[] {"mercury", "venus"}) {
            lock(locks, "northstar:" + p, "northstar:one_giant_leap", "Set foot on Mars");
            lock(locks, "northstar:" + p + "_orbit", "northstar:one_giant_leap", "Set foot on Mars");
        }
        root.add("locks", locks);
        return root;
    }

    private static void lock(JsonObject locks, String dim, String adv, String label) {
        JsonObject o = new JsonObject();
        o.addProperty("advancement", adv);
        o.addProperty("label", label);
        locks.add(dim, o);
    }
}
