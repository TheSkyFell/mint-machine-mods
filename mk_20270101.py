"""Texts and file data of the 2027-01-01 uploads, for the page script: releases_2027-01-01.json."""
import hashlib
import json
import os

CF = '/mnt/user-data/outputs/cf/'
RAW = 'https://raw.githubusercontent.com/TheSkyFell/'
REQ, OPT, INC = 'required', 'optional', 'incompatible'


def sha(path):
    return hashlib.sha256(open(path, 'rb').read()).hexdigest()


def ai(tested, source=True, thing='mod', made='Its code was written'):
    return ('<h3>AI disclosure</h3>\n<p>This ' + thing + ' was made with AI. ' + made + " by Claude, Anthropic's AI model, "
            "using Claude Code, under TheSkyFell's direction. TheSkyFell decided what it does. " + tested +
            ' This description was also written with Claude. The logo is placeholder pixel art, drawn by a script Claude wrote, '
            'until TheSkyFell can afford to commission an artist.' + (' The full source and its history are on GitHub.' if source else '') + '</p>\n')


def since(version, items):
    return '<p>Changes since ' + version + ':</p>\n<ul>\n' + ''.join('<li><p>' + i + '</p></li>\n' for i in items) + '</ul>\n'


files = [
    dict(key='tweaks', id=1848150, name='Pack Tweaks', version='1.29.0', repo='mintmachine-tweaks', ci='091d7fa5c889c46357a2f7fd59e290cca3aff541',
         jar='mintmachine_tweaks-1.21.1-1.29.0.jar', keep=True,
         add=[(297039, OPT), (1360010, OPT), (482378, OPT), (655608, OPT), (308989, OPT), ('grudge', OPT)],
         changelog=since('1.18.0', [
             "<strong>Gear built from parts.</strong> With Silent Gear, packs can have chests, recipes and boss drops give finished gear of a chosen metal (<code>mintmachine_tweaks:built_gear</code>, the <code>build_gear</code> loot modifier). There are perks for the metals of Botania, L_Ender's Cataclysm, Twilight Forest and the Undergarden, scythes that harvest and replant, kitchen knives that do a cleaver's jobs, and built shears and shields that work wherever plain ones do.",
             "<strong>Gear in JEI.</strong> Every part and piece of gear is listed under its own name with its own recipe, so a search for \"iron pickaxe\" finds it.",
             "<strong>Safer with Tessellate.</strong> Tessellate ticks mobs and machines on several threads. Lists that TaCZ, Create: Sophisticated Air Tank, Lootr, Quark, Slag n' Embers and some 25 other mods share between those threads are made safe. Two of them had crashed test servers.",
             "<strong>Climbing with an elytra on.</strong> Hanging on a ledge with ParCool, Space climbs up instead of opening the elytra.",
             "<strong>One mod's jetpacks.</strong> With Create Jetpack installed, its jetpacks are the ones that can be made, and Create Stuff 'N Additions' can't. Ones players own keep working.",
             "The accessories screen closes on its key only with the same Alt, Shift or Ctrl held.",
             "Damage of boss bows is balanced, and boss health raised by Grudge counts past 1,024.",
         ])),
    dict(key='grudge', id=None, name='Grudge', version='0.5.3', repo='Grudge', ci='0b798aa87f00a5cbbdc7c733e3a53ba261b8435c',
         jar='grudge-1.21.1-0.5.3.jar', changelog='<p>First release on CurseForge.</p>\n'),
    dict(key='molten', id=1859954, name='Molten Metals', version='1.3.0', repo='mintmachine-molten', ci='851946c718216a7d7006d319c480d04acc7485fd',
         jar='mintmachine_molten-1.21.1-1.3.0.jar', keep=True, add=[(978675, OPT)],
         changelog=since('1.1.1', [
             '<strong>Molten diamond:</strong> diamonds and diamond blocks melt and cast, so diamond gear parts can be cast like the metals.',
             '<strong>Molten tumbaga</strong> (Create: Totem Factory): ingot, nugget, sheet and block.'])),
    dict(key='magic', id=1848151, name='Magic Balance', version='1.6.1', repo='mintmachine-magic', ci='c3415f2e8549ad8591a056d6bdbbdff2a3dd5c58',
         jar='mintmachine_magic-1.21.1-1.6.1.jar', keep=True, add=[(1125946, OPT), (854949, OPT)],
         changelog=since('1.3.1', [
             "<strong>Hexed Soil and Charmed Soil.</strong> In the dark, Hexed Soil spawns the biome's hostile mobs; Charmed Soil spawns its animals. Only while a player is within 32 blocks, and up to 8 mobs at once. Mobs standing on either can't teleport. Settings: <code>config/mintmachine_magic/spawning_soil.json</code>. They have no recipe of their own; the modpack makes them with a Witchery ritual.",
             "<strong>Blackout Glass and Reinforced Blackout Glass.</strong> Clear to look through, but they let no light past. Touching blocks join into one window (needs Fusion). The reinforced one stands up to creepers and the Wither.",
             "<strong>Held items in Witchery's wolf and werewolf forms.</strong> The wolf carries the item in its mouth, the werewolf in its hands."])),
    dict(key='botania', id=1848133, name='Botania & Ars Nouveau Balance', version='1.1.2', repo='botania-ars-balance', ci='d76ee74fb417deef45b049471f420c700715571d',
         jar='botania_ars_balance-1.21.1-1.1.2.jar', keep=True, add=[],
         changelog=since('1.1.1', ["Works with Botania Revived 3.0.13. That version changed the Agricarnation, and growth it bought with mana earned Source again. Older versions still work."])),
    dict(key='octo', id=1909715, name='Octo Arms Utility', version='1.1.1', repo='octo-arms-utility', ci='fd9ffa800b13dfe40644c2868fcdccc8612f976f',
         jar='octo_arms_utility-1.21.1-1.1.1.jar', keep=True, add=[(655608, OPT)],
         changelog=since('1.1.0', ["Create Jetpack's jetpacks count as flight gear while they have air: turning the Rig off with one on lets go at once."])),
    dict(key='jetpack', id=1828365, name='Jetpack Curio Compat', version='1.4.0', repo='sa-jetpack-curio-compat', ci='9d722c35b4f30a2e22ddc61547dc2f7afb64d122',
         jar='sa_jetpack_curio_compat-1.21.1-1.4.0.jar', keep=True, add=[(655608, OPT)],
         changelog=since('1.3.0', [
             "<strong>Create Jetpack's jetpacks</strong> go in the Jetpack slot too. They fly from there and show on your back, over a chestplate if you wear one.",
             "<strong>The Tank slots are gone.</strong> What was in them goes back to your inventory the next time you log in. Tanks still refuel a jetpack from the inventory."])),
    dict(key='trophies', id=1883639, name='Boss Trophies', version='1.1.0', repo='boss-trophies', ci='6c42c02455dce2ec9b07ca924eb45229b24a7a1d',
         jar='boss_trophies-1.21.1-1.1.0.jar', keep=True, add=[(1314084, OPT), (938917, OPT)],
         changelog=since('1.0.0', [
             "<strong>Trophies are now the bosses' heads,</strong> in place of the small moving figures. They stand on the floor, hang on a wall, or can be worn in the helmet slot, or in the hat slot with Accessories. Trophies you already have change by themselves.",
             "<strong>Bosses'Rise:</strong> heads for its five bosses. They drop them when a data pack adds them to the trophy list.",
             "Resource packs and KubeJS can add or change heads with small files; the format is in the README on GitHub.",
             "Integrated Aether's four Keepers no longer drop a trophy."])),
]
for f in files:
    p = CF + f['jar']
    f.update(url=RAW + f['repo'] + '/' + f['ci'] + '/' + f['jar'], sha256=sha(p), size=os.path.getsize(p),
             display=f['name'] + ' ' + f['version'] + ' (NeoForge 1.21.1)')
grudge = next(f for f in files if f['key'] == 'grudge')
grudge.update(
    title='Grudge', main='Mobs', extra=['Adventure and RPG'], logo='grudge_logo.png', license='MIT', source='https://github.com/TheSkyFell/Grudge',
    summary='Monsters that keep up with each player, and a nemesis: the monster that kills you comes back for you, with an answer to the way you fight, until you beat it.',
    relations=[(401955, OPT), (1028108, OPT), (1606434, OPT), (636608, OPT), (1848150, OPT)],
    description="""<p>Grudge makes monsters keep up with each player, by that player's own strength. And a monster that kills you becomes your <strong>nemesis</strong>: it remembers you, learns how you fight, and comes back until you beat it.</p>
<h3>Your nemesis</h3>
<ul>
<li>The monster that kills you gets a name, stands there for three seconds and vanishes. After 30 to 60 minutes of play it's back for you. Everyone has their own.</li>
<li>It is ready for the way you fight: melee, ranged, magic, explosives or pets, and later also shields, jumping blows and hitting and running. Change your style and you have the better of it, until next time.</li>
<li>It gains a level each time it beats you, up to five. It aims better, learns your habits, throws your own Ars Nouveau spells back at you, and at the top level rolls out of the way and climbs walls.</li>
<li>If it can't get to you, it takes out a bow. If you wall yourself in, it leaves and comes back later.</li>
<li>It carries the marks of your earlier fights, and it talks about them.</li>
<li>Without the armor and weapon for a fair fight, it only shows up to taunt you, unless you hit it. Inside a claim (Open Parties and Claims) you are safe from it.</li>
<li><code>/grudge nemesis</code> shows what it knows about you.</li>
</ul>
<h3>Monsters that keep up</h3>
<ul>
<li>Your strength is 0 with no gear and about 75 in netherite. Armor, enchantments and your best weapon count, guns and spells included. <code>/grudge strength</code> shows it.</li>
<li>Monsters spawn with more health near strong players, bosses get theirs when the fight starts, and every hit scales by the player it lands on. Friends in different gear can fight side by side.</li>
<li>From 5% to 30% of zombies, skeletons, piglins and vindicators carry a weapon that fits the players nearby. Some have bows.</li>
</ul>
<h3>Invasions</h3>
<p>Waves of monsters with rewards at the end, set up in data files: <code>data/&lt;namespace&gt;/grudge/invasions/*.json</code>. A drink of your choice can start one (<code>grudge/invasion_drinks/*.json</code>), or <code>/grudge invasion start</code>. Only the players nearby see its storm. The mod ships none itself; the Create: Mint &amp; Machine modpack has five.</p>
<h3>Settings</h3>
<p><code>config/grudge-server.toml</code> switches each part on or off and has the numbers. Which weapons monsters carry, and which monsters never become a nemesis, are data files and tags.</p>
<h3>Requirements</h3>
<ul>
<li>Minecraft 1.21.1, NeoForge 21.1.200 or later. Install it on both the server and the client.</li>
<li>Optional: Ars Nouveau (its spells), TaCZ (guns count), Better Mob Combat - Reimagined (the roll and climb animations), Open Parties and Claims, and Pack Tweaks, which lets boss health go past 1,024.</li>
<li>Doesn't run together with Adaptive Nemesis.</li>
</ul>
<h3>Credits</h3>
<p>Grudge is based on <a href="https://github.com/LOVE-U987/Adaptive-Nemesis">Adaptive Nemesis</a> by U_Love (MIT): the waves, the strength score and the scaling started there. It is an unofficial, separate mod, so please report problems here and not to U_Love.</p>
<p>Made for the Create: Mint &amp; Machine modpack, but it works in any pack. Source is on GitHub (MIT).</p>
""" + ai('Claude tested it on a server, and it is being tested in the Create: Mint &amp; Machine modpack.'))
pack = '/mnt/user-data/outputs/Mint and Machine Lively Mobs.zip'
lively = dict(
    key='lively', id=None, title='Mint & Machine Lively Mobs', name='Lively Mobs', version='1.0.0', jar=os.path.basename(pack),
    url=None, sha256=sha(pack), size=os.path.getsize(pack), display='Lively Mobs 1.0.0 (1.21.1)', logo='lively_mobs_logo.png', license='MIT',
    summary='Livelier movement for 198 mobs from the Twilight Forest, the Undergarden, the Aether, Naturalist, Witchery and 18 more sources. Goes with Fresh Animations.',
    changelog='<p>First release.</p>\n', relations=[(844662, REQ), (453763, OPT)],
    description="""<p>Many modded mobs walk stiffly next to ones that Fresh Animations brings to life. This pack gives 198 of them movement of their own: they breathe, look around, put weight into their steps, reach for you when they hunt and swing with their whole body. Tails, ears and wings move too.</p>
<p>It only adds movement. Every mob keeps its own model and texture.</p>
<h3>Mobs</h3>
<ul>
<li><strong>Many:</strong> The Twilight Forest, Naturalist, The Undergarden, Just Another Witchery Remake, The Aether and Thaumaturge</li>
<li><strong>Some:</strong> Friends&amp;Foes, WilderNature, Deep Aether, Quark, Forbidden and Arcanus, L_Ender's Cataclysm, Ecologics, Meadow, and a few vanilla ones</li>
<li><strong>One each:</strong> Supplementaries, Crabber's Delight, Hearth and Harvest, Vinery, BloomingNature, Alpine Whispers, Create: Misc &amp; Things and Create Riftborne</li>
</ul>
<p>Mods you don't have are skipped. Mobs that are animated well already, and ones with their own animation system (GeckoLib), are left alone.</p>
<h3>Requirements</h3>
<ul>
<li>Minecraft 1.21.1 with <strong>Entity Model Features</strong>. Only needed on your own computer, not on the server.</li>
<li>Made to go with Fresh Animations, which covers the vanilla mobs. None of its files are in here.</li>
</ul>
<p>Put it above Fresh Animations and its extensions in the resource pack list.</p>
<p>Made for the Create: Mint &amp; Machine modpack, and free to use in any other (MIT).</p>
""" + ai('Claude filmed the mobs in a test game, and it is being tested in the Create: Mint &amp; Machine modpack.', False, 'resource pack', 'Its animations were written'))
for d in (grudge, lively):
    d['logo_sha256'] = sha(d['logo'])
    assert len(d['summary']) <= 256, len(d['summary'])
files.append(lively)
json.dump(files, open('releases_2027-01-01.json', 'w'), ensure_ascii=False, indent=1)
print(sha('releases_2027-01-01.json'), [(f['key'], f['size']) for f in files])
