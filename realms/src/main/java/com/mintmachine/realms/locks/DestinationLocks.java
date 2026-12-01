package com.mintmachine.realms.locks;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mintmachine.realms.MintMachineRealms;
import com.mintmachine.realms.locks.LockRules.Lock;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

/**
 * The destination locks (owner, 12-01): a player needs a given advancement before a Northstar rocket or a Waystones
 * teleport takes them to a dimension. The table is config/mintmachine_realms/destination_locks.json, written with the
 * pack's defaults on first use and read on both sides (the waystone list is drawn on the player's side).
 */
public final class DestinationLocks {
    private DestinationLocks() {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static volatile Map<String, Lock> locks = Map.of();
    private static final Set<String> warnedMissing = new HashSet<>();

    static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(MintMachineRealms.MOD_ID).resolve("destination_locks.json");
    }

    /** Reads the table (writing the defaults first if there is no file). */
    public static synchronized void load() {
        Path path = file();
        try {
            JsonObject root;
            if (Files.exists(path)) {
                try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    root = JsonParser.parseReader(r).getAsJsonObject();
                }
            } else {
                root = LockRules.defaults();
                Files.createDirectories(path.getParent());
                try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    GSON.toJson(root, w);
                }
            }
            List<String> errors = new ArrayList<>();
            Map<String, Lock> all = LockRules.parse(root, errors);
            for (String e : errors) MintMachineRealms.LOG.warn("[Realms] destination_locks.json: {}", e);
            locks = Map.copyOf(LockRules.present(all, ns -> ModList.get().isLoaded(ns)));
            MintMachineRealms.LOG.info("[Realms] Destination locks: {} of {} entries in use", locks.size(), all.size());
        } catch (Exception e) {
            locks = Map.of();
            MintMachineRealms.LOG.error("[Realms] Could not read {}: no destination locks", path, e);
        }
    }

    public static Optional<Lock> lockFor(ResourceKey<Level> dimension) {
        return dimension == null ? Optional.empty() : Optional.ofNullable(locks.get(dimension.location().toString()));
    }

    /** Players in creative or spectator mode are never stopped (Waystones' own rule for its costs). */
    static boolean exempt(Player player) {
        return player.isCreative() || player.isSpectator();
    }

    /** Whether the player may go to this dimension. */
    public static boolean allowed(Player player, ResourceKey<Level> dimension) {
        Optional<Lock> lock = lockFor(dimension);
        return lock.isEmpty() || has(player, lock.get());
    }

    public static boolean has(Player player, Lock lock) {
        if (exempt(player)) return true;
        ResourceLocation id = ResourceLocation.parse(lock.advancement());
        if (player instanceof ServerPlayer sp) {
            AdvancementHolder holder = sp.server.getAdvancements().get(id);
            if (holder == null) {
                // The advancement doesn't exist (a data pack is missing): don't lock anyone out
                synchronized (warnedMissing) {
                    if (warnedMissing.add(lock.advancement())) {
                        MintMachineRealms.LOG.warn("[Realms] Advancement {} (lock on {}) doesn't exist: not locking", id, lock.dimension());
                    }
                }
                return true;
            }
            return sp.getAdvancements().getOrStartProgress(holder).isDone();
        }
        if (player.level().isClientSide()) return com.mintmachine.realms.locks.client.ClientLocks.has(id);
        return true;
    }

    /** "Locked: needs Set foot on the Moon" */
    public static MutableComponent needs(Lock lock) {
        return Component.translatableWithFallback("mintmachine_realms.lock.needs", "Locked: needs %s", lock.label());
    }
}
