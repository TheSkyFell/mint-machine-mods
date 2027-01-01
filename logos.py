"""Placeholder pixel-art logos for the companion mods listed on CurseForge (six on 2026-12-03, Molten Metals on 2026-12-07,
Ars Facio on 2026-12-13, Neural Menagerie and Twilight Rematch later on 2026-12-13, Boss Trophies and On Air on 2026-12-18, Lean Gears and
Octo Arms Utility on 2026-12-27)."""
import math

from pxlib import Canvas, DARK, N

WHITE = (0xfa, 0xfa, 0xf4)
GREY_L, GREY_M, GREY_D = (0xc8, 0xcc, 0xd4), (0x96, 0x9c, 0xa8), (0x62, 0x68, 0x76)
GOLD_L, GOLD_M, GOLD_D = (0xf6, 0xd6, 0x6b), (0xd9, 0xa5, 0x36), (0x9c, 0x6a, 0x1c)


def magic_balance():
    """An open spellbook with a four-point star rising out of it."""
    c = Canvas((0x2a, 0x17, 0x40), (0x45, 0x27, 0x63))
    cover_l, cover_d = (0x8e, 0x3f, 0xc2), (0x5e, 0x24, 0x8a)
    page_l, page_d = (0xf3, 0xe9, 0xd2), (0xd6, 0xc6, 0xa2)
    ink = (0x9a, 0x86, 0x66)
    # covers (a wide shallow V), then the pages on top
    for x in range(6, 34):
        dip = abs(x - 19.5) // 7
        top = 22 + (1 if x in (19, 20) else 0) - int(dip == 0) * 0
        c.rect(x, top + 2, x, 31 - int(abs(x - 19.5) > 12), cover_d if x > 19 else cover_l)
    for x in range(7, 33):
        if x in (19, 20):
            continue
        edge = abs(x - 19.5)
        top = 21 + int(edge < 3) + int(edge > 10)
        c.rect(x, top, x, 28 - int(edge > 11), page_l if x < 19 else page_d)
    c.rect(19, 23, 20, 30, cover_d)
    for y, (a, b) in ((23, (10, 16)), (25, (9, 17)), (27, (10, 15)), (23, (23, 29)), (25, (22, 30)), (27, (24, 29))):
        c.line(a, y, b, y, ink, solid=False)
    # star: a plus with a bright core and a glow
    glow = (0xb8, 0x8c, 0xf0)
    for i in range(-8, 9):
        w = 0 if abs(i) > 4 else 1
        for j in range(-w, w + 1):
            c.put(20 + j, 11 + i, GOLD_L if abs(i) < 3 else GOLD_M)
            c.put(20 + i, 11 + j, GOLD_L if abs(i) < 3 else GOLD_M)
    c.rect(19, 10, 21, 12, WHITE)
    for x, y in ((12, 6), (29, 15), (27, 6), (11, 15)):
        c.put(x, y, glow, solid=False)
    c.save('magic_balance_logo.png')


def realms():
    """A copper-cased portal frame with a swirling sea-and-sky portal inside."""
    c = Canvas((0x13, 0x1c, 0x3a), (0x22, 0x31, 0x5e))
    cu_l, cu_m, cu_d = (0xf0, 0x9a, 0x62), (0xc4, 0x6b, 0x3c), (0x87, 0x45, 0x26)
    x0, y0, x1, y1 = 9, 6, 30, 33
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            if x0 + 3 <= x <= x1 - 3 and y0 + 3 <= y <= y1 - 3:
                continue
            block = ((x - x0) // 3 + (y - y0) // 3) % 2
            lit = x - x0 < 1 or y - y0 < 1
            shade = x1 - x < 1 or y1 - y < 1
            c.put(x, y, cu_l if lit else (cu_d if shade else (cu_m if block else cu_l)))
    # portal: a spiral of teal and sky blue
    teal, sky, deep, foam = (0x2b, 0xb3, 0xb0), (0x8f, 0xd8, 0xf5), (0x1d, 0x5f, 0x9e), (0xe8, 0xfb, 0xff)
    cx, cy = (x0 + x1) / 2, (y0 + y1) / 2
    for y in range(y0 + 3, y1 - 2):
        for x in range(x0 + 3, x1 - 2):
            a = math.atan2(y - cy, x - cx)
            r = math.hypot(x - cx, y - cy)
            s = (a / (2 * math.pi) * 3 + r / 4.2) % 1
            col = deep if s < 0.4 else (teal if s < 0.75 else sky)
            if r < 1.6:
                col = foam
            c.put(x, y, col)
    # rivets
    for x, y in ((x0 + 1, y0 + 1), (x1 - 1, y0 + 1), (x0 + 1, y1 - 1), (x1 - 1, y1 - 1)):
        c.put(x, y, (0x5c, 0x2e, 0x18))
    for x, y in ((5, 8), (34, 13), (6, 27), (33, 30), (35, 21)):
        c.put(x, y, WHITE, solid=False)
    c.save('realms_logo.png')


def pack_tweaks():
    """A 3x3 crafting grid with a brass wrench across it."""
    c = Canvas((0x2b, 0x22, 0x1a), (0x45, 0x37, 0x29))
    slot, slot_edge_d, slot_edge_l = (0x8b, 0x8b, 0x8b), (0x37, 0x37, 0x37), (0xff, 0xff, 0xff)
    panel = (0xc6, 0xc6, 0xc6)
    c.rect(6, 6, 33, 33, panel)
    for gy in range(3):
        for gx in range(3):
            sx, sy = 8 + gx * 8, 8 + gy * 8
            c.rect(sx, sy, sx + 7, sy + 7, slot)
            c.line(sx, sy, sx + 7, sy, slot_edge_d)
            c.line(sx, sy, sx, sy + 7, slot_edge_d)
            c.line(sx + 1, sy + 7, sx + 7, sy + 7, slot_edge_l)
            c.line(sx + 7, sy + 1, sx + 7, sy + 7, slot_edge_l)
    # a few items in the grid: a gear, a stick, an ingot
    for x, y in ((11, 10), (12, 10), (10, 11), (13, 11), (10, 12), (13, 12), (11, 13), (12, 13)):
        c.put(x, y, GOLD_M)
    c.put(11, 11, GOLD_D); c.put(12, 12, GOLD_D); c.put(11, 12, GOLD_L); c.put(12, 11, GOLD_L)
    c.line(26, 30, 29, 27, (0x8a, 0x5a, 0x2c))
    c.rect(10, 27, 13, 28, (0xd8, 0xdc, 0xe2)); c.line(10, 29, 13, 29, GREY_D)
    # the wrench, brass, lower-left to upper-right
    br_l, br_m, br_d = (0xf2, 0xc5, 0x5a), (0xc9, 0x93, 0x2b), (0x8c, 0x5e, 0x14)
    for i in range(0, 20):
        x, y = 9 + i, 30 - i
        c.put(x, y, br_m); c.put(x + 1, y, br_l); c.put(x, y + 1, br_d)
    hx, hy = 29.5, 9.5
    jaw = set()
    for y in range(N):
        for x in range(N):
            dx, dy = x - hx, y - hy
            if math.hypot(dx, dy) > 4.8:
                continue
            along = (dx - dy) / math.sqrt(2)      # towards the upper right
            across = (dx + dy) / math.sqrt(2)
            if along > -0.5 and abs(across) < 1.6:
                jaw.add((x, y))                  # the open jaw
            else:
                c.put(x, y, br_l if dx + dy < 0 else br_m)
    for x, y in jaw:
        c.shape.discard((x, y))
    c.disc(8.5, 31.5, 2.6, lambda x, y, d: br_m)
    c.save('pack_tweaks_logo.png')


def thaumaturge_opac():
    """A claim shield on the border between a green claimed chunk and purple taint."""
    def bg(x, y):
        return (x + 2 * y) % 5 == 0
    c = Canvas((0x22, 0x3d, 0x22), (0x35, 0x5c, 0x33), bg)
    taint_d, taint_l = (0x3a, 0x1a, 0x48), (0x5f, 0x2d, 0x75)
    for y in range(3, 37):
        for x in range(20, 37):
            c.g[y][x] = taint_l if bg(x, y) else taint_d
    # taint tendrils reaching for the border, and the dashed claim line
    vein = (0x9b, 0x4f, 0xc4)
    for x, y in ((33, 8), (32, 9), (31, 9), (30, 10), (34, 26), (33, 27), (31, 27), (30, 28), (29, 28),
                 (35, 17), (34, 17), (33, 18)):
        c.g[y][x] = vein
    for y in range(3, 37):
        if y % 3 != 0:
            c.g[y][20] = (0xe8, 0xe0, 0x9a)
    # shield
    blue_l, blue_m, blue_d = (0x6f, 0xa8, 0xf0), (0x3a, 0x70, 0xc8), (0x24, 0x48, 0x8a)
    for y in range(8, 33):
        half = 10 if y < 22 else max(0, 10 - (y - 22))
        for x in range(20 - half, 20 + half + 1):
            edge = abs(x - 20) >= half - 1 or y == 8
            c.put(x, y, GOLD_M if edge else (blue_l if x < 20 else blue_m))
    c.rect(19, 11, 20, 27, WHITE)
    c.rect(13, 16, 27, 17, WHITE)
    c.put(20, 32, GOLD_D); c.put(21, 31, GOLD_D)
    for y in range(23, 31):
        half = max(0, 10 - (y - 22))
        for x in range(21, 20 + half):
            if c.get(x, y) == blue_m:
                c.put(x, y, blue_d)
    c.save('thaumaturge_opac_logo.png')


def botania_ars():
    """A balance with a Botania flower on one pan and an Ars Nouveau Source gem on the other."""
    c = Canvas((0x1b, 0x2a, 0x2f), (0x2b, 0x42, 0x48))
    # post, base and beam
    c.rect(19, 9, 20, 30, GOLD_M); c.line(19, 9, 19, 30, GOLD_L)
    c.rect(14, 31, 25, 32, GOLD_D); c.rect(16, 30, 23, 30, GOLD_M)
    c.rect(7, 10, 32, 11, GOLD_M); c.line(7, 10, 32, 10, GOLD_L)
    c.disc(19.5, 8.5, 1.8, lambda x, y, d: GOLD_L)
    # strings and pans
    for px in (10, 29):
        c.line(px - 3, 12, px - 4, 22, GREY_L)
        c.line(px + 3, 12, px + 4, 22, GREY_L)
        c.rect(px - 5, 23, px + 5, 23, GOLD_M)
        c.rect(px - 4, 24, px + 4, 24, GOLD_D)
    # Botania flower on the left pan: pink petals, yellow middle, green stem
    pink_l, pink_d = (0xf7, 0x9a, 0xc8), (0xd4, 0x5c, 0x9a)
    c.rect(10, 18, 10, 22, (0x3f, 0x9b, 0x3a))
    c.put(9, 20, (0x5f, 0xc2, 0x4e)); c.put(11, 21, (0x5f, 0xc2, 0x4e))
    for x, y in ((10, 13), (8, 15), (12, 15), (10, 17), (9, 14), (11, 14), (9, 16), (11, 16)):
        c.put(x, y, pink_l if y < 15 else pink_d)
    c.put(10, 15, (0xf8, 0xe0, 0x5c))
    # Source gem on the right pan: a purple diamond
    gem_l, gem_m, gem_d = (0xe0, 0xa8, 0xff), (0xa8, 0x5c, 0xe6), (0x6c, 0x2c, 0xa8)
    for y in range(14, 23):
        half = (y - 14) if y < 18 else (22 - y)
        for x in range(29 - half, 29 + half + 1):
            c.put(x, y, gem_l if x < 29 and y < 18 else (gem_d if x > 29 and y >= 18 else gem_m))
    c.put(28, 16, WHITE)
    c.save('botania_ars_logo.png')


def tooltip_fixes():
    """A Minecraft-style tooltip box, cracked and stitched back together with a needle and thread."""
    c = Canvas((0x1a, 0x1f, 0x2a), (0x29, 0x31, 0x42))
    fill = (0x14, 0x06, 0x1c)
    b_top, b_bot = (0x6a, 0x2c, 0xff), (0x32, 0x10, 0x8a)
    x0, y0, x1, y1 = 5, 8, 34, 29
    c.rect(x0 + 1, y0, x1 - 1, y1, fill)
    c.rect(x0, y0 + 1, x1, y1 - 1, fill)
    for y in range(y0 + 1, y1):
        col = tuple(round(b_top[i] + (b_bot[i] - b_top[i]) * (y - y0) / (y1 - y0)) for i in range(3))
        c.put(x0 + 1, y, col); c.put(x1 - 1, y, col)
    c.line(x0 + 2, y0 + 1, x1 - 2, y0 + 1, b_top)
    c.line(x0 + 2, y1 - 1, x1 - 2, y1 - 1, b_bot)
    # text lines: a white title and grey lines, left of the crack
    c.line(8, 12, 20, 12, WHITE, solid=False)
    c.line(8, 16, 21, 16, GREY_M, solid=False)
    c.line(8, 19, 19, 19, GREY_M, solid=False)
    c.line(8, 22, 21, 22, GREY_M, solid=False)
    c.line(8, 25, 16, 25, (0x5a, 0x9b, 0xf5), solid=False)
    for y in (16, 19, 22):
        c.line(30, y, 31, y, GREY_M, solid=False)
    # a jagged crack through the box, stitched with red thread
    gap = (0x3a, 0x44, 0x58)
    crack = [(26, 8), (25, 9), (25, 10), (26, 11), (27, 12), (26, 13), (25, 14), (25, 15), (26, 16), (27, 17),
             (27, 18), (26, 19), (25, 20), (25, 21), (26, 22), (27, 23), (26, 24), (25, 25), (25, 26), (26, 27),
             (27, 28), (26, 29)]
    for x, y in crack:
        c.put(x, y, gap)
    red_l, red_d = (0xf0, 0x52, 0x44), (0xa8, 0x24, 0x1e)
    for y in (11, 15, 19, 23, 27):
        c.put(23, y, red_d); c.put(24, y, red_l); c.put(25, y, red_l); c.put(26, y, red_l)
        c.put(27, y, red_l); c.put(28, y, red_d)
    # the needle above the box, trailing its thread into the top stitch
    for i in range(8):
        c.put(28 + i, 10 - i, GREY_L)
    c.put(35, 3, GREY_M); c.put(34, 3, DARK)
    c.line(28, 10, 28, 11, red_l)
    c.save('tooltip_fixes_logo.png')


def molten_metals():
    """A tipped crucible pouring a glowing stream into an ingot mould, with three coloured molten droplets."""
    c = Canvas((0x24, 0x12, 0x10), (0x3c, 0x1d, 0x16))
    hot_w, hot_y, hot_o, hot_r = (0xff, 0xf4, 0xc8), (0xff, 0xd0, 0x4a), (0xf5, 0x8a, 0x1e), (0xc4, 0x46, 0x12)
    # crucible: a tilted cup, top left, mouth pointing right
    iron_l, iron_m, iron_d = GREY_L, GREY_M, GREY_D
    cx, cy, ang = 12, 12, math.radians(-35)
    ca, sa = math.cos(ang), math.sin(ang)
    for y in range(40):
        for x in range(40):
            # rotate into the cup's frame
            u = (x - cx) * ca + (y - cy) * sa
            v = -(x - cx) * sa + (y - cy) * ca
            if -7 <= u <= 6 and -5.5 <= v <= 5.5 and not (u > 4.5 and abs(v) < 3.6):
                wall = abs(v) > 3.8 or u < -5.5
                if wall:
                    c.put(x, y, iron_l if v < 0 else (iron_d if v > 4.5 else iron_m))
                else:
                    c.put(x, y, hot_y if u > 1 else hot_o)
    # lip of the crucible
    c.put(18, 10, iron_l); c.put(19, 11, iron_m)
    # stream: falls from the lip to the mould, white-hot core
    for y in range(12, 28):
        sway = 0 if y < 16 else (1 if y < 22 else 0)
        x = 20 + sway
        c.put(x - 1, y, hot_o); c.put(x, y, hot_w if y % 3 else hot_y); c.put(x + 1, y, hot_o)
    # splash
    for x, y, col in ((18, 27, hot_y), (23, 27, hot_y), (17, 26, hot_o), (24, 26, hot_o)):
        c.put(x, y, col)
    # ingot mould: a dark trapezoid tray filled with glowing metal
    mould_l, mould_d = (0x6e, 0x5a, 0x52), (0x3e, 0x30, 0x2c)
    for y in range(28, 35):
        inset = (y - 28) // 2
        for x in range(9 + inset, 32 - inset):
            edge = y == 34 or x in (9 + inset, 31 - inset)
            c.put(x, y, mould_d if edge else mould_l)
    for x in range(11, 30):
        c.put(x, 28, hot_o)
        c.put(x, 29, hot_y if 13 <= x <= 27 else hot_o)
    c.line(14, 29, 26, 29, hot_w)
    # three droplets of other molten metals, top right: manasteel blue, void purple, platinum
    for (dx, dy, l, m) in ((30, 8, (0x9a, 0xdd, 0xff), (0x3a, 0x8c, 0xd8)),
                           (34, 14, (0xd2, 0x9a, 0xff), (0x7a, 0x3c, 0xc0)),
                           (29, 18, (0xe6, 0xf2, 0xf8), (0x9c, 0xae, 0xbc))):
        c.put(dx, dy - 2, m)
        c.rect(dx - 1, dy - 1, dx + 1, dy + 1, m)
        c.put(dx - 1, dy - 1, l); c.put(dx, dy - 1, l)
        c.put(dx, dy + 2, m)
    c.save('molten_metals_logo.png')


def ars_facio():
    """A brass Create cog inside a glowing Ars spell circle, with a Source gem at its hub."""
    c = Canvas((0x1c, 0x12, 0x2e), (0x2e, 0x1e, 0x48))
    ring_l, ring_m, ring_d = (0xb4, 0xf6, 0xf0), (0x3c, 0xd0, 0xc8), (0x1e, 0x86, 0x8c)
    rune = (0xe2, 0xa8, 0xff)
    cx, cy = 19.5, 19.5
    # spell circle: a double ring with rune marks between the rings (glow, not part of the outlined shape)
    for y in range(40):
        for x in range(40):
            d = math.hypot(x - cx, y - cy)
            a = math.atan2(y - cy, x - cx)
            if 15.2 <= d < 16.2:
                c.put(x, y, ring_m if (x + y) % 2 else ring_l, solid=False)
            elif 12.6 <= d < 13.4:
                c.put(x, y, ring_d, solid=False)
            elif 13.4 <= d < 15.2 and int((a + math.pi) / (2 * math.pi) * 24) % 3 == 0 and (x * 3 + y) % 2 == 0:
                c.put(x, y, rune, solid=False)
    # brass cog: a disc with eight identical teeth (rotated blocks) and a hole round the hub
    brass_l, brass_m, brass_d = (0xf6, 0xd0, 0x6e), (0xd2, 0x9a, 0x38), (0x8e, 0x5c, 0x1e)

    def tooth(x, y):
        for k in range(8):
            t = k * math.pi / 4
            r = (x - cx) * math.cos(t) + (y - cy) * math.sin(t)
            w = -(x - cx) * math.sin(t) + (y - cy) * math.cos(t)
            if 6.5 <= r <= 10.4 and abs(w) <= 1.9:
                return True
        return False

    for y in range(40):
        for x in range(40):
            d = math.hypot(x - cx, y - cy)
            if (d <= 7.6 or tooth(x, y)) and d >= 3.6:
                s_ = (x - cx) + (y - cy)
                shade = brass_l if s_ < -3 else (brass_d if s_ > 3 else brass_m)
                c.put(x, y, shade)
    # Source gem in the hub
    gem_l, gem_m, gem_d = (0xff, 0xc8, 0xff), (0xd8, 0x5a, 0xe8), (0x8c, 0x2a, 0xa8)
    for y in range(17, 23):
        for x in range(17, 23):
            if abs(x - cx) + abs(y - cy) <= 3.2:
                c.put(x, y, gem_l if (x < cx and y < cy) else (gem_d if x > cx and y > cy else gem_m))
    # sparkles
    for x, y in ((6, 6), (33, 8), (5, 31), (34, 33), (20, 2)):
        c.put(x, y, ring_l, solid=False)
    c.save('ars_facio_logo.png')


def neural_menagerie():
    """A circuit chip with gold pins and glowing traces, a green paw print lit up on its face."""
    c = Canvas((0x10, 0x1c, 0x1a), (0x18, 0x2c, 0x28))
    trace_l, trace_d = (0x7c, 0xf0, 0xb4), (0x2a, 0x8c, 0x64)
    # traces running out to the edges (glow, not part of the outlined shape)
    for y in (12, 19, 27):
        c.line(4, y, 9, y, trace_d, solid=False); c.line(30, y, 35, y, trace_d, solid=False)
        c.put(4, y, trace_l, solid=False); c.put(35, y, trace_l, solid=False)
    for x in (13, 20, 26):
        c.line(x, 4, x, 9, trace_d, solid=False); c.line(x, 30, x, 35, trace_d, solid=False)
        c.put(x, 4, trace_l, solid=False); c.put(x, 35, trace_l, solid=False)
    # gold pins on all four sides
    for i in range(12, 28, 3):
        c.rect(i, 8, i + 1, 9, GOLD_M); c.put(i, 8, GOLD_L)
        c.rect(i, 30, i + 1, 31, GOLD_M); c.put(i, 31, GOLD_D)
        c.rect(8, i, 9, i + 1, GOLD_M); c.put(8, i, GOLD_L)
        c.rect(30, i, 31, i + 1, GOLD_M); c.put(31, i, GOLD_D)
    # chip body with a bevelled edge
    body_l, body_m, body_d = (0x4a, 0x54, 0x5e), (0x30, 0x38, 0x42), (0x1e, 0x24, 0x2c)
    c.rect(10, 10, 29, 29, body_m)
    c.line(10, 10, 29, 10, body_l); c.line(10, 10, 10, 29, body_l)
    c.line(10, 29, 29, 29, body_d); c.line(29, 10, 29, 29, body_d)
    # paw print: a pad and four toes, bright in the middle
    paw_l, paw_m = (0xc8, 0xff, 0xdc), (0x4c, 0xd8, 0x8a)
    c.disc(19.5, 23.5, 3.7, lambda x, y, d: paw_l if d < 1.8 else paw_m)
    for tx, ty in ((13.5, 17.5), (17, 13.5), (22, 13.5), (25.5, 17.5)):
        c.disc(tx, ty, 1.6, lambda x, y, d: paw_l if d < 0.7 else paw_m)
    c.save('neural_menagerie_logo.png')


def twilight_rematch():
    """A glowing sigil disc in a twilight sky: a looping arrow round a gold crown, for a boss that comes back."""
    c = Canvas((0x14, 0x10, 0x2c), (0x22, 0x1a, 0x44), dither=lambda x, y: (x * 7 + y * 3) % 11 == 0)
    teal_l, teal_m, teal_d = (0xa8, 0xff, 0xe0), (0x3e, 0xd8, 0xa8), (0x1c, 0x86, 0x6c)
    cx, cy = 19.5, 19.5
    # sigil disc: a dark stone face with a bright rim
    stone_l, stone_m = (0x3a, 0x2e, 0x5e), (0x2a, 0x20, 0x48)
    c.disc(cx, cy, 15.5, lambda x, y, d: (teal_m if (x + y) % 2 else teal_l) if d > 14.5
           else (stone_l if (x - cx) + (y - cy) < -6 else stone_m))
    # looping arrow: three quarters of a ring, with its head at the gap
    for y in range(40):
        for x in range(40):
            d = math.hypot(x - cx, y - cy)
            a = math.degrees(math.atan2(y - cy, x - cx)) % 360
            if 9.3 <= d < 11.6 and not (300 <= a < 360):
                c.put(x, y, teal_l if d < 10.4 else teal_d)
    for i in range(4):   # arrow head on the ring's right-hand end, pointing up into the gap
        c.line(30 - i, 15 + i, 30 + i, 15 + i, teal_l if i < 2 else teal_m)
    # gold crown in the middle
    c.rect(14, 21, 25, 24, GOLD_M)
    c.line(14, 24, 25, 24, GOLD_D)
    for px in (14, 19, 20, 25):
        c.line(px, 21, px, 16, GOLD_L)
    for px, py in ((16, 19), (17, 18), (22, 18), (23, 19)):
        c.put(px, py, GOLD_M)
    c.put(14, 15, (0xff, 0x7a, 0x9c)); c.put(25, 15, (0xff, 0x7a, 0x9c)); c.rect(19, 15, 20, 15, teal_l)
    # stars
    for x, y in ((6, 6), (33, 5), (5, 30), (34, 34), (11, 35)):
        c.put(x, y, (0xe8, 0xe0, 0xff), solid=False)
    c.save('twilight_rematch_logo.png')


def boss_trophies():
    """A trophy on its blackstone stand with a gold top: a horned skull with glowing eyes, under a boss bar."""
    c = Canvas((0x2a, 0x0e, 0x12), (0x44, 0x16, 0x1c), dither=lambda x, y: (x * 3 + y * 5) % 9 == 0)
    stone_l, stone_m, stone_d = (0x5a, 0x55, 0x62), (0x3a, 0x36, 0x42), (0x24, 0x21, 0x2a)
    bone_l, bone_m, bone_d = (0xf2, 0xec, 0xdc), (0xcf, 0xc6, 0xae), (0x9a, 0x90, 0x7a)
    horn_l, horn_d = (0xb8, 0xae, 0x96), (0x7a, 0x70, 0x5e)
    eye, eye_glow = (0xff, 0x4a, 0x3a), (0xff, 0xb0, 0x60)
    bar_l, bar_d, bar_empty = (0xe8, 0x5c, 0xf0), (0xa0, 0x2c, 0xb0), (0x3c, 0x14, 0x40)
    # boss bar across the top
    c.rect(8, 6, 31, 8, DARK)
    c.rect(9, 7, 24, 7, bar_l)
    c.rect(25, 7, 30, 7, bar_empty)
    for x in range(9, 31, 4):
        c.put(x, 8, bar_d if x < 25 else bar_empty)
    # stand: a dark plinth with a gold top
    c.rect(9, 30, 30, 34, stone_m)
    c.rect(9, 30, 30, 30, stone_l)
    c.rect(9, 34, 30, 34, stone_d)
    c.rect(30, 30, 30, 34, stone_d)
    c.rect(11, 28, 28, 29, GOLD_M)
    c.rect(11, 28, 28, 28, GOLD_L)
    c.rect(28, 28, 28, 29, GOLD_D)
    # skull
    c.disc(19.5, 18.5, 6.6, lambda x, y, d: bone_l if (x < 19 and y < 18) else (bone_d if d > 5.6 else bone_m))
    c.rect(15, 22, 24, 27, bone_m)
    c.rect(15, 22, 16, 27, bone_l)
    c.rect(23, 22, 24, 27, bone_d)
    for x in (17, 19, 21):
        c.rect(x, 25, x, 27, DARK)
    # eyes and nose
    c.rect(15, 18, 17, 20, DARK)
    c.rect(22, 18, 24, 20, DARK)
    c.put(16, 19, eye)
    c.put(23, 19, eye)
    c.put(16, 18, eye_glow, solid=False)
    c.put(23, 18, eye_glow, solid=False)
    c.rect(19, 21, 20, 22, DARK)
    # horns curling up and out
    for i, (x, y) in enumerate(((13, 15), (12, 14), (11, 13), (10, 11), (10, 10), (11, 9))):
        c.put(x, y, horn_l if i < 3 else horn_d)
        c.put(x + 1, y, horn_d)
    for i, (x, y) in enumerate(((26, 15), (27, 14), (28, 13), (29, 11), (29, 10), (28, 9))):
        c.put(x, y, horn_d if i < 3 else horn_l)
        c.put(x - 1, y, horn_l)
    c.save('boss_trophies_logo.png')


def on_air():
    """A film camera with a red recording light, over a red "REC" badge with its dot."""
    c = Canvas((0x16, 0x1a, 0x2e), (0x26, 0x2c, 0x4a), dither=lambda x, y: (x + 2 * y) % 5 == 0)
    body_l, body_m, body_d = (0x6a, 0x70, 0x80), (0x46, 0x4b, 0x5a), (0x2c, 0x30, 0x3c)
    reel_l, reel_m, reel_d = (0xb4, 0xba, 0xc6), (0x86, 0x8c, 0x9a), (0x5a, 0x60, 0x6e)
    red_l, red_m, red_d = (0xff, 0x6a, 0x64), (0xe0, 0x22, 0x2a), (0x98, 0x12, 0x1a)
    glass_l, glass_d = (0x9c, 0xd8, 0xf0), (0x3a, 0x6c, 0x8a)
    # two film reels on top
    for cx in (11.5, 20.5):
        c.disc(cx, 10.5, 4.2, lambda x, y, d: reel_d if d > 3.4 else (reel_l if (x < cx and y < 10.5) else reel_m))
        c.rect(int(cx), 10, int(cx) + 1, 11, DARK)
    # camera body
    c.rect(7, 15, 25, 26, body_m)
    c.rect(7, 15, 25, 15, body_l)
    c.rect(7, 15, 7, 26, body_l)
    c.rect(7, 26, 25, 26, body_d)
    c.rect(25, 15, 25, 26, body_d)
    # lens hood flaring out to the right, glass at the front
    c.rect(26, 18, 28, 23, body_d)
    c.rect(29, 16, 32, 25, body_m)
    c.rect(29, 16, 32, 16, body_l)
    c.rect(29, 25, 32, 25, body_d)
    c.rect(32, 17, 32, 24, glass_d)
    c.put(32, 18, glass_l)
    c.put(32, 19, glass_l)
    # the recording light
    c.disc(11.0, 19.0, 1.7, lambda x, y, d: red_l if (x <= 10 and y <= 18) else red_m)
    c.put(13, 18, (0xff, 0xa0, 0x90), solid=False)
    # badge: a red pill with a white dot and REC
    c.rect(8, 29, 31, 35, red_m)
    c.rect(9, 29, 30, 29, red_l)
    c.rect(9, 35, 30, 35, red_d)
    for y in (29, 35):
        c.put(8, y, None, solid=False)
        c.put(31, y, None, solid=False)
    c.shape.discard((8, 29)); c.shape.discard((31, 29)); c.shape.discard((8, 35)); c.shape.discard((31, 35))
    c.disc(12.5, 32.0, 1.6, lambda x, y, d: WHITE)
    font = {'R': ('###', '#.#', '##.', '#.#', '#.#'), 'E': ('###', '#..', '##.', '#..', '###'),
            'C': ('###', '#..', '#..', '#..', '###')}
    x0 = 17
    for ch in 'REC':
        for dy, row in enumerate(font[ch]):
            for dx, v in enumerate(row):
                if v == '#':
                    c.put(x0 + dx, 30 + dy, WHITE)
        x0 += 4
    c.save('on_air_logo.png')


def lean_gears():
    """A big andesite cog meshed with a small brass one, and a feather drifting off: gears that weigh nothing."""
    c = Canvas((0x14, 0x2e, 0x2a), (0x1f, 0x44, 0x3d))
    st_l, st_m, st_d = (0xc3, 0xc8, 0xc2), (0x93, 0x9a, 0x94), (0x5f, 0x67, 0x62)

    def cog(cx, cy, r, teeth, l, m, d, turn=0.0):
        for y in range(N):
            for x in range(N):
                dist = math.hypot(x - cx, y - cy)
                a = (math.atan2(y - cy, x - cx) + turn) / (2 * math.pi) * teeth % 1
                if dist > r + (2.2 if a < 0.5 else 0) or dist < r * 0.24:
                    continue
                lit = (x - cx) + (y - cy)
                col = m if r * 0.5 < dist < r * 0.72 else (l if lit < -r * 0.35 else (d if lit > r * 0.6 else m))
                if r * 0.42 < dist < r * 0.5:
                    col = d
                c.put(x, y, col)
    cog(15.5, 23.5, 9.5, 10, st_l, st_m, st_d)
    cog(29.0, 30.0, 3.6, 6, GOLD_L, GOLD_M, GOLD_D, 0.4)
    # the feather: a curved quill with vanes on both sides
    mint, mint_d = (0xb8, 0xf5, 0xdc), (0x6f, 0xd0, 0xa8)
    for i in range(57):
        i /= 4
        x, y = 34 - i * 0.95, 6 + i * 0.78 + (i * i) * 0.012
        w = 3.4 if 3 <= i <= 9 else (2.2 if 1 <= i <= 11 else 0)
        for k in range(1, int(w * 2) + 1):
            c.put(round(x - k * 0.25), round(y - k * 0.45), WHITE)
            c.put(round(x + k * 0.25), round(y + k * 0.45), mint)
    for i in range(57):
        i /= 4
        c.put(round(34 - i * 0.95), round(6 + i * 0.78 + (i * i) * 0.012), mint_d)
    c.save('lean_gears_logo.png')


def octo_arms_utility():
    """Two copper mechanical arms out of a round tank: one holds a blueprint, the other a block, with air bubbles."""
    c = Canvas((0x12, 0x24, 0x3e), (0x1c, 0x37, 0x5a))
    cu_l, cu_m, cu_d = (0xf0, 0x9a, 0x62), (0xc4, 0x6b, 0x3c), (0x87, 0x45, 0x26)
    # segmented arms, thick at the tank
    for sign in (-1, 1):
        for i in range(60):
            t = i / 59
            x = 19.5 + sign * (4 + 9.5 * math.sin(t * math.pi * 0.62))
            y = 28 - 15 * t + 3 * math.sin(t * math.pi)
            r = 2.3 - 1.0 * t
            seg = int(t * 11) % 2
            c.disc(x, y, r, lambda px, py, d, x=x, seg=seg: cu_l if px < x - 0.5 else (cu_m if seg else cu_d))
    # the tank
    c.disc(19.5, 28.5, 6.2, lambda x, y, d: GOLD_D if d > 5 else (GOLD_L if (x < 18 and y < 28) else GOLD_M))
    c.disc(19.5, 28.5, 3.0, lambda x, y, d: (0x9c, 0xe4, 0xf4) if (x < 19 and y < 28) else (0x4a, 0xa6, 0xcc))
    # blueprint
    c.rect(5, 6, 14, 13, (0x2f, 0x6f, 0xd0))
    c.rect(5, 6, 14, 6, (0x7f, 0xb2, 0xf4))
    for a, b, x, y in ((7, 8, 12, 8), (7, 11, 12, 11), (7, 8, 7, 11), (12, 8, 12, 11)):
        c.line(a, b, x, y, WHITE)
    # block
    c.rect(25, 6, 33, 13, (0xb0, 0x86, 0x50))
    c.rect(25, 6, 33, 6, (0xd6, 0xae, 0x74))
    c.rect(33, 7, 33, 13, (0x7c, 0x5a, 0x32))
    c.line(25, 10, 32, 10, (0x7c, 0x5a, 0x32))
    c.line(29, 7, 29, 9, (0x7c, 0x5a, 0x32))
    for x, y in ((19, 17), (21, 13), (18, 9), (20, 5)):
        c.put(x, y, (0xd8, 0xf6, 0xff), solid=False)
    c.save('octo_arms_utility_logo.png')


def grudge():
    """A horned monster's face with a healed scar through one eye, and the tally it keeps."""
    c = Canvas((0x1c, 0x10, 0x22), (0x2a, 0x18, 0x32))
    skin, lite, shade = (0x5f, 0x7f, 0x63), (0x7f, 0xa0, 0x7c), (0x42, 0x5b, 0x4a)
    bone, bone_d = (0xe8, 0xdc, 0xbc), (0xb5, 0xa3, 0x7c)
    for y in range(11, 28):
        w = 9 if y < 21 else 9 - (y - 20) // 2
        for x in range(20 - w, 20 + w):
            c.put(x, y, lite if x < 20 - w + 3 else shade if x >= 20 + w - 3 else skin)
    for i, (dx, dy) in enumerate(((9, 12), (10, 11), (11, 10), (12, 9), (12, 8), (12, 7), (11, 6))):
        for s in (-1, 1):
            x = 20 + s * dx - (1 if s > 0 else 0)
            c.put(x, dy, bone if i > 1 else bone_d)
            c.put(x, dy + 1, bone_d)
            c.put(x - s, dy + 1, bone_d if i < 3 else bone)
    for x in range(13, 27):
        c.put(x, 15 + (0 if x in (19, 20) else 0), shade)
    for x in range(13, 18):
        c.put(x, 14 + (x - 13) // 2, DARK)
        c.put(39 - x, 14 + (x - 13) // 2, DARK)
    for x in (14, 15, 16):
        c.put(x, 17, (0xff, 0xb0, 0x30))
        c.put(x, 18, (0xe0, 0x5a, 0x20))
    for x in (23, 24, 25):
        c.put(x, 17, (0xc8, 0xc8, 0xd0))
        c.put(x, 18, (0x90, 0x90, 0x9c))
    for i in range(11):
        c.put(26 - i // 3, 12 + i, (0xd8, 0x8c, 0x86))
    for x in range(15, 25):
        c.put(x, 23, DARK)
    for x in (16, 23):
        c.put(x, 22, bone)
        c.put(x, 21, bone_d)
    for i in range(4):
        c.line(10 + i * 4, 31, 10 + i * 4, 35, (0xd9, 0x3a, 0x3a))
    c.line(8, 35, 24, 31, (0xff, 0x7a, 0x5c))
    c.line(29, 31, 29, 35, (0xd9, 0x3a, 0x3a))
    c.save('grudge_logo.png')


def lively_mobs():
    """A small long-eared creature in mid hop, with the arcs of its jump."""
    c = Canvas((0x10, 0x2a, 0x26), (0x18, 0x38, 0x31))
    fur, lite, shade = (0xe0, 0x8f, 0x4a), (0xf6, 0xb8, 0x72), (0xa8, 0x5f, 0x30)
    cream, mint = (0xfb, 0xe9, 0xc8), (0x7f, 0xe3, 0xb8)
    for y in range(16, 24):
        for x in range(12, 26):
            if (x in (12, 25)) and y in (16, 23):
                continue
            c.put(x, y, lite if y < 18 else shade if y > 21 else fur)
    for y in range(11, 20):
        for x in range(22, 32):
            if (x in (22, 31)) and y in (11, 19):
                continue
            c.put(x, y, lite if y < 13 else cream if y > 16 and x > 26 else fur)
    for i in range(6):
        c.put(23 - i // 2, 10 - i, fur)
        c.put(24 - i // 2, 10 - i, cream if 0 < i < 5 else lite)
        c.put(28 - i // 3, 10 - i, fur)
        c.put(29 - i // 3, 10 - i, lite)
    c.rect(28, 14, 28, 15, DARK)
    c.put(31, 16, (0x5a, 0x2c, 0x24))
    c.line(25, 23, 29, 26, fur)
    c.line(24, 23, 28, 26, fur)
    c.line(24, 24, 28, 27, shade)
    c.line(13, 23, 9, 27, fur)
    c.line(14, 23, 10, 27, fur)
    c.line(14, 24, 10, 28, shade)
    c.disc(10, 15, 2.6, lambda x, y, d: cream if d < 1.6 else lite)
    for x, y in ((7, 32), (10, 30), (29, 30), (32, 32)):
        c.put(x, y, mint)
    for x in range(12, 29):
        c.put(x, 33, (0x0a, 0x1a, 0x18), False)
        if 14 < x < 26:
            c.put(x, 34, (0x0a, 0x1a, 0x18), False)
    c.line(5, 26, 8, 20, mint, False)
    c.line(5, 20, 7, 16, mint, False)
    c.line(33, 22, 34, 26, mint, False)
    c.save('lively_mobs_logo.png')


for f in (magic_balance, realms, pack_tweaks, thaumaturge_opac, botania_ars, tooltip_fixes, molten_metals, ars_facio,
          neural_menagerie, twilight_rematch, boss_trophies, on_air, lean_gears, octo_arms_utility, grudge, lively_mobs):
    f()
print('saved')
