import json,hashlib
sha=lambda p:hashlib.sha256(open(p,'rb').read()).hexdigest(); import os
AI=lambda extra:'<h3>AI disclosure</h3>\n<p>This mod was made with AI. Its code was written by Claude, Anthropic\'s AI model, using Claude Code, under TheSkyFell\'s direction. '+extra+' This description was also written with Claude. The logo is placeholder pixel art, drawn by a script Claude wrote, until TheSkyFell can afford to commission an artist.'
lg={"name":"Lean Gears","summary":"Makes Create: Gears n' Kinetics' part swapping cost almost nothing: less memory used, faster world generation and fewer late frames in packs that have it. Changes nothing else.","main":"Performance","extra":["Create"],"logo":"lean_gears_logo.png","repo":None,"license":"All Rights Reserved",
"description":"""<p>Lean Gears is a small companion for packs that have <strong>Create: Gears n' Kinetics</strong>. It makes that mod's part swapping cost almost nothing and changes nothing else. On its own, or next to a version of Gears n' Kinetics it doesn't know, it does nothing at all.</p>
<h3>What it's for</h3>
<p>Gears n' Kinetics takes over a few parts from Design n' Decor and Dreams n' Desires. To do that it hooks some of the game's busiest methods, such as the one that asks what block is at a spot. Each of those hooks makes a small throwaway object every time it's called. In a large pack that was about half of all the memory the game went through, and clearing it up again costs time and late frames.</p>
<p>Lean Gears puts six hooks of its own in the same places. They ask Gears n' Kinetics for the same swaps and get the same answers, without the throwaway objects.</p>
<h3>Measured</h3>
<p>A test server with Create, Gears n' Kinetics, Dreams n' Desires and Design n' Decor, making 1,264 chunks, once each way:</p>
<ul>
<li>Time: 79 s without Lean Gears, 72 s with it.</li>
<li>Memory used per chunk for terrain surfaces: 3.90 MB without, 0.26 MB with.</li>
<li>Memory used per chunk for trees, ores and other features: 3.67 MB without, 1.32 MB with.</li>
</ul>
<p>What your pack gains depends on what else is in it.</p>
<h3>How it stays safe</h3>
<ul>
<li>It only works with the Gears n' Kinetics it was written for, <strong>1.0m</strong>. It checks this when the game starts. With any other version it stands aside and says so in the log.</li>
<li>All six hooks are replaced, or none.</li>
<li><code>/leangears</code> (operators) shows whether it has taken over and how many hooks, blocks and items are involved.</li>
<li>Adding <code>-Dleangears.off=true</code> to the Java arguments turns it off.</li>
</ul>
<h3>Requirements</h3>
<ul>
<li>Minecraft 1.21.1, NeoForge 21.1.200 or later</li>
<li>Create: Gears n' Kinetics 1.0m, or it has nothing to do</li>
</ul>
<p>It adds no blocks or items and saves on the side it's installed on. Lean Gears is unofficial: Gears n' Kinetics belongs to its author, and none of its code is included here. If something goes wrong with Lean Gears installed, please report it here first.</p>
"""+AI("TheSkyFell decided what it does. Claude tested it on a server, and it is being tested in the Create: Mint &amp; Machine modpack.")+"</p>\n",
"display":"Lean Gears 0.1.0 (NeoForge 1.21.1)","relations":[{"id":1166576,"type":"required","name":"Create: Gears n' Kinetics"},{"id":328085,"type":"optional","name":"Create"}]}
oa={"name":"Octo Arms Utility","summary":"An unofficial add-on for Create: Octo Arms. Worn Tentacle Rigs refill their Air from your backtanks and backpacks, and a Schematic Arm builds Create schematics block by block as you stand there.","main":"Create","extra":["Utility & QoL"],"logo":"octo_arms_utility_logo.png","repo":"octo-arms-utility","license":"MIT",
"description":"""<p>Octo Arms Utility adds two things to the Tentacle Rigs of <strong>Create: Octo Arms</strong>: Air that refills itself, and an arm that builds your Create schematics. It's an unofficial add-on; Octo Arms is SenDeliver's mod.</p>
<h3>Air refill</h3>
<p>About once a second, a worn Rig takes Air from your other air sources:</p>
<ul>
<li>backtanks in armor or accessory slots;</li>
<li>the Pressurized Air upgrades of worn Sophisticated Backpacks (with Create: Sophisticated Air Tank).</li>
</ul>
<p>Air moves one for one, the emptiest source first, up to 10 a second.</p>
<h3>Schematic Arm</h3>
<ul>
<li>Craft it from a Schematic and Quill, two Precision Mechanisms, a Mechanical Arm and a Brass Casing, then craft it together with a Rig to fit it. The Rig keeps its Air, enchantments and settings. Craft the fitted Rig alone to take the Arm off.</li>
<li>Wear the Rig, hold a deployed Create schematic and press <strong>Ctrl + B</strong>. The Rig places the blocks within its Reach, one every 4 ticks, for 1 Air each.</li>
<li>Blocks come from your inventory, then your backpacks. Servers can also allow nearby containers.</li>
<li>It never breaks a block. A different block in the way is left and counted, and belts are left to a Schematicannon.</li>
<li>Blocks go in as if you placed them yourself, so claims, spawn protection and adventure mode apply.</li>
<li>The top left of the screen shows the progress and the items you're short of. Press the key again to stop.</li>
</ul>
<h3>Server settings</h3>
<p><code>octo_arms_utility-server.toml</code> turns the refill and the building on or off, and sets their speed, Air cost, item sources and the largest schematic (50,000 blocks by default).</p>
<h3>Requirements</h3>
<ul>
<li>Minecraft 1.21.1, NeoForge 21.1</li>
<li>Create 6.0.10 or later (below 6.1)</li>
<li>Create: Octo Arms 1.8 (2.0, in beta, is untested)</li>
<li>Optional: Curios (or Accessories with its Curios layer), Sophisticated Backpacks, Create: Sophisticated Air Tank, Open Parties and Claims</li>
</ul>
<p>Needed on both the server and the client. Made for the Create: Mint &amp; Machine modpack, but it works in any pack. Source is on GitHub (MIT).</p>
"""+AI("TheSkyFell decided what it does. Claude tested it on a server, and it is being tested in the Create: Mint &amp; Machine modpack.")+" The full source and its history are on GitHub.</p>\n",
"display":"Octo Arms Utility 1.0.0 (NeoForge 1.21.1)","relations":[{"id":328085,"type":"required","name":"Create"},{"id":1741356,"type":"required","name":"Create: Octo Arms"},{"id":309927,"type":"optional","name":"Curios API"},{"id":422301,"type":"optional","name":"Sophisticated Backpacks"},{"id":1678915,"type":"optional","name":"Create: Sophisticated Air Tank"},{"id":636608,"type":"optional","name":"Open Parties and Claims"}]}
pt="""<p>Changes since 1.12.2:</p>
<p><strong>Storage after netherite.</strong> With Sophisticated Storage and Sophisticated Backpacks, three paths now go on from netherite:</p>
<ul>
<li><strong>Tech:</strong> Noctite, Martian Steel, Tungsten, Shadow Steel</li>
<li><strong>Boss:</strong> Witherite, Cursium, Ignitium</li>
<li><strong>Magic:</strong> Botania's Elementium, Terrasteel and Gaia, then Awakened Supremium</li>
</ul>
<p>Each new metal has a chest, barrel, four limited barrels, shulker box, tank, backpack and an upgrade item for placed storage; the first three steps also have a stack upgrade. Botania's three get limited barrels and shulker boxes. Upgrading keeps the contents, and it all works on Create contraptions.</p>
<ul>
<li>Botania's Manasteel storage can't be made any more. What you have stays and still upgrades to Elementium.</li>
<li>A packed double chest now costs two Botania upgrade items instead of 2 ingots.</li>
<li>Shadow Steel has a recipe.</li>
</ul>
<p><strong>Messages on blocks.</strong> New data files can show a short message above the hotbar when a listed block is used or punched. The pack uses it to warn about blocks that are leaving.</p>
<p><strong>Accessory slot fixes</strong> (1.12.3 and 1.12.4), for packs with Accessories and its Curios layer:</p>
<ul>
<li>The backpack tab opens a backpack worn in an accessory slot.</li>
<li>Items only go into the slots they fit, so Quark's Totem of Holding puts worn items back where they belong.</li>
<li>A worn backpack is counted once, so its air and mana no longer count double.</li>
<li>Right-clicking opens Botania's backpacks without also putting them on, and puts on several Curios items it used to miss (Ars Elemental, Relics and Witchery).</li>
</ul>
"""
for d,j in((lg,'/home/claude/newmods/leangears-0.1.0+mc1.21.1.jar'),(oa,'/home/claude/newmods/octo_arms_utility-1.21.1-1.0.0.jar')):
    n=os.path.basename(j); d["changelog"]="<p>First release.</p>\n"; d["env"]=["Client","Server"]
    u="https://raw.githubusercontent.com/TheSkyFell/octo-arms-utility/05219b019e64ecc8937453b30af6ba37f8771cf0/"+n if d is oa else "jars/"+n
    d["jar"]={"url":u,"fileName":n,"sha256":sha(j),"size":os.path.getsize(j)}; d["logo_sha256"]=sha(d["logo"]); assert len(d["summary"])<=256,len(d["summary"])
    k=d["logo"].replace('_logo.png','_listing.json'); json.dump(d,open(k,'w'),ensure_ascii=False,indent=1); print(k,sha(k),len(d["summary"]))
os.makedirs('jars',exist_ok=True); import shutil; shutil.copy('/home/claude/newmods/leangears-0.1.0+mc1.21.1.jar','jars/')
open('changelogs/pack_tweaks_1.13.0.html','w').write(pt); print(sha('changelogs/pack_tweaks_1.13.0.html'))
