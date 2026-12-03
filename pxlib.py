"""Shared helpers for the companion-mod placeholder logos: a 40x40 grid in the style of the earlier ones (gold frame,
dark outline round the subject, dithered background), scaled to 400x400."""
import math

from PIL import Image

N = 40
DARK = (0x18, 0x14, 0x1c)
GOLD_L, GOLD_D = (0xf1, 0xc9, 0x5c), (0xa8, 0x74, 0x1f)


class Canvas:
    def __init__(self, bg_dark, bg_light, dither=lambda x, y: (x + 2 * y) % 5 == 0):
        self.g = [[None] * N for _ in range(N)]
        self.shape = set()
        self.bg_dark = bg_dark
        for y in range(3, N - 3):
            for x in range(3, N - 3):
                self.g[y][x] = bg_light if dither(x, y) else bg_dark

    def put(self, x, y, c, solid=True):
        if 0 <= x < N and 0 <= y < N:
            self.g[y][x] = c
            if solid:
                self.shape.add((x, y))

    def get(self, x, y):
        return self.g[y][x] if 0 <= x < N and 0 <= y < N else None

    def rect(self, x0, y0, x1, y1, c, solid=True):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.put(x, y, c, solid)

    def line(self, x0, y0, x1, y1, c, solid=True):
        steps = max(abs(x1 - x0), abs(y1 - y0), 1)
        for i in range(steps + 1):
            self.put(round(x0 + (x1 - x0) * i / steps), round(y0 + (y1 - y0) * i / steps), c, solid)

    def disc(self, cx, cy, r, fn, solid=True):
        """fn(x, y, dist) -> colour or None, for every cell within r of (cx, cy)."""
        for y in range(N):
            for x in range(N):
                d = math.hypot(x - cx, y - cy)
                if d <= r:
                    c = fn(x, y, d)
                    if c is not None:
                        self.put(x, y, c, solid)

    def outline(self, colour=DARK):
        for y in range(N):
            for x in range(N):
                if (x, y) not in self.shape and any((x + dx, y + dy) in self.shape
                                                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                    self.g[y][x] = colour

    def frame(self):
        for i in range(N):
            for x, y in ((i, 0), (i, N - 1), (0, i), (N - 1, i)):
                self.g[y][x] = DARK
        for i in range(1, N - 1):
            self.g[1][i] = GOLD_L
            self.g[i][1] = GOLD_L
            self.g[N - 2][i] = GOLD_D
            self.g[i][N - 2] = GOLD_D
        for i in range(2, N - 2):
            for x, y in ((i, 2), (i, N - 3), (2, i), (N - 3, i)):
                self.g[y][x] = DARK
        for x, y in ((1, 1), (N - 2, 1), (1, N - 2), (N - 2, N - 2)):
            self.g[y][x] = DARK

    def save(self, path):
        self.outline()
        self.frame()
        img = Image.new('RGB', (N, N))
        for y in range(N):
            for x in range(N):
                img.putpixel((x, y), self.g[y][x] or self.bg_dark)
        img.resize((400, 400), Image.NEAREST).save(path, optimize=True)
