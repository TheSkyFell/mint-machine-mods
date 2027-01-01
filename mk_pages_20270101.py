"""Edits to five CurseForge pages, applied to their live text by the page script: pages_2027-01-01.json.
An edit is [old, new] (old must be there once) or {"from", "to", "html"}: the text from `from` up to `to` is replaced."""
import hashlib
import json


def ul(*items):
    return '<ul>' + ''.join('<li>' + i + '</li>' for i in items) + '</ul>'


pages = {
    '1883639': {
        'summary': "Bosses drop their head as a trophy, to put on the floor, hang on a wall or wear. Data files also give any mob a boss bar, more health and a set experience drop.",
        'edits': [
            ['a small stand with a little model of the boss on it, drawn the way a mob spawner draws its mob. And', "the boss's head, to put on the floor, hang on a wall or wear. And"],
            {'from': '<li>Placed, the trophy faces you.', 'to': '<li>The Ender Dragon has', 'html':
                '<li>It stands on the floor facing any way you like, hangs on a wall, and keeps its boss when you break it and pick it up.</li>'
                '<li>Wear it in the helmet slot, or in the hat slot with Accessories. It takes the place of your own head.</li>'},
            [", Integrated Aether's four Keepers, and Thaumaturge's", ", and Thaumaturge's"],
            ['can add or remove bosses.</p>', "can add or remove bosses. There are heads for Bosses'Rise's five bosses too; they drop them once you add them to the tag.</p>"
             '<p>Resource packs and KubeJS can add a head for another boss, or change one, with a small file. The format is in the README on GitHub. A boss without one shows the part of its model called <code>head</code>.</p>'],
        ]},
    '1828365': {
        'summary': "A Curios slot of its own for the jetpacks of Create: Stuff 'N Additions, its netherite add-on and Create Jetpack: they fly from it and show on your back. Replaces Create SA Curios Jetpacks for Stuff 'N Additions 2.1.5+.",
        'edits': [
            ['this mod now does that job.</p>', "this mod now does that job. Create Jetpack's jetpacks work with it too.</p>"],
            {'from': '<h3>Body slot</h3>', 'to': '<h3>Requirements</h3>', 'html': '<h3>Jetpack slot</h3>' + ul(
                "Every jetpack goes in one Curios <strong>Jetpack</strong> slot: Stuff 'N Additions' copper, andesite, brass and netherite jetpacks, its Curios Jetpack, the Netherite Jetpack of Create Stuff &amp; Netherite Additions, and Create Jetpack's two.",
                "Stuff 'N Additions' jetpacks fly from the slot exactly as from the chest and show on the player with their propellers. While the chest slot is empty they give their armour, toughness and knockback resistance (not their enchantments). With a jetpack in the chest slot, that one flies and shows instead.",
                "Create Jetpack's jetpacks fly from the slot and show on your back, over a chestplate if you wear one.",
                'With Accessories and the Accessories Compatibility Layer installed, it becomes an Accessories slot and works the same.') +
                '<h3>Tanks</h3>' + ul(
                "Stuff 'N Additions tanks refuel a jetpack or exoskeleton from your inventory, the netherite ones included.",
                'Versions up to 1.3.0 added a Tank slot. It is gone; what was in it goes back to your inventory the next time you log in.')},
            ['(Netherite Jetpack and Exoskeleton).', "(Netherite Jetpack and Exoskeleton), Create Jetpack, Accessories with the Accessories Compatibility Layer."],
        ]},
    '1909715': {
        'summary': "An unofficial add-on for Create: Octo Arms. Worn Tentacle Rigs refill their Air from backtanks and backpacks, a Schematic Arm builds Create schematics block by block, and with a jetpack or elytra on you can let go in midair.",
        'edits': [
            ['adds two things to', 'adds three things to'],
            ['Air that refills itself, and an arm that builds your Create schematics.', 'Air that refills itself, an arm that builds your Create schematics, and letting go in midair.'],
            ['(with Create: Sophisticated Air Tank).</li></ul>', "(with Create: Sophisticated Air Tank);</li><li>armor with Ars Technica's Pressure thread.</li></ul>"],
            ['<h3>Server settings</h3>', '<h3>Letting go in midair</h3>' + ul(
                'With a jetpack that has fuel or air, or an elytra on, turning the Rig off lets go at once, so you can fly on. Octo Arms on its own sets you down on the ground first.',
                'Without one, the arms still set you down gently. Turn the Rig off again on the way to let go.',
                'Every player can change this: <code>letGo</code> in <code>config/octo_arms_utility-client.toml</code>.') + '<h3>Server settings</h3>'],
            ['Create: Sophisticated Air Tank, Open Parties and Claims</li>', 'Create: Sophisticated Air Tank, Ars Technica, Create Jetpack, Open Parties and Claims</li>'],
        ]},
    '1859954': {
        'summary': 'Molten versions of 55 metals and diamond that Create: Metallurgy has no fluid for (Botania, Twilight Forest, Mystical Agriculture, Cataclysm, TFMG and more), with buckets and foundry melting and casting recipes.',
        'edits': [
            ['adds molten versions of 45 metals that Create: Metallurgy has no fluid for', 'adds molten versions of 55 metals, and of diamond, that Create: Metallurgy has no fluid for'],
            ['chorium (Create Encased), klaxium (Let It Walk).', 'chorium (Create Encased), klaxium (Let It Walk), zirconium (Create: Split the Atom), tumbaga (Create: Totem Factory), noctite (Create Riftborne).'],
            ['thaumium and void metal (Thaumaturge), starshard (Stardew Accessories).', 'thaumium and void metal (Thaumaturge), koboldite (Just Another Witchery Remake), starshard (Stardew Accessories).'],
            ['ironwood, knightmetal, steeleaf and fiery metal (Twilight Forest).</li>', 'ironwood, knightmetal, steeleaf, fiery metal and wrought iron (Twilight Forest), cloggrum, froststeel, rogdorium and forgotten metal (The Undergarden), stratus (Deep Aether).</li>'
             '<li><strong>Diamond:</strong> gems and blocks, for packs that cast tool and armor parts.</li>'],
        ]},
    '1848151': {
        'summary': "The Create: Mint & Machine modpack's magic choices: Hephaestus Forge values for other schools' items, recipes linking the magic mods, costlier portals to three dimensions, soils that spawn mobs, and clear glass that blocks light.",
        'edits': [
            {'from': '<h3>Requirements</h3>', 'to': '<li>NeoForge 1.21.1.', 'html':
                '<h3>Aether and Undergarden portals</h3>' + ul(
                    "The Aether's portal can be lit with Ars Nouveau's Archmage Spell Book by a player attuned in Astral Sorcery, for 40,000 Source from Source Jars within 8 blocks.",
                    "The Undergarden's is lit with an item the pack chooses, for 1,000,000 mana from Mana Pools within 8 blocks.",
                    'Short of anything, nothing is used up and the player is told what\'s missing. The numbers are in <code>config/mintmachine_magic/aether_portal.json</code> and <code>undergarden_portal.json</code>.') +
                '<h3>Hexed Soil and Charmed Soil</h3>' + ul(
                    "Hexed Soil spawns the biome's hostile mobs in the dark, Charmed Soil its animals in any light. Only while a player is within 32 blocks, and up to 8 mobs around it at once. Never bosses.",
                    "Mobs standing on either can't teleport, endermen included.",
                    'Hexed Soil turns back into dirt under the open sky by day.',
                    'They have no recipe of their own: the modpack makes them with a Witchery ritual. Settings: <code>config/mintmachine_magic/spawning_soil.json</code>.') +
                '<h3>Blackout Glass</h3>' + ul(
                    'Clear to look through, but it lets no light past, so you can watch a dark room. 8 glass around a lead ingot.',
                    'Reinforced Blackout Glass stands up to creepers, the Wither and the Ender Dragon. Blackout Glass and Create\'s Powdered Obsidian.',
                    'Touching blocks join into one window. Needs Fusion on the client.') +
                "<h3>Held items in Witchery's forms</h3>" + ul('With Just Another Witchery Remake, the wolf form carries the held item in its mouth, and the werewolf form holds items in its hands.') +
                '<h3>Requirements</h3><ul>'},
            ['and the portal price needs Twilight Forest and Botania Revived.', 'and each portal needs its dimension mod and the magic mod that pays for it. The soils need no other mod, and Blackout Glass needs a mod with lead.'],
        ]},
}
for k, p in pages.items():
    assert len(p['summary']) <= 256, (k, len(p['summary']))
json.dump(pages, open('pages_2027-01-01.json', 'w'), ensure_ascii=False, indent=1)
print(hashlib.sha256(open('pages_2027-01-01.json', 'rb').read()).hexdigest(), {k: len(p['summary']) for k, p in pages.items()})
