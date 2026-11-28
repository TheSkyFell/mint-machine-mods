package com.mintmachine.aerofixes;

import net.neoforged.neoforge.common.ModConfigSpec;

/** config/mintmachine_aerofixes-common.toml */
final class AeroFixesConfig {
    private AeroFixesConfig() {}

    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue TELEPORT_GUARD;
    static final ModConfigSpec.BooleanValue RESCUE_STRANDED;
    static final ModConfigSpec.BooleanValue CHORUS_STAFF_TRAIL;
    static final ModConfigSpec.BooleanValue CREATE_TELEPORTERS;
    static final ModConfigSpec.BooleanValue DROP_GUARD;
    static final ModConfigSpec.BooleanValue DEFERRED_COLLISIONS;
    static final ModConfigSpec.BooleanValue DISASSEMBLY_CHECK;
    static final ModConfigSpec.BooleanValue PORTABLE_ENGINE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("ships");
        DROP_GUARD = b.comment(
                        "Building or taking apart a ship doesn't drop the contents of its blocks (Item Drains, Table Cloths, engines' fuel, ...)",
                        "at their old places, which duplicated them")
                .define("dropGuard", true);
        DEFERRED_COLLISIONS = b.comment(
                        "A ship that smashes leaves, crops, melons, ice or TNT breaks them after the physics step instead of during it,",
                        "which froze the server")
                .define("deferredCollisions", true);
        DISASSEMBLY_CHECK = b.comment(
                        "The Physics Assembler refuses to take a ship apart where blocks with a collision shape or a block entity",
                        "(chests, machines, walls, End portals) are in the way, instead of overwriting them")
                .define("disassemblyCheck", true);
        PORTABLE_ENGINE = b.comment(
                        "A Portable Engine broken for turning against its network stays broken (it used to put itself back after dropping,",
                        "which duplicated it)")
                .define("portableEngine", true);
        b.pop();
        b.push("teleports");
        TELEPORT_GUARD = b.comment(
                        "Teleports aimed at a block on a ship (Relics' Chorus Staff, for example) land on the ship instead of in the void,",
                        "and a teleport to a ship that isn't loaded doesn't happen at all")
                .define("guard", true);
        RESCUE_STRANDED = b.comment(
                        "A player saved inside the ships' storage area (about 20 million blocks out) is moved to the world spawn when they join.",
                        "Loading a player there makes the server generate terrain out there, which crashes it")
                .define("rescueStranded", true);
        b.pop();
        b.push("relics");
        CHORUS_STAFF_TRAIL = b.comment(
                        "Skip the Chorus Staff's particle trail when its ends are more than 512 blocks apart. Aimed at a ship, the trail",
                        "ran to the ship's stored position about 20 million blocks away and froze the server")
                .define("chorusStaffTrail", true);
        b.pop();
        b.push("createTeleporters");
        CREATE_TELEPORTERS = b.comment(
                        "The Quantum Linker can be aimed at a block on a ship, and an entity teleporter's range counts world distance",
                        "when the teleporter or its target is on a ship (it used to see ships as 20 million blocks away)")
                .define("shipLinks", true);
        b.pop();
        SPEC = b.build();
    }

    static boolean createTeleporters() {
        return get(CREATE_TELEPORTERS);
    }

    static boolean dropGuard() {
        return get(DROP_GUARD);
    }

    static boolean deferredCollisions() {
        return get(DEFERRED_COLLISIONS);
    }

    static boolean disassemblyCheck() {
        return get(DISASSEMBLY_CHECK);
    }

    static boolean portableEngine() {
        return get(PORTABLE_ENGINE);
    }

    static boolean teleportGuard() {
        return get(TELEPORT_GUARD);
    }

    static boolean rescueStranded() {
        return get(RESCUE_STRANDED);
    }

    static boolean chorusStaffTrail() {
        return get(CHORUS_STAFF_TRAIL);
    }

    private static boolean get(ModConfigSpec.BooleanValue value) {
        try {
            return value.get();
        } catch (IllegalStateException notLoadedYet) {
            return true;
        }
    }
}
