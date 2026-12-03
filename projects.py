"""Listing text and settings for the six companion mods first listed on CurseForge on 2026-12-03."""
import base64
import json

AI_TESTED = ("<h3>AI disclosure</h3><p>This mod was made with AI. Its code was written by Claude, Anthropic's AI model, "
             "using Claude Code, under TheSkyFell's direction. TheSkyFell decided what it does and tested it in the "
             "Create: Mint &amp; Machine modpack. This description was also written with Claude. The logo is "
             "placeholder pixel art, drawn by a script Claude wrote, until TheSkyFell can afford to commission an "
             "artist. The full source and its history are on GitHub.</p>")
AI_TESTING = AI_TESTED.replace("TheSkyFell decided what it does and tested it in the Create: Mint &amp; Machine modpack.",
                               "TheSkyFell decided what it does, and it is being tested in the Create: Mint &amp; "
                               "Machine modpack.")
assert AI_TESTING != AI_TESTED

P = {}

P["magic"] = dict(
    name="Create: Mint & Machine - Magic Balance",
    summary="The Create: Mint & Machine modpack's magic choices: Hephaestus Forge values for other schools' items, "
            "recipes linking the magic mods, and a costlier Twilight Forest portal.",
    main=419, extra=[7669], logo="magic_balance_logo.png",
    repo="mintmachine-magic", jar="mintmachine_magic-1.21.1-1.2.2.jar",
    sha="f2f966e0cbf8d4d8950ba51fb63455b22f8022bac0a1f77662b5e2e4deb3c121",
    display="Magic Balance 1.2.2 (NeoForge 1.21.1)", env=["Client", "Server"],
    rel=[(309858, 2), (227639, 2), (1725641, 2), (328085, 2), (401955, 2), (1628024, 2)],
    html="""<p>Create: Mint &amp; Machine - Magic Balance holds the modpack's own choices for how its magic mods fit together. It was written for that pack, and its defaults assume the pack's mods.</p>
<h3>Hephaestus Forge values</h3>
<ul>
<li>Items from the other magic schools (Botania, Ars Nouveau, Astral Sorcery, Mystical Agriculture, Thaumaturge, Enchanted and others) go straight into the Forbidden &amp; Arcanus Hephaestus Forge, each worth a set amount of Aureal, Souls, Blood or Experience.</li>
<li>Their tooltips show what they're worth.</li>
<li>The list is <code>config/mintmachine_magic/forge_essences.json</code>, written on the first start.</li>
</ul>
<h3>Recipes between the magic mods</h3>
<ul>
<li>Forbidden &amp; Arcanus ores (arcane crystal, runic stone) and Thaumaturge ores (amber, cinnabar) come from Botania's Orechid, and are processed by Create's Crushing Wheels, Millstone and Mixer and Ars Nouveau's Crush.</li>
<li>Deorum in a heated Create Mixer.</li>
<li>Enchanted's Quicklime from Hearth &amp; Timber's, by crafting or milling.</li>
<li>With Create: Mint &amp; Machine - Pack Tweaks installed, Mystical Agriculture's starmetal seeds are removed (starmetal can't be farmed) and Enchanted's own Quicklime smelting is turned off.</li>
<li>Every recipe only loads when the mods it uses are installed.</li>
</ul>
<h3>Twilight Forest portal</h3>
<ul>
<li>Besides Twilight Forest's own rules, a portal needs at least 4 different flowers on its rim and 1,000,000 mana from Botania Mana Pools within 8 blocks, taken when it lights.</li>
<li>Short of either, the key stays in the water and the player who threw it is told what's missing.</li>
<li>The numbers are in <code>config/mintmachine_magic/twilight_portal.json</code>.</li>
</ul>
<h3>Requirements</h3>
<ul>
<li>NeoForge 1.21.1. Install it on both the server and the client.</li>
<li>Every part is optional and only works when the mods it touches are installed: the Forge values need Forbidden &amp; Arcanus, and the portal price needs Twilight Forest and Botania Revived.</li>
</ul>
<p>Made for the Create: Mint &amp; Machine modpack. Source is on GitHub (MIT).</p>
""" + AI_TESTED)

P["realms"] = dict(
    name="Create: Mint & Machine - Realms",
    summary="The Create: Mint & Machine modpack's travel between realms: Deep Ocean and Sky Islands portals, ship "
            "portals, the Homeward Compass, destination locks and backtank air for space suits.",
    main=410, extra=[6484, 414], logo="realms_logo.png",
    repo="mintmachine-realms", jar="mintmachine_realms-1.21.1-1.2.1.jar",
    sha="73749d2d20d4644571ee7de0c3919a4041890538570657df2d82a7d6f412aae9",
    display="Realms 1.2.1 (NeoForge 1.21.1)", env=["Client", "Server"],
    rel=[(1459079, 2), (1549100, 2), (1214409, 2), (1318310, 2), (328085, 2), (245755, 2), (309927, 2),
         (551586, 2)],
    html="""<p>Create: Mint &amp; Machine - Realms handles travel to and from the modpack's realms. It was written for that pack: the portals lead to the pack's own Deep Ocean and Sky Islands dimensions and are lit with its keys, so those parts do nothing without the pack's data. The destination locks and backtank air work in any pack with the mods they use.</p>
<h3>Deep Ocean and Sky Islands portals</h3>
<ul>
<li>A Copper Casing frame lit with the Ocean Key leads to the Deep Ocean, and a Brass Casing frame lit with the Sky Key leads to the Sky Islands. They are BBL Portals portals.</li>
<li>The first trip builds the portal on the other side and pairs the two: on a raft at the Deep Ocean's surface, on an island in the Sky Islands, and on the ground or a raft back in the Overworld.</li>
</ul>
<h3>Ship portals</h3>
<ul>
<li>With Create: AeroPortals, airships and submarines go through these portals and the Steamworks Realm portal (Create: Dimension) with their crew, and come out in front of the paired portal.</li>
<li>A player standing on a ship who reaches the portal before the ship isn't sent alone: the ship goes through with everyone on it.</li>
</ul>
<h3>Homeward Compass</h3>
<ul>
<li>Takes a player from the Deep Ocean, Sky Islands or Steamworks Realm back to where they left from. The spot is saved on each trip out and survives death.</li>
</ul>
<h3>Destination locks</h3>
<ul>
<li><code>config/mintmachine_realms/destination_locks.json</code> sets which advancement a player needs before going to a dimension.</li>
<li>A Create: Northstar rocket doesn't launch while anyone inside lacks it, and everyone aboard is told who needs what.</li>
<li>Waystones applies the same locks to every teleport (waystones, sharestones, warp plates, scrolls) once <code>[mintmachine_realms:destination_locked] mintmachine_realms:destination_lock()</code> is added to its <code>warpRequirements</code>. Locked entries show greyed out, with what they need.</li>
<li>Creative players are never stopped.</li>
</ul>
<h3>Backtank air for space suits</h3>
<ul>
<li>Once a sealed Northstar space suit's own oxygen runs out, the player breathes from a Create backtank worn on the chest or in a Curios slot, with Create's own low-air warnings.</li>
<li>Somewhere airless, the backtank air left shows next to Northstar's oxygen timer.</li>
</ul>
<h3>Also</h3>
<ul>
<li>Cataclysm's Deeplings and Coral Golem don't spawn naturally in the shallow ocean biomes outside the Deep Ocean.</li>
</ul>
<h3>Requirements</h3>
<ul>
<li>NeoForge 1.21.1. Install it on both the server and the client.</li>
<li><strong>Optional:</strong> BBL Portals, Create: AeroPortals, Create: Dimension, Create: Northstar, Create, Waystones, Curios API and L_Ender's Cataclysm. Each part only runs when its mods are installed.</li>
</ul>
<h3>Configuration</h3>
<p>The destination locks are in <code>config/mintmachine_realms/destination_locks.json</code>. Ship portals can be switched off in Create: AeroPortals' <code>travel_methods.disabled</code> (<code>mintmachine:portals</code>, <code>mintmachine:steamworks</code>).</p>
<p>Made for the Create: Mint &amp; Machine modpack. Source is on GitHub (MIT).</p>
""" + AI_TESTED)

P["tweaks"] = dict(
    name="Create: Mint & Machine - Pack Tweaks",
    summary="Recipe, tag and tooltip edits from plain data files instead of KubeJS scripts, plus the Create: Mint & "
            "Machine modpack's own recipe and JEI tweaks.",
    main=425, extra=[5191], logo="pack_tweaks_logo.png",
    repo="mintmachine-tweaks", jar="mintmachine_tweaks-1.21.1-1.1.2.jar",
    sha="052110aa0553e6dd6af6cc3c770d43dba261f35f32580b6a47b7235f05f1921b",
    display="Pack Tweaks 1.1.2 (NeoForge 1.21.1)", env=["Client", "Server"], rel=[],
    html="""<p>Create: Mint &amp; Machine - Pack Tweaks reads a modpack's recipe, tag and tooltip changes from data files, so the pack doesn't need KubeJS scripts for them. The recipe edits run once, on the recipes' JSON before the game reads them, which keeps world loads fast. It also carries a few modules written for the Create: Mint &amp; Machine modpack.</p>
<h3>Recipe edit files</h3>
<p><code>data/&lt;namespace&gt;/mintmachine_tweaks/recipe_edits/*.json</code> in any datapack (a mod's jar, a world's datapacks, KubeJS's data folder) can:</p>
<ul>
<li><code>remove</code> recipes;</li>
<li><code>replace_input</code>, <code>replace_output</code> or <code>replace_fluid</code> in matching recipes, with items or tags;</li>
<li><code>patch</code> top-level keys of matching recipes, such as a Create heat requirement;</li>
<li><code>swap</code> one recipe for others, only when it's there, keeping its load conditions;</li>
<li>skip the whole file unless its <code>required_mods</code> are loaded.</li>
</ul>
<p>Filters are written like KubeJS's: <code>id</code>, <code>id_pattern</code>, <code>type</code>, <code>mod</code>, <code>input</code>, <code>output</code> (item ids or tags) and <code>not</code>. Recipes a mod adds in code are checked against the removals again after loading.</p>
<h3>Tag edit files</h3>
<p><code>data/&lt;namespace&gt;/mintmachine_tweaks/tag_edits/*.json</code> add entries to any registry's tags as they load, before anything reads them: plain ids, <code>"@mod"</code> for every entry of a mod, <code>add_by_name</code> to match entries by name across listed mods, and <code>min_members</code> to leave out tags that would be too small.</p>
<h3>Tooltip files</h3>
<p><code>assets/&lt;namespace&gt;/mintmachine_tweaks/tooltips/*.json</code> in a resource pack add grey tooltip lines to listed items, if you like only when certain mods are loaded.</p>
<h3>The modpack's own modules</h3>
<ul>
<li>Create machines make the Let's Do foods: each Let's Do workstation recipe gets a matching Create recipe (Mechanical Saw, Millstone, Mixer, Press or smoking).</li>
<li>Create: Vintage Grinder Edition's Belt Grinder gets a copy of every sandpaper polishing recipe.</li>
<li>Create Stuff 'N Additions items that other mods in the pack already cover (copper and brass gear, extra jetpacks) become uncraftable and are hidden from JEI.</li>
<li>Every Compat's copies of two reshaped Macaw's recipes follow the new shape.</li>
<li>Chipped and Rechiseled workbenches are added back to JEI when their creative tabs are hidden.</li>
<li>Cataclysm's Ring of Grudged gets its critical damage bonus in Curios' shared ring slot too.</li>
</ul>
<p>Each module only runs when its mods are installed.</p>
<h3>Requirements</h3>
<ul>
<li>NeoForge 1.21.1. Install it on both the server and the client (tooltip files work on the client).</li>
<li>No other mods are required.</li>
</ul>
<p>Made for the Create: Mint &amp; Machine modpack, but the edit files work in any pack. Source is on GitHub (MIT).</p>
""" + AI_TESTED)

P["claimward"] = dict(
    name="Thaumaturge OPAC Compat",
    summary="Land claimed with Open Parties and Claims is safe from Thaumaturge's taint and hungry nodes.",
    main=419, extra=[435], logo="thaumaturge_opac_logo.png",
    repo="claimward", jar="claimward-1.21.1-1.0.3.jar",
    sha="573f3f92e8f157225de4a25743087600110cb9c018e350771adba46deaa66e0a",
    display="Thaumaturge OPAC Compat 1.0.3 (NeoForge 1.21.1)", env=["Client", "Server"],
    rel=[(1628024, 3), (636608, 3)],
    html="""<p>Thaumaturge's taint spreads, and its hungry nodes eat blocks, wherever they are, claimed land included. This mod makes Open Parties and Claims claims count.</p>
<h3>Taint</h3>
<ul>
<li>In a claimed chunk, taint fibres can't grow and blocks can't be converted.</li>
<li>No taint seed is planted there, whether by budding, flux goo or a flux outbreak.</li>
<li>Tainted animals don't spread taint where they graze, and taint bursts skip claimed blocks.</li>
<li>The biome doesn't turn into Tainted Lands.</li>
</ul>
<h3>Hungry nodes</h3>
<ul>
<li>Hungry nodes can't eat blocks in claimed chunks. They still pull and hurt.</li>
</ul>
<p>Any claim counts, the server's own included.</p>
<h3>Requirements</h3>
<ul>
<li><strong>Required:</strong> Thaumaturge and Open Parties and Claims. Without Open Parties and Claims nothing counts as claimed.</li>
<li>Written against Thaumaturge 1.1.1 and Open Parties and Claims 0.33.0. Every hook is optional: if a Thaumaturge update changes one, the game still starts and the log names the missing hook.</li>
<li>NeoForge 1.21.1. It works on the server; install it on players' games too for single player.</li>
</ul>
<h3>Configuration</h3>
<p>Each protection can be switched off in <code>claimward-server.toml</code> (<code>protectFromTaint</code>, <code>protectFromHungryNodes</code>). The mod id is <code>claimward</code>, from its first name, Claim Ward.</p>
<p>Made for the Create: Mint &amp; Machine modpack, but it works in any pack with Thaumaturge and Open Parties and Claims. Source is on GitHub (MIT).</p>
""" + AI_TESTING)

P["botaniaars"] = dict(
    name="Botania & Ars Nouveau Balance",
    summary="Closes the loops between Botania Revived's mana and Ars Nouveau's Source: no Source from growth bought "
            "with mana, and the Volcanic, Mycelial and Vitalic Sourcelinks paced like Botania's flowers.",
    main=419, extra=[416], logo="botania_ars_logo.png",
    repo="botania-ars-balance", jar="botania_ars_balance-1.21.1-1.1.1.jar",
    sha="cb50fddcaf2dd0d626fe56e72ee6e0f6fd8935e359d28e19397a18c1c442b8b0",
    display="Botania & Ars Nouveau Balance 1.1.1 (NeoForge 1.21.1)", env=["Client", "Server"],
    rel=[(401955, 3), (1725641, 2)],
    html="""<p>Botania Revived can turn Ars Nouveau Source into mana, and several Ars Nouveau Sourcelinks make Source far faster than Botania's flowers make mana from the same things. Together they make loops that pay out more than they cost. This mod evens them out.</p>
<h3>Agricarnations and the Agronomic Sourcelink</h3>
<ul>
<li>Growth that a Botania Agricarnation buys with mana earns no Agronomic Sourcelink Source. Otherwise 5 mana buys growth worth 20 Source, which Botania Revived's link turns into several times the mana spent.</li>
<li>Crops still grow, and natural growth still pays.</li>
</ul>
<h3>Volcanic Sourcelink</h3>
<ul>
<li>Waits after each fuel item, for longer the more Source it gave: by default a quarter of the time a Botania Endoflame takes to burn the same fuel (a coal every 10 seconds, a lava bucket about every 2 minutes).</li>
<li>Each item still gives the same Source. The wait is saved with the block, and items eaten at once from several stacks or pedestals add their waits together.</li>
</ul>
<h3>Mycelial Sourcelink</h3>
<ul>
<li>Keeps half of each food's Source, and after each food waits as long as a Botania Gourmaryllis would take to make the same power from that food (steak about 3.5 seconds, bread or a carrot about 2.7).</li>
<li>Ars Nouveau on its own eats one food every 2 seconds from every nearby stack and pedestal.</li>
</ul>
<h3>Vitalic Sourcelink</h3>
<ul>
<li>Pays nothing for a while after each payout, by default 15 seconds after a death, so one Sourcelink earns at most about 800 Source a minute however fast a mob farm runs.</li>
</ul>
<h3>Requirements</h3>
<ul>
<li><strong>Required:</strong> Ars Nouveau. <strong>Optional:</strong> Botania Revived, for the Agricarnation part.</li>
<li>NeoForge 1.21.1. Install it on both the server and the client.</li>
</ul>
<h3>Configuration</h3>
<p><code>config/botania_ars_balance-common.toml</code>: <code>agricarnationGivesSource</code>, <code>volcanicSpeedVsEndoflame</code> (0 turns the wait off), <code>mycelialSourceShare</code>, <code>mycelialSpeedVsGourmaryllis</code> and <code>vitalicSpeedVsEndoflame</code>.</p>
<p>Made for the Create: Mint &amp; Machine modpack, but it works in any pack with Ars Nouveau. Source is on GitHub (MIT).</p>
""" + AI_TESTING)

P["tooltipfix"] = dict(
    name="Tooltip Thread Fixes",
    summary="Client fix for creative-search crashes from mods whose tooltip code breaks when two threads first run "
            "it at once: Applied Botanical Machinery, Create: Simulated, Curios with Relics, Botania Revived.",
    main=6821, extra=[5191], logo="tooltip_fixes_logo.png",
    repo="tooltip-thread-fixes", jar="tooltip_thread_fixes-1.21.1-1.0.2.jar",
    sha="638f33ecb049a98d3090fc4293928134c1883c3b90143f336ffd22219b1adadf",
    display="Tooltip Thread Fixes 1.0.2 (NeoForge 1.21.1)", env=["Client"],
    rel=[(1766519, 2), (676721, 2), (309927, 2), (445274, 2), (1725641, 2)],
    html="""<p>The first time the creative inventory opens in a session, Minecraft builds the creative-search index on a background thread while the screen keeps drawing tooltips, so two threads run every mod's tooltip code at once. Some mods' tooltip code isn't safe the first time that happens. If the index build fails, typing in the creative search afterwards crashes the game.</p>
<p>This mod runs each of those first uses ahead of time on the main thread, so the two threads never race.</p>
<h3>Covered</h3>
<ul>
<li><strong>Applied Botanical Machinery 1.1.1:</strong> its tooltip handler fills shared lists the first time any tooltip is made.</li>
<li><strong>Create: Simulated 1.3.3</strong> (part of Create Aeronautics): the shared number format of its block property tooltips.</li>
<li><strong>Curios 9.6</strong>, with Relics or Cataclysm's belts: slot attributes made on first use. They are made at the first screen and again on joining a world, including a dedicated server's own slots.</li>
<li><strong>Botania Revived 2.0.4:</strong> the Great Fairy Ring, Ring of Far Reach, Tectonic Girdle and Ring of Odin, which write to their own item the first time their bonuses are read.</li>
</ul>
<h3>Requirements</h3>
<ul>
<li>NeoForge 1.21.1. Client only: install it on players' games; it does nothing on a server.</li>
<li>Every mod above is optional. Each part only runs when its mod is installed, and a version it doesn't recognise only logs a warning.</li>
</ul>
<p>There is nothing to configure.</p>
<p>Made for the Create: Mint &amp; Machine modpack, but it works in any pack with these mods. Source is on GitHub (MIT).</p>
""" + AI_TESTED)

for k, v in P.items():
    v["logo_b64"] = base64.b64encode(open(v["logo"], "rb").read()).decode()
    assert len(v["summary"]) <= 255, (k, len(v["summary"]))
    json.dump(v, open(f"{k}.json", "w"))
    print(k, len(v["summary"]), len(v["html"]), len(v["logo_b64"]))
