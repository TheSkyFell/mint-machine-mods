package com.mintmachine.magic.twilight;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mintmachine.magic.MagicBalance;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.loading.FMLPaths;
import velrondevs.botania.api.mana.ManaPool;

/**
 * The extra price of a Twilight Forest portal (owner, 12-01: the portal comes after the Gaia Guardian). Twilight Forest
 * itself checks the pool, that every block on its rim carries a plant from {@code twilightforest:portal/decoration}
 * (the pack's tag file lists only late Botania flowers) and that the thrown item is in
 * {@code twilightforest:portal/activator} (the pack's Twilight Key). Just before it uses up the key, the mixin asks this
 * class, which also wants:
 * <ul>
 * <li>at least {@code min_flower_kinds} different flowers on the rim (a floating flower counts as its flower);</li>
 * <li>{@code mana_cost} mana in Mana Pools within {@code pool_radius} blocks of the key, which it then takes.</li>
 * </ul>
 * If either is short, nothing happens (the key stays in the water) and the thrower is told what is missing. Settings in
 * config/mintmachine_magic/twilight_portal.json (written on first use); 0 turns a rule off.
 */
public final class TwilightPortal {
    private TwilightPortal() {}

    record Settings(long manaCost, int poolRadius, int minFlowerKinds) {}

    static final Settings DEFAULTS = new Settings(1_000_000, 8, 4);
    /** Twilight Forest's own limit on a pool's size (maxPortalSize, default 64); a little room above it. */
    private static final int MAX_POOL = 256;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static Settings settings;

    static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(MagicBalance.MOD_ID).resolve("twilight_portal.json");
    }

    static synchronized Settings settings() {
        if (settings != null) return settings;
        Path path = file();
        settings = DEFAULTS;
        try {
            if (Files.exists(path)) {
                try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                    JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
                    settings = new Settings(
                            o.has("mana_cost") ? o.get("mana_cost").getAsLong() : DEFAULTS.manaCost(),
                            o.has("pool_radius") ? o.get("pool_radius").getAsInt() : DEFAULTS.poolRadius(),
                            o.has("min_flower_kinds") ? o.get("min_flower_kinds").getAsInt() : DEFAULTS.minFlowerKinds());
                }
            } else {
                JsonObject o = new JsonObject();
                o.addProperty("_about", "Twilight Forest portal, on top of Twilight Forest's own rules: the key is the "
                        + "item tag twilightforest:portal/activator and the rim plants the block tag twilightforest:portal/decoration "
                        + "(both in kubejs/data/twilightforest/tags). mana_cost: mana taken from Mana Pools within pool_radius "
                        + "blocks of the thrown key (a full pool holds 1,000,000). min_flower_kinds: different flowers on the rim "
                        + "(a floating flower counts as its flower). 0 turns a rule off. Restart after editing.");
                o.addProperty("mana_cost", DEFAULTS.manaCost());
                o.addProperty("pool_radius", DEFAULTS.poolRadius());
                o.addProperty("min_flower_kinds", DEFAULTS.minFlowerKinds());
                Files.createDirectories(path.getParent());
                try (Writer w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    GSON.toJson(o, w);
                }
            }
        } catch (Exception e) {
            MagicBalance.LOG.error("[Magic Balance] {} can't be read ({}); using the pack's values", path, e.toString());
            settings = DEFAULTS;
        }
        return settings;
    }

    /**
     * Called by the mixin just before Twilight Forest uses up the key and lights the pool at {@code pos}. True lets it
     * go ahead (the mana has then been taken); false stops it.
     */
    public static boolean allow(Level level, BlockPos pos, @Nullable Player player) {
        if (level.isClientSide()) return true;
        try {
            Settings s = settings();
            List<BlockPos> rim = rim(level, pos);
            if (s.minFlowerKinds() > 0) {
                List<String> flowers = new ArrayList<>();
                for (BlockPos p : rim) flowers.add(BuiltInRegistries.BLOCK.getKey(level.getBlockState(p.above()).getBlock()).toString());
                int kinds = TwilightRules.kinds(flowers);
                if (kinds < s.minFlowerKinds()) {
                    tell(player, "The portal wants at least " + s.minFlowerKinds() + " different flowers around the pool (" + kinds + " now).");
                    return false;
                }
            }
            if (s.manaCost() > 0) {
                List<ManaPool> pools = pools(level, pos, s.poolRadius());
                int[] mana = new int[pools.size()];
                long have = 0;
                for (int i = 0; i < mana.length; i++) have += mana[i] = Math.max(0, pools.get(i).getCurrentMana());
                int[] take = TwilightRules.drain(mana, s.manaCost());
                if (take == null) {
                    tell(player, String.format("The portal needs %,d mana in Mana Pools within %d blocks (%,d there).",
                            s.manaCost(), s.poolRadius(), have));
                    return false;
                }
                for (int i = 0; i < take.length; i++) if (take[i] > 0) pools.get(i).receiveMana(-take[i]);
            }
            MagicBalance.LOG.info("[Magic Balance] Twilight Forest portal lit at {} in {}{} ({} mana taken)", pos,
                    level.dimension().location(), player == null ? "" : " by " + player.getGameProfile().getName(), s.manaCost());
            return true;
        } catch (RuntimeException e) {
            // Never stop a portal over a bug here; say so in the log instead
            MagicBalance.LOG.error("[Magic Balance] Twilight Forest portal check failed at {}; letting it open", pos, e);
            return true;
        }
    }

    /**
     * The blocks around the pool (the ones Twilight Forest wants a plant on): the pool is every block in the same state
     * as the one at {@code pos} joined to it sideways, as Twilight Forest walks it.
     */
    static List<BlockPos> rim(Level level, BlockPos pos) {
        BlockState water = level.getBlockState(pos);
        Set<BlockPos> pool = new HashSet<>();
        Set<BlockPos> rim = new HashSet<>();
        ArrayDeque<BlockPos> todo = new ArrayDeque<>();
        pool.add(pos.immutable());
        todo.add(pos.immutable());
        while (!todo.isEmpty() && pool.size() <= MAX_POOL) {
            BlockPos p = todo.poll();
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos n = p.relative(d);
                if (pool.contains(n) || rim.contains(n)) continue;
                if (level.getBlockState(n) == water) {
                    pool.add(n);
                    todo.add(n);
                } else {
                    rim.add(n);
                }
            }
        }
        return new ArrayList<>(rim);
    }

    /** Mana Pools within {@code radius} blocks, fullest first. */
    static List<ManaPool> pools(Level level, BlockPos pos, int radius) {
        List<ManaPool> out = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))) {
            if (!level.isLoaded(p)) continue;
            BlockEntity be = level.getBlockEntity(p);
            if (be instanceof ManaPool pool) out.add(pool);
        }
        out.sort(Comparator.comparingInt(ManaPool::getCurrentMana).reversed());
        return out;
    }

    private static void tell(@Nullable Player player, String text) {
        if (player != null) player.displayClientMessage(Component.literal(text).withStyle(ChatFormatting.LIGHT_PURPLE), true);
    }
}
