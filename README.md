# Mint & Machine companion mods

Companion mods for the **Create: Mint & Machine** modpack (NeoForge 1.21.1).

## Where each mod lives now

Each mod that works outside the pack has its own repository, with its own issue tracker. Please report problems there:

| Mod | Repository | Report a problem |
|---|---|---|
| Create: Mint & Machine - Economy | [mintmachine-economy](https://github.com/TheSkyFell/mintmachine-economy) | [Issues](https://github.com/TheSkyFell/mintmachine-economy/issues) |
| Botany Pots: Growth Accelerators | [botanypots-accelerators](https://github.com/TheSkyFell/botanypots-accelerators) | [Issues](https://github.com/TheSkyFell/botanypots-accelerators/issues) |
| Create: Stuff 'N Additions Jetpack Curio Compat | [sa-jetpack-curio-compat](https://github.com/TheSkyFell/sa-jetpack-curio-compat) | [Issues](https://github.com/TheSkyFell/sa-jetpack-curio-compat/issues) |
| Automated Logistics: OPAC Parties | [aal-opac-bridge](https://github.com/TheSkyFell/aal-opac-bridge) | [Issues](https://github.com/TheSkyFell/aal-opac-bridge/issues) |
| Missions Paths | [missions-paths](https://github.com/TheSkyFell/missions-paths) | [Issues](https://github.com/TheSkyFell/missions-paths/issues) |
| Create: Mint & Machine - Aeronautics Fixes | [mintmachine-aerofixes](https://github.com/TheSkyFell/mintmachine-aerofixes) | [Issues](https://github.com/TheSkyFell/mintmachine-aerofixes/issues) |
| Xaero's Map Item Curios Compat | [xaero-map-item-curios](https://github.com/TheSkyFell/xaero-map-item-curios) | [Issues](https://github.com/TheSkyFell/xaero-map-item-curios/issues) |
| Thaumaturge OPAC Compat (was Claim Ward) | [claimward](https://github.com/TheSkyFell/claimward) | [Issues](https://github.com/TheSkyFell/claimward/issues) |
| Botania & Ars Nouveau Balance | [botania-ars-balance](https://github.com/TheSkyFell/botania-ars-balance) | [Issues](https://github.com/TheSkyFell/botania-ars-balance/issues) |
| Tooltip Thread Fixes | [tooltip-thread-fixes](https://github.com/TheSkyFell/tooltip-thread-fixes) | [Issues](https://github.com/TheSkyFell/tooltip-thread-fixes/issues) |
| Create: Mint & Machine - Realms | [mintmachine-realms](https://github.com/TheSkyFell/mintmachine-realms) | [Issues](https://github.com/TheSkyFell/mintmachine-realms/issues) |

Not sure which mod a problem belongs to? Open an issue here and it will be moved.

## The pack's own mods

These three only make sense inside the modpack, so they stay here, and their issues go in this repository's [Issues](https://github.com/TheSkyFell/mint-machine-mods/issues/new/choose).

| Folder | Mod | Mod ID | Settings |
|---|---|---|---|
| `combat` | Create: Mint & Machine - Combat Rebalance | `mintmachine_combat` | `config/mintmachine_combat.json` |
| `magic` | Create: Mint & Machine - Magic Balance | `mintmachine_magic` | `config/mintmachine_magic/forge_essences.json`, `config/mintmachine_magic/twilight_portal.json` |
| `packtweaks` | Create: Mint & Machine - Pack Tweaks | `mintmachine_tweaks` | data files: `mintmachine_tweaks/recipe_edits/`, `mintmachine_tweaks/tag_edits/` (data), `mintmachine_tweaks/tooltips/` (assets) |

- **Combat Rebalance:** Netherite-benchmarked damage, armor, toughness and durability for Mystical Agriculture, Forbidden & Arcanus, Ars Elemental, Ars Technica, Create: Ironworks, Protection Pixel and Create Stuff 'N Additions / Netherite Additions gear.
- **Magic Balance:** the pack's own magic choices: Hephaestus Forge values and tooltips for other schools' items, the recipes linking Forbidden & Arcanus and Thaumaturge to Botania, Create and Ars Nouveau, and (1.2.0) a harder Twilight Forest portal: besides Twilight Forest's own rules (the pack's tag files make the key a Twilight Key and the rim plants late Botania flowers), at least 4 different flowers on the rim and 1,000,000 mana from Mana Pools within 8 blocks, taken when it lights. Short of either, the key stays in the water and the thrower is told what's missing.
- **Pack Tweaks:** the pack's recipe, tag and tooltip tweaks, read from data files instead of KubeJS scripts.
  - Recipe edit files remove recipes and swap inputs or outputs before the game reads them; Java modules do the pack's recipe scans on the same pass.
  - Tag edit files add to any registry's tags as they load (`"@mod"` means every entry of a mod; `add_by_name` matches item names across listed mods; `min_members` drops small groups). Used for the food groups Almost Unified merges and the creative tabs JEI skips.
  - Puts Create Stuff 'N Additions' uncraftable items in `c:hidden_from_recipe_viewers`, adds the Chipped and Rechiseled workbenches back to JEI, gives Cataclysm's Ring of Grudged its bonus in the shared Curios ring slot, and adds gray tooltip lines from tooltip files (client).

## Building

```
./gradlew build
```

The jars land in each mod's `build/libs/`. GitHub Actions builds every push. The latest jars and build log are pushed to the `ci-output` branch, and are also attached to each run as an artifact.

All three mods are MIT-licensed (`LICENSE`). Their plain-Java rules have unit tests (`./gradlew test`, also run by `build`). The other mods' classes come from `stubs/`. These are compile-only stand-ins whose signatures are copied from the exact versions in the modpack, and they are never packaged. CI fails if a stub class ends up in a jar. If a mod these depend on changes its API, update the matching stub.
