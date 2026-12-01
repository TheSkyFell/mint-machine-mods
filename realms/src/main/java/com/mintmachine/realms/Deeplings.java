package com.mintmachine.realms;

import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

/**
 * Deeplings in the Deep Ocean. Cataclysm spawns its Deeplings (Deepling, Angler, Brute, Priest, Warlock) and the Coral
 * Golem naturally only in the biomes of the cataclysm:deeplings_spawn tag: the four vanilla deep ocean biomes. The Deep
 * Ocean dimension uses the five shallow ocean biomes instead, so kubejs/data/cataclysm/tags/worldgen/biome/
 * deeplings_spawn.json adds those. Biomes are shared with the Overworld's oceans, so natural spawns (and spawns while
 * chunks generate) of these mobs in the five added biomes are stopped everywhere except the Deep Ocean. Deep-biome
 * spawns, spawners, spawn eggs and commands are left alone. Was deep_ocean_deeplings.js.
 */
final class Deeplings {
    private Deeplings() {}

    static final Set<String> MOBS = Set.of("cataclysm:deepling", "cataclysm:deepling_angler", "cataclysm:deepling_brute",
            "cataclysm:deepling_priest", "cataclysm:deepling_warlock", "cataclysm:coral_golem");
    static final Set<String> ADDED_BIOMES = Set.of("minecraft:frozen_ocean", "minecraft:cold_ocean", "minecraft:ocean",
            "minecraft:lukewarm_ocean", "minecraft:warm_ocean");

    static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION) return;
        if (!MOBS.contains(BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()).toString())) return;
        if (event.getLevel().getLevel().dimension().location().equals(Realm.OCEAN.dimension)) return;
        // The spawn's own level (a world-gen region while chunks generate), so the chunk needn't be loaded
        BlockPos pos = BlockPos.containing(event.getX(), event.getY(), event.getZ());
        boolean added = event.getLevel().getBiome(pos).unwrapKey().map(k -> ADDED_BIOMES.contains(k.location().toString())).orElse(false);
        if (!added) return;
        event.setSpawnCancelled(true);
        event.setCanceled(true);
    }
}
