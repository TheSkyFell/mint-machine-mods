package com.mintmachine.realms;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;

/** Finding, checking and building portal frames. Blocks are looked up by id, so no portal mod is needed to load this. */
public final class PortalShapes {
    private PortalShapes() {}

    /**
     * A lit portal: its lower corner (lowest along its axis, then lowest Y: the corner BBL Portals pairs by), its axis
     * (X or Z), its size, and which of the pack's portals its frame belongs to (null for none).
     */
    public record Rect(BlockPos corner, Direction.Axis axis, int w, int h, Realm realm) {}

    public static Block block(ResourceLocation id) {
        return BuiltInRegistries.BLOCK.containsKey(id) ? BuiltInRegistries.BLOCK.get(id) : Blocks.AIR;
    }

    static boolean is(Level level, int x, int y, int z, Block block) {
        return level.getBlockState(new BlockPos(x, y, z)).is(block);
    }

    public static Direction.Axis axisOf(BlockState state) {
        for (Property<?> p : state.getProperties()) {
            if (p.getName().equals("axis")) return "z".equalsIgnoreCase(String.valueOf(state.getValue(p))) ? Direction.Axis.Z : Direction.Axis.X;
        }
        return Direction.Axis.X;
    }

    static BlockState withAxis(BlockState state, Direction.Axis axis) {
        Property<?> p = state.getBlock().getStateDefinition().getProperty("axis");
        return p == null ? state : withValue(state, p, axis.getName());
    }

    private static <T extends Comparable<T>> BlockState withValue(BlockState state, Property<T> p, String value) {
        return p.getValue(value).map(v -> state.setValue(p, v)).orElse(state);
    }

    /** The lit portal of this portal block that contains pos, or null. */
    public static Rect rect(Level level, BlockPos pos, Block portal) {
        BlockState s = level.getBlockState(pos);
        if (!s.is(portal) || portal == Blocks.AIR) return null;
        Direction.Axis axis = axisOf(s);
        int ax = axis == Direction.Axis.X ? 1 : 0, az = axis == Direction.Axis.Z ? 1 : 0;
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        for (int n = 0; n < 21 && is(level, x - ax, y, z - az, portal); n++) {
            x -= ax;
            z -= az;
        }
        for (int n = 0; n < 21 && is(level, x, y - 1, z, portal); n++) y--;
        int w = 1, h = 1;
        while (w < 21 && is(level, x + w * ax, y, z + w * az, portal)) w++;
        while (h < 21 && is(level, x, y + h, z, portal)) h++;
        return new Rect(new BlockPos(x, y, z), axis, w, h, Realm.ofFrame(level.getBlockState(new BlockPos(x, y - 1, z)).getBlock()));
    }

    /** A portal block of this kind touching the entity, or null. */
    public static Rect rectNear(Entity entity, Block portal) {
        Level level = entity.level();
        BlockPos at = entity.blockPosition();
        for (int dy = 0; dy <= 2; dy++)
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = at.offset(dx, dy, dz);
                    if (level.getBlockState(p).is(portal)) return rect(level, p, portal);
                }
        return null;
    }

    /**
     * Whether there's a complete frame of this realm around the opening whose lower corner is (x, y, z) along this
     * axis: the opening (air or portal blocks) at least 2 wide and 3 tall, edged all round by frame blocks (corners not
     * needed), the same test BBL Portals uses.
     */
    static boolean frame(Level level, Realm realm, Block portal, int x, int y, int z, Direction.Axis axis) {
        Block frame = realm.frameBlock();
        int ax = axis == Direction.Axis.X ? 1 : 0, az = axis == Direction.Axis.Z ? 1 : 0;
        int w = 0, h = 0;
        while (w < 21 && open(level, portal, x + w * ax, y, z + w * az)) w++;
        while (h < 21 && open(level, portal, x, y + h, z)) h++;
        if (w < 2 || h < 3 || !is(level, x + w * ax, y, z + w * az, frame) || !is(level, x, y + h, z, frame)) return false;
        for (int a = 0; a < w; a++) {
            if (!is(level, x + a * ax, y - 1, z + a * az, frame) || !is(level, x + a * ax, y + h, z + a * az, frame)) return false;
            for (int j = 0; j < h; j++) if (!open(level, portal, x + a * ax, y + j, z + a * az)) return false;
        }
        for (int j = 0; j < h; j++) {
            if (!is(level, x - ax, y + j, z - az, frame) || !is(level, x + w * ax, y + j, z + w * az, frame)) return false;
        }
        return true;
    }

    private static boolean open(Level level, Block portal, int x, int y, int z) {
        BlockState s = level.getBlockState(new BlockPos(x, y, z));
        return s.isAir() || s.is(portal);
    }

    /** An existing portal of this realm with its lower corner at pos, lit or just framed: its axis, or null. */
    static Direction.Axis portalAt(Level level, Realm realm, Block portal, BlockPos pos) {
        BlockState s = level.getBlockState(pos);
        if (s.is(portal)) {
            Direction.Axis axis = axisOf(s);
            return frame(level, realm, portal, pos.getX(), pos.getY(), pos.getZ(), axis) ? axis : null;
        }
        if (frame(level, realm, portal, pos.getX(), pos.getY(), pos.getZ(), Direction.Axis.X)) return Direction.Axis.X;
        if (frame(level, realm, portal, pos.getX(), pos.getY(), pos.getZ(), Direction.Axis.Z)) return Direction.Axis.Z;
        return null;
    }

    /** Fills the inside of a frame whose lower corner is pos with portal blocks (anything already lit is kept). */
    static void light(Level level, Block portal, BlockPos pos, Direction.Axis axis) {
        int ax = axis == Direction.Axis.X ? 1 : 0, az = axis == Direction.Axis.Z ? 1 : 0;
        BlockState lit = withAxis(portal.defaultBlockState(), axis);
        for (int a = 0; a < 21 && open(level, portal, pos.getX() + a * ax, pos.getY(), pos.getZ() + a * az); a++)
            for (int h = 0; h < 21; h++) {
                BlockPos p = new BlockPos(pos.getX() + a * ax, pos.getY() + h, pos.getZ() + a * az);
                BlockState s = level.getBlockState(p);
                if (!s.isAir() && !s.is(portal)) break;
                if (s.isAir()) level.setBlock(p, lit, 2);
            }
    }

    /**
     * Height of the first free block above the ground or water at (x, z); the bottom of the world over the void. The
     * chunk is loaded (generated if new) first: for a chunk that isn't loaded, getHeight returns the bottom of the world.
     */
    public static int surface(Level level, int x, int z) {
        level.getChunk(x >> 4, z >> 4);
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    /**
     * A 2x3 portal with its lower corner at pos: frame, a 6x5 floor under it (only where there is nothing solid), a
     * block of headroom on both sides, and a lantern.
     */
    static void build(Level level, Realm realm, Block portal, BlockPos pos, Direction.Axis axis) {
        Block floor = level.dimension().location().equals(Realm.HOME) ? Blocks.SPRUCE_PLANKS : realm.floor;
        BlockState frame = realm.frameBlock().defaultBlockState();
        for (int a = -2; a <= 3; a++)
            for (int p = -2; p <= 2; p++) {
                BlockPos b = at(pos, axis, a, p, -1);
                if (level.getBlockState(b).canBeReplaced()) level.setBlock(b, floor.defaultBlockState(), 3);
            }
        for (int a = 0; a <= 1; a++)
            for (int p = -1; p <= 1; p++)
                for (int h = 0; h <= 2; h++) level.setBlock(at(pos, axis, a, p, h), Blocks.AIR.defaultBlockState(), 3);
        for (int a = -1; a <= 2; a++) {
            level.setBlock(at(pos, axis, a, 0, -1), frame, 3);
            level.setBlock(at(pos, axis, a, 0, 3), frame, 3);
        }
        for (int h = 0; h <= 2; h++) {
            level.setBlock(at(pos, axis, -1, 0, h), frame, 3);
            level.setBlock(at(pos, axis, 2, 0, h), frame, 3);
        }
        light(level, portal, pos, axis);
        BlockPos lamp = at(pos, axis, -2, -2, 0);
        if (level.getBlockState(lamp).isAir()) level.setBlock(lamp, Blocks.LANTERN.defaultBlockState(), 3);
    }

    /** The block a along the portal, p across it and h up from its lower corner. */
    private static BlockPos at(BlockPos corner, Direction.Axis axis, int a, int p, int h) {
        return axis == Direction.Axis.X ? corner.offset(a, h, p) : corner.offset(p, h, a);
    }

    /** Is there a portal block of this kind around a portal built at pos? */
    static boolean portalNear(Level level, Block portal, int x, int y, int z) {
        for (int dx = -5; dx <= 6; dx++)
            for (int dz = -5; dz <= 6; dz++)
                for (int dy = -1; dy <= 4; dy++) if (is(level, x + dx, y + dy, z + dz, portal)) return true;
        return false;
    }
}
