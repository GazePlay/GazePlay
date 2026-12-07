"""Makes the thumbnail of "Suivre le chemin" (Follow, GazePlayEmmanuel; gazeplay-core: data/common/Thumbnails/follow.png),
drawn for the project on 2/12/2026 from the mockups of the game: a small maze, the boy (version A of the mockups) in his ring in the square of the
start, a blue key, the blue door and the ruby behind it (orange before 7/12/2026: no longer a color of the keys). It replaces the thumbnail of the former game (with Biboule).
Same license as GazePlay Learning (GPL-3.0-or-later).

Also the thumbnail of the open maze (2/12/2026): the same, most of its walls taken away.
7/12/2026 (client's request): the open maze is now "Suivre le chemin" (follow.png), and the maze "Suivre le chemin 2"
(follow2.png).

python make_follow_thumbnail.py <data/common/Thumbnails folder>
960 x 540, RGB, like the other thumbnails.
"""
import os
import re
import sys

from PIL import Image, ImageDraw

SCALE = 4  # drawn 4 times larger, then reduced: smooth edges
W, H = 960, 540
FLOOR = (246, 243, 236)
WALL = (58, 70, 86)
START = (227, 220, 203)
INK = (27, 34, 48)
KEY = (31, 99, 214)
RING = (242, 100, 58)  # the ring, always orange (#F2643A) since 7/12/2026
RUBY = (194, 38, 58)
FACETS = (232, 121, 138)

# A maze of 7 x 4 boxes of 110 pixels: the walls as (column, line) to (column, line) on the grid of the corners
BOX = 110
LEFT = (W - 7 * BOX) // 2
TOP = (H - 4 * BOX) // 2
WALLS = [
    ((0, 0), (7, 0)), ((7, 0), (7, 4)), ((0, 4), (7, 4)), ((0, 0), (0, 4)),
    ((1, 0), (1, 1)), ((1, 2), (1, 4)), ((2, 1), (2, 3)), ((2, 1), (3, 1)),
    ((3, 2), (5, 2)), ((4, 0), (4, 1)), ((5, 1), (6, 1)), ((5, 2), (5, 3)),
    ((6, 2), (6, 3)), ((6, 3), (7, 3)), ((3, 3), (4, 3)),
]

# "Suivre le chemin 2": the border, a few walls left here and there, and the wall over the ruby
OPEN_WALLS = [
    ((0, 0), (7, 0)), ((7, 0), (7, 4)), ((0, 4), (7, 4)), ((0, 0), (0, 4)),
    ((1, 1), (2, 1)), ((2, 2), (2, 3)), ((4, 2), (5, 2)), ((5, 0), (5, 1)), ((6, 3), (7, 3)), ((1, 3), (1, 4)),
]


def s(value):
    return int(round(value * SCALE))


def px(column, line):
    return LEFT + column * BOX, TOP + line * BOX


def center(column, line):
    x, y = px(column, line)
    return x + BOX / 2, y + BOX / 2


def key(draw, cx, cy, k):
    def kx(x):
        return cx + x * k

    def ky(y):
        return cy + y * k
    draw.rectangle([s(kx(28)), s(ky(3)), s(kx(36)), s(ky(17))], fill=KEY, outline=INK, width=s(4 * k))
    draw.rectangle([s(kx(42)), s(ky(3)), s(kx(50)), s(ky(13))], fill=KEY, outline=INK, width=s(4 * k))
    draw.rounded_rectangle([s(kx(-24)), s(ky(-5)), s(kx(50)), s(ky(5))], radius=s(3 * k), fill=KEY, outline=INK,
                           width=s(4 * k))
    draw.ellipse([s(kx(-54)), s(ky(-16)), s(kx(-22)), s(ky(16))], fill=KEY, outline=INK, width=s(4 * k))
    draw.ellipse([s(kx(-44)), s(ky(-6)), s(kx(-32)), s(ky(6))], fill=FLOOR, outline=INK, width=s(3 * k))


# The boy, version A of the mockups (2/12/2026): the paths of FollowDrawings.boy, on 100 x 200 units
BOY = [
    ("M36 22 Q36 6 50 5 Q64 6 64 22 L64 30 L36 30 Z", "#5A3E2B"),
    ("M31 102 L50 102 L49.5 116 L47.5 178 L35 178 L32.5 140 Z", "#41536E"),
    ("M50 102 L69 102 L67.5 140 L65 178 L52.5 178 L50.5 116 Z", "#41536E"),
    ("M34 176 L48 176 L48.5 184 Q48 188 44 188 L30 188 Q27 188 28 184 Q29 179 34 176 Z", "#4A3428"),
    ("M52 176 L66 176 Q71 179 72 184 Q73 188 70 188 L56 188 Q52 188 51.5 184 Z", "#4A3428"),
    ("M21 96 Q20 106 24 107 Q29 107 29.5 97 Z", "#E9C4A0"),
    ("M79 96 Q80 106 76 107 Q71 107 70.5 97 Z", "#E9C4A0"),
    ("M33 50 Q25 52 24 64 L21 96 L29.5 97 L32.5 66 Z", "#2F5646"),
    ("M67 50 Q75 52 76 64 L79 96 L70.5 97 L67.5 66 Z", "#2F5646"),
    ("M45 36 L55 36 L55 47 L45 47 Z", "#D4A880"),
    ("M33 50 Q35 45 44 44 L50 47 L56 44 Q65 45 67 50 L69 104 L31 104 Z", "#3F6E5A"),
    ("M31 101 L69 101 L69 105 L31 105 Z", "#41536E"),
    ("M44 44 L50 51 L56 44 L53 43 L50 46 L47 43 Z", "#3F6E5A"),
    ("M37.5 24 Q34 24 34.5 29 Q35 33 38 32 Z", "#E9C4A0"),
    ("M62.5 24 Q66 24 65.5 29 Q65 33 62 32 Z", "#E9C4A0"),
    ("M50 7 Q63 7 63 24 Q63 36 56 40 Q50 43 44 40 Q37 36 37 24 Q37 7 50 7 Z", "#E9C4A0"),
    ("M36.5 22 Q36 8 50 6.5 Q63 7 63.5 20 Q60 13 52 14 Q46 15 42 13 Q39 16 36.5 22 Z", "#5A3E2B"),
]


def flatten(path):
    """The points of a path made of M, L, Q and Z only (curves cut in 12)."""
    tokens = re.findall(r"[MLQZ]|-?[0-9.]+", path)
    points = []
    i = 0
    while i < len(tokens):
        command = tokens[i]
        if command in ("M", "L"):
            points.append((float(tokens[i + 1]), float(tokens[i + 2])))
            i += 3
        elif command == "Q":
            x0, y0 = points[-1]
            cx, cy, x1, y1 = (float(v) for v in tokens[i + 1:i + 5])
            for step in range(1, 13):
                u = step / 12
                points.append(((1 - u) ** 2 * x0 + 2 * (1 - u) * u * cx + u * u * x1,
                               (1 - u) ** 2 * y0 + 2 * (1 - u) * u * cy + u * u * y1))
            i += 5
        else:
            i += 1
    return points


def boy(draw, cx, cy, height):
    """The boy, centered on (cx, cy), of the given height."""
    k = height / 200

    def p(x, y):
        return s(cx + (x - 50) * k), s(cy + (y - 100) * k)
    for path, color in BOY:
        points = [p(x, y) for x, y in flatten(path)]
        draw.polygon(points, fill=color, outline=INK, width=s(1.6 * k * 1.4))
    for ex in (45, 55):
        draw.ellipse([*p(ex - 1.6, 23.4), *p(ex + 1.6, 26.6)], fill=INK)
    draw.line([p(46.5, 34.5), p(50, 35.8), p(53.5, 34.5)], fill="#9A5A48", width=s(1.3 * k))


def main(folder, walls=WALLS, name="follow.png"):
    image = Image.new("RGB", (s(W), s(H)), FLOOR)
    draw = ImageDraw.Draw(image)
    # The square of the start, in the middle of the maze
    sx, sy = px(3, 1)
    draw.rounded_rectangle([s(sx + 7), s(sy + 7), s(sx + BOX - 7), s(sy + BOX - 7)], radius=s(6), fill=START)
    for (a, b) in walls:
        x0, y0 = LEFT + a[0] * BOX, TOP + a[1] * BOX
        x1, y1 = LEFT + b[0] * BOX, TOP + b[1] * BOX
        draw.line([s(x0), s(y0), s(x1), s(y1)], fill=WALL, width=s(13))
        for x, y in ((x0, y0), (x1, y1)):
            draw.ellipse([s(x - 6.5), s(y - 6.5), s(x + 6.5), s(y + 6.5)], fill=WALL)
    # The boy in his ring, two thirds full
    cx, cy = center(3, 1)
    r = 47
    draw.ellipse([s(cx - r), s(cy - r), s(cx + r), s(cy + r)], fill=(255, 255, 255), outline=(221, 214, 200),
                 width=s(8))
    draw.arc([s(cx - r), s(cy - r), s(cx + r), s(cy + r)], start=-90, end=150, fill=RING, width=s(8))
    boy(draw, cx, cy + 1, 84)
    # The key, the door (on the edge between the boxes (5, 3) and (6, 3), the only way to the ruby) and the ruby
    kx, ky = center(0, 3)
    key(draw, kx + 4, ky, 0.8)
    dx = LEFT + 6 * BOX
    dy = TOP + 3.5 * BOX
    draw.rounded_rectangle([s(dx - 13), s(dy - 47), s(dx + 13), s(dy + 47)], radius=s(5), fill=KEY, outline=INK,
                           width=s(4))
    draw.ellipse([s(dx - 5), s(dy - 12), s(dx + 5), s(dy - 2)], fill=FLOOR)
    draw.polygon([(s(dx - 3), s(dy - 4)), (s(dx + 3), s(dy - 4)), (s(dx + 5), s(dy + 9)), (s(dx - 5), s(dy + 9))],
                 fill=FLOOR)
    rx, ry = center(6, 3)
    k = 0.6

    def rp(x, y):
        return s(rx + x * k), s(ry + y * k)
    draw.polygon([rp(-42, -14), rp(-22, -40), rp(22, -40), rp(42, -14), rp(0, 42)], fill=RUBY, outline=INK,
                 width=s(4))
    draw.line([rp(-40, -14), rp(40, -14)], fill=FACETS, width=s(2))
    draw.line([rp(-22, -38), rp(-10, -14), rp(0, 38)], fill=FACETS, width=s(2))
    draw.line([rp(22, -38), rp(10, -14), rp(0, 38)], fill=FACETS, width=s(2))
    image = image.resize((W, H), Image.LANCZOS)
    image.save(os.path.join(folder, name), optimize=True)


if __name__ == "__main__":
    main(sys.argv[1], WALLS, "follow2.png")
    main(sys.argv[1], OPEN_WALLS, "follow.png")
