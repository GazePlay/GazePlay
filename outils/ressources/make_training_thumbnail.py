"""Makes the thumbnail of "Entraînement" (Training, GazePlayEmmanuel; gazeplay-core: data/common/Thumbnails/training.png),
drawn for the project on 1/12/2026 from the mockups of the game: the corridor, the amber key in its ring, the blue lock.
Same license as GazePlay Learning (GPL-3.0-or-later).

python make_training_thumbnail.py <data/common/Thumbnails folder>
960 x 540, RGB, like the other thumbnails.
"""
import os
import sys

from PIL import Image, ImageDraw

SCALE = 4  # drawn 4 times larger, then reduced: smooth edges
W, H = 960, 540
WALL = (58, 70, 86)
FLOOR = (246, 243, 236)
INK = (27, 34, 48)
KEY = (242, 178, 51)
ACCENT = (31, 95, 175)
RING_BACK = (221, 214, 200)


def s(value):
    return int(round(value * SCALE))


def box(x0, y0, x1, y1):
    return [s(x0), s(y0), s(x1), s(y1)]


def main(folder):
    image = Image.new("RGB", (s(W), s(H)), WALL)
    draw = ImageDraw.Draw(image)
    # The corridor
    draw.rounded_rectangle(box(60, 170, 900, 370), radius=s(28), fill=FLOOR)
    # The ring around the key, two thirds full
    cx, cy, r = 190, 270, 82
    draw.ellipse(box(cx - r, cy - r, cx + r, cy + r), fill=(255, 255, 255), outline=RING_BACK, width=s(14))
    draw.arc(box(cx - r, cy - r, cx + r, cy + r), start=-90, end=150, fill=ACCENT, width=s(14))
    # The key (120 x 60 drawing of the game, times 1.1)
    k = 1.1
    def kx(x):
        return cx + x * k
    def ky(y):
        return cy + y * k
    draw.rectangle(box(kx(28), ky(3), kx(36), ky(17)), fill=KEY, outline=INK, width=s(4))
    draw.rectangle(box(kx(42), ky(3), kx(50), ky(13)), fill=KEY, outline=INK, width=s(4))
    draw.rounded_rectangle(box(kx(-24), ky(-5), kx(50), ky(5)), radius=s(3), fill=KEY, outline=INK, width=s(4))
    draw.ellipse(box(kx(-54), ky(-16), kx(-22), ky(16)), fill=KEY, outline=INK, width=s(4))
    draw.ellipse(box(kx(-44), ky(-6), kx(-32), ky(6)), fill=(255, 255, 255), outline=INK, width=s(3))
    # The way, dotted
    for x in range(300, 690, 34):
        draw.rounded_rectangle(box(x, 266, x + 18, 274), radius=s(3), fill=(201, 195, 182))
    # The lock
    lx, ly, lr = 790, 270, 70
    draw.ellipse(box(lx - lr, ly - lr, lx + lr, ly + lr), fill=ACCENT, outline=INK, width=s(4))
    draw.ellipse(box(lx - 18, ly - 32, lx + 18, ly + 4), fill=(255, 255, 255))
    draw.polygon([(s(lx - 11), s(ly - 6)), (s(lx + 11), s(ly - 6)), (s(lx + 18), s(ly + 34)),
                  (s(lx - 18), s(ly + 34))], fill=(255, 255, 255))
    image = image.resize((W, H), Image.LANCZOS)
    image.save(os.path.join(folder, "training.png"), optimize=True)


if __name__ == "__main__":
    main(sys.argv[1])
