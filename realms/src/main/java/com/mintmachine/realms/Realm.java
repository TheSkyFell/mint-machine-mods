package com.mintmachine.realms;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** The pack's two dimensions with portals of their own, and the names of everything else the portals touch. */
public enum Realm {
    OCEAN("create:copper_casing", "kubejs:ocean_key", "mintmachine:deep_ocean", "the Deep Ocean", Blocks.SPRUCE_PLANKS, 0x2E9CCA),
    SKY("create:brass_casing", "kubejs:sky_key", "mintmachine:sky_islands", "the Sky Islands", Blocks.SMOOTH_STONE, 0xF2C14E);

    /** Every BBL portal is this one block; the frame under it says which portal it is. */
    public static final ResourceLocation PORTAL = ResourceLocation.parse("portals:custom_portal");
    /** Create: Dimension's Steamworks Realm (2.0.0): its own portal block and dimension. */
    public static final ResourceLocation STEAMWORKS_PORTAL = ResourceLocation.parse("create_dimension:steamworks_realm_portal");
    public static final ResourceLocation STEAMWORKS = ResourceLocation.parse("create_dimension:steamworks_realm");
    public static final ResourceLocation HOME = ResourceLocation.parse("minecraft:overworld");
    public static final ResourceLocation HOMEWARD_COMPASS = ResourceLocation.parse("kubejs:homeward_compass");

    public final ResourceLocation frame, key, dimension;
    public final String displayName;
    /** The floor under a portal built in this dimension (in the Overworld it's spruce planks). */
    public final Block floor;
    public final int tint;

    Realm(String frame, String key, String dimension, String displayName, Block floor, int tint) {
        this.frame = ResourceLocation.parse(frame);
        this.key = ResourceLocation.parse(key);
        this.dimension = ResourceLocation.parse(dimension);
        this.displayName = displayName;
        this.floor = floor;
        this.tint = tint;
    }

    public Block frameBlock() {
        return BuiltInRegistries.BLOCK.get(frame);
    }

    public static Realm ofFrame(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        for (Realm r : values()) if (r.frame.equals(id)) return r;
        return null;
    }

    public static Realm ofDimension(ResourceLocation dim) {
        for (Realm r : values()) if (r.dimension.equals(dim)) return r;
        return null;
    }

    public static Realm ofDimension(Level level) {
        return ofDimension(level.dimension().location());
    }

    /** The Deep Ocean, the Sky Islands or the Steamworks Realm: where the Homeward Compass works. */
    public static boolean isAway(Level level) {
        return ofDimension(level) != null || level.dimension().location().equals(STEAMWORKS);
    }
}
