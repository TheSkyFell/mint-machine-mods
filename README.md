# Mint & Machine companion mods

Companion mods for the **Create: Mint & Machine** modpack (NeoForge 1.21.1). The first four started as KubeJS scripts in the pack; the last four patch other mods, or Minecraft, with Mixin.

| Folder | Mod | Mod ID | Settings |
|---|---|---|---|
| `economy` | Create: Mint & Machine - Economy | `mintmachine_economy` | `config/mintmachine_economy/settings.json` |
| `combat` | Create: Mint & Machine - Combat Rebalance | `mintmachine_combat` | `config/mintmachine_combat.json` |
| `accelerators` | Botany Pots: Growth Accelerators | `botanypots_accelerators` | `config/botanypots_accelerators-common.toml` |
| `jetpack` | Create: Stuff 'N Additions Jetpack Curio Compat | `sa_jetpack_curio_compat` | none |
| `opacbridge` | Automated Logistics: OPAC Parties | `aal_opac_bridge` | none |
| `missionpaths` | Missions Paths | `missions_paths` | `config/missions/paths.json`, plus a `"path"` on each sub-mission in `config/missions/missions.json` |
| `aerofixes` | Create: Mint & Machine - Aeronautics Fixes | `mintmachine_aerofixes` | `config/mintmachine_aerofixes-common.toml` |
| `xaerocurios` | Xaero's Map Item Curios Compat | `xaero_map_item_curios` | none (the item is chosen in Xaero's own settings) |
| `claimward` | Thaumaturge OPAC Compat (was Claim Ward) | `claimward` | `claimward-server.toml` |
| `magic` | Create: Mint & Machine - Magic Balance | `mintmachine_magic` | `config/mintmachine_magic/forge_essences.json`, `config/mintmachine_magic/twilight_portal.json` |
| `botaniaars` | Botania & Ars Nouveau Balance | `botania_ars_balance` | `config/botania_ars_balance-common.toml` |
| `packtweaks` | Create: Mint & Machine - Pack Tweaks | `mintmachine_tweaks` | data files: `mintmachine_tweaks/recipe_edits/`, `mintmachine_tweaks/tag_edits/` (data), `mintmachine_tweaks/tooltips/` (assets) |
| `tooltipfixes` | Tooltip Thread Fixes | `tooltip_thread_fixes` | none |
| `realms` | Create: Mint & Machine - Realms | `mintmachine_realms` | none (ship portals can be switched off in AeroPortals' `travel_methods.disabled`: `mintmachine:portals`, `mintmachine:steamworks`) |

- **Economy:**
  - Villagers and wandering traders trade in Create: Numismatics coins.
  - Every item gets a Shipping Bin sell price, saved to `config/mintmachine_economy/shipping_prices.json`. The same mods and settings give the same prices in single player and on a server.
  - Things that don't stack and are worth less than 1 spur aren't bought, since the bin's smallest payout is a whole spur. Water, powder snow, lava and milk are priced at about the bucket or bottle they're in. Free-to-make items (Create packages, shopping lists, written schematics, half-made sequenced-assembly parts) and experience aren't sold.
  - A server sends its prices to each player who joins, so the bin's tooltips and accepted items match what the server pays.
  - Change is made for coins at villagers and shops, and a Bank Card in the offhand pays at villagers.
  - Golden and big Starcatcher fish sell for more.
  - Needs Numismatics and Shipping Bin. Create and Starcatcher are optional.
- **Combat Rebalance:** Netherite-benchmarked damage, armor, toughness and durability for Mystical Agriculture, Forbidden & Arcanus, Ars Elemental, Ars Technica, Create: Ironworks, Protection Pixel and Create Stuff 'N Additions / Netherite Additions gear.
- **Botania & Ars Nouveau Balance:**
  - Growth a Botania Agricarnation buys with mana earns no Ars Nouveau Agronomic Sourcelink Source. Otherwise 5 mana buys growth worth 20 Source, and Botania Revived's pool-to-Source link turns that into several times the mana spent. Crops still grow; natural growth still pays. `agricarnationGivesSource` turns it back on.
  - The Volcanic Sourcelink waits after each fuel item, for longer the more Source it gave: by default a quarter of the time a Botania Endoflame takes to burn the same fuel (a coal every 10 s, a lava bucket every ~2 minutes). Each item is still worth the same; `volcanicSpeedVsEndoflame` sets the pace, 0 turns it off. The wait is saved with the block. Items eaten from several stacks or pedestals at once add their waits together (1.0.1).
  - The Mycelial Sourcelink keeps half of each food's Source (`mycelialSourceShare`) and, after each food, waits as long as a Botania Gourmaryllis would take to make the same power from the same food (`mycelialSpeedVsGourmaryllis`; steak ~3.5 s, bread or a carrot ~2.7 s). Ars alone eats one food every 2 s from every stack and pedestal (1.1.0).
  - The Vitalic Sourcelink pays nothing for a while after each payout: (6 ticks per Source paid) / `vitalicSpeedVsEndoflame`, 15 s after a death by default, so one sourcelink earns at most ~800 Source a minute however fast a mob farm runs (1.1.0).
- **Pack Tweaks:** the pack's recipe, tag and tooltip tweaks, read from data files instead of KubeJS scripts.
  - Recipe edit files remove recipes and swap inputs or outputs before the game reads them; Java modules do the pack's recipe scans on the same pass.
  - Tag edit files add to any registry's tags as they load (`"@mod"` means every entry of a mod; `add_by_name` matches item names across listed mods; `min_members` drops small groups). Used for the food groups Almost Unified merges and the creative tabs JEI skips.
  - Puts Create Stuff 'N Additions' uncraftable items in `c:hidden_from_recipe_viewers`, adds the Chipped and Rechiseled workbenches back to JEI, gives Cataclysm's Ring of Grudged its bonus in the shared Curios ring slot, and adds gray tooltip lines from tooltip files (client).
- **Tooltip Thread Fixes** (client only): stops the creative-search crashes caused by mods whose tooltip code isn't safe the first time two threads run it (Applied Botanical Machinery, Create: Simulated, Curios with Relics, Botania Revived), by running each first use ahead of time on the main thread. Every mod is optional.
- **Realms:** the portals to the pack's Deep Ocean (Copper Casing frame, Ocean Key) and Sky Islands (Brass Casing frame, Sky Key), made with BBL Portals.
  - The first trip builds the portal on the other side and pairs the two: on a raft at the Deep Ocean's surface, on the island below or the nearest Sky Island (found from the dimension's `site_distance` density function), on the ground or a raft in the Overworld.
  - With AeroPortals, airships and submarines go through these portals and the Steamworks Realm portal (Create: Dimension) with their crew, and come out in front of the paired portal.
  - A player standing on a ship who reaches the portal before the ship does no longer goes alone: their own trip is stopped and the ship is sent through with everyone on it (1.0.1).
  - The Homeward Compass takes a player from the Deep Ocean, Sky Islands or Steamworks Realm back to where they left from (saved on each trip out; survives death).
  - Cataclysm's Deeplings and Coral Golem don't spawn naturally in the five shallow ocean biomes outside the Deep Ocean.
  - The keys and the compass are still KubeJS items (`kubejs:ocean_key`, `kubejs:sky_key`, `kubejs:homeward_compass`). BBL Portals, AeroPortals and Create: Dimension are optional.
  - **Destination locks (1.1.0):** `config/mintmachine_realms/destination_locks.json` says which advancement a player needs before going to a dimension. A Create: Northstar rocket doesn't launch while anyone inside lacks it (checked when the pilot presses launch, after Northstar's own checks; everyone aboard is told who needs what). Waystones applies it to every teleport (waystones, sharestones, warp plates, scrolls, Twinbound Feathers) through the line `"[mintmachine_realms:destination_locked] mintmachine_realms:destination_lock()"` in its `warpRequirements`: the list shows the entry greyed out with "Locked: needs ...". Creative players are never stopped; entries for mods that aren't installed are skipped. Also adds the advancements `mintmachine:space/cleared_for_launch` (granted by the pack's quest), `mintmachine:space/mercury` and `mintmachine:space/venus` (with Northstar). Northstar and Waystones are optional.
- **Magic Balance:** the pack's own magic choices: Hephaestus Forge values and tooltips for other schools' items, the recipes linking Forbidden & Arcanus and Thaumaturge to Botania, Create and Ars Nouveau, and (1.2.0) a harder Twilight Forest portal: besides Twilight Forest's own rules (the pack's tag files make the key a Twilight Key and the rim plants late Botania flowers), at least 4 different flowers on the rim and 1,000,000 mana from Mana Pools within 8 blocks, taken when it lights. Short of either, the key stays in the water and the thrower is told what's missing.
- **Growth Accelerators:**
  - Mystical Agriculture Growth Accelerators and Botania Agricarnations speed up Botany Pots.
  - Thaumaturge Lamps of Growth speed up pots within their 6-block reach too (1.0.2), each paying one of its charges per pot every 10 seconds. A lamp with a redstone signal or no charges left doesn't help.
  - Ars Nouveau Agronomic Sourcelinks get Source from pots.
  - The part of a pot's growth that Agricarnations pay for with mana earns no Agronomic Source (1.0.3; `agricarnationGivesSource` turns it back on). For crops in the world, see Botania & Ars Nouveau Balance.
- **Jetpack Curio Compat:**
  - Adds a Curios Tank slot.
  - Netherite Jetpack and Exoskeleton refuel from Stuff 'N Additions tanks.
  - The Netherite Jetpack flies from the Curios Body slot.
- **Automated Logistics: OPAC Parties:**
  - Create Aeronautics: Automated Logistics asks FTB Teams who is on whose team. Without FTB Teams, this answers from Open Parties and Claims parties instead: station, transponder and logistics terminal permissions, and per-team vehicle limits.
  - Does nothing when FTB Teams is installed.
  - Needs Automated Logistics 0.7.x (it patches that version's `FtbTeamsCompat`) and Open Parties and Claims 0.30 or later.
- **Missions Paths:**
  - Splits the Missions mod's 10 weekly missions between paths, 2 each of Create, Travel, Magic, Farming and Fishing by default, and keeps rerolls in a mission's own path.
  - A path with nothing left is filled from the others, so there are always 10. If anything goes wrong, or it's switched off in `paths.json`, the Missions mod picks as usual.
  - **Missions data per world (1.0.1):** Missions 0.5.2 fixes its save file to the first world opened in a game session. In single player, opening another world afterwards showed the first world's missions and saved into the first world's folder, and if that world had been deleted, the next save crashed the game. The data now follows the world that is starting, and saving recreates the missions folder if it's missing. Dedicated servers run one world, so nothing changes there.
  - Needs Missions 0.5.2 (it patches that version's `DataStorage`).
- **Aeronautics Fixes** (each fix can be switched off in its config):
  - **Drop guard:** building or taking apart a ship copies every block and then clears the old places, and blocks that drop their contents when removed (Item Drains, Table Cloths, Portable Engines' fuel, ...) duplicated them. Item and experience drops at the old places are discarded while Sable moves the blocks.
  - **Deferred collisions:** a ship hitting leaves, crops, melons, ice or TNT broke or primed the block from inside the physics step, which froze the server. The break now waits until the step has finished.
  - **Disassembly check:** the Physics Assembler refuses to take a ship apart where chests, machines, walls or other solid blocks are in the way, instead of overwriting them.
  - **Portable Engine:** an engine that Create breaks for turning against its network used to put itself back in the same tick (setting its "lit" state from a remembered block state), so it dropped and stayed. It now stays broken.
  - **Teleport guard:** a ship's blocks are stored far out in the world, in Sable's "plot grid", so anything that aims a player at a block on a ship (Relics' Chorus Staff, for example) gets a position out there. Sable 2.0.6 moves such positions onto the ship for two of the three ways a player is teleported, but not for `teleportTo(level, x, y, z, yaw, pitch)`, so the player landed in the void (Sable #1667). This moves the position onto the ship for all three, and stops the teleport, with a message, when the ship isn't loaded.
  - **Chorus Staff trail:** Relics' Chorus Staff draws a particle trail one point per block to where it was aimed. Aimed at a ship, that was about 20 million points, and the server froze. The trail is skipped when its ends are over 512 blocks apart (patches Relics 0.12.11; if a Relics update renames that code, the game logs a mixin error and carries on without this fix).
  - **Create Teleporters:** the Quantum Linker searched the world's blocks itself and looked straight through ships, and the entity teleporter's range check saw a ship as ~20 million blocks away. Now the linker can be aimed at a block on a ship, and the range counts world distance when the teleporter or its target is on a ship. Its teleport also called a Sable push/pop pair the wrong way round and left the player at the ship's stored position, which crashed the server; that pair is skipped (patches Create Teleporters Remastered 3.0.2).
  - **Stranded players:** a player saved inside the ships' storage area would crash the server on every join (terrain generation fails out there). Such a player is moved to the Overworld's world spawn as their data is read, and told why.
  - Needs Sable 2.0.x (2.0.6 or later).
- **Xaero's Map Item Curios Compat:**
  - Xaero's Minimap and World Map can need an item before they work (`minimap_item` and `map_item` in their settings), but they only look in the hotbar, off hand and armour. This makes the item count from any Curios slot too.
  - Client side. It changes nothing until one of those settings names an item. Written against Minimap 26.6.0 and World Map 1.47.0; if a Xaero update changes the check, the game logs a mixin error and the item counts from the hotbar, off hand and armour as before.
  - Needs Curios.
- **Thaumaturge OPAC Compat** (mod id `claimward`, formerly Claim Ward):
  - Land claimed with Open Parties and Claims is safe from Thaumaturge's taint. In a claimed chunk taint fibres can't grow and blocks can't be converted, no taint seed is planted (by budding, flux goo or flux outbreaks), tainted animals don't spread taint where they graze, taint bursts skip it, and the biome doesn't turn into Tainted Lands. Any claim counts, the server's included.
  - Hungry nodes can't eat blocks in claimed chunks. They still pull and hurt.
  - Each protection can be switched off in `claimward-server.toml`.
  - Server side (also needed in the client pack for single player). Written against Thaumaturge 1.1.1 and Open Parties and Claims 0.33.0. Every hook is optional: if a Thaumaturge update renames one, the game starts anyway and the log names the missing hook (`[claimward] Only 6 of 7 Thaumaturge hooks are in place (missing: ...)`). Without OPAC nothing counts as claimed.

## Building

```
./gradlew build
```

The jars land in each mod's `build/libs/`. GitHub Actions builds every push. The latest jars and build log are pushed to the `ci-output` branch, and are also attached to each run as an artifact.

All nine mods are MIT-licensed (`LICENSE`). Their plain-Java rules have unit tests (`./gradlew test`, also run by `build`). Checks that need the real mods (applying the mixins with the real Mixin transformer, and running against the pack's `missions.json`) were run against the modpack's jars outside this build.

The other mods' classes come from `stubs/`. These are compile-only stand-ins whose signatures are copied from the exact versions in the modpack, and they are never packaged. CI fails if a stub class ends up in a jar. If a mod these depend on changes its API, update the matching stub.
