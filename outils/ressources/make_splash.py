"""Draws the loading screen shown by Java when GazePlay Emmanuel starts (maintainer's request of 30/11/2026, point A11:
the application took time to show and nothing said that it was starting): splash.png, an image of 640 x 400, given to
Java by the option -splash of the shortcuts of the installer, of the launch scripts and of the shortcuts of the games
(gazeplay-dist/src/main/splash/splash.png, in the folder lib of the distributions).

The design is the one chosen by the maintainer on the page of the mockups (screen E): the title "GazePlay Emmanuel" (written since 2/12/2026,
in place of the image of GAZE PLAY Learning),
the Biboule of the "Bravo" screen on the first of three dots, lit, and "Chargement en cours…". It is still: an
animated GIF was jerky while Java loads the application (maintainer's feedback of 30/11/2026). As soon as JavaFX runs,
the same screen drawn by JavaFX (SplashView, BibouleDots) takes its place at the same place and animates it from this
very moment: the Biboule then jumps from dot to dot, as on the mockup. Same license as GazePlay Learning
(GPL-3.0-or-later); the Fredoka font is under the OFL 1.1.

python outils/ressources/make_splash.py gazeplay-dist/src/main/splash/splash.png
Pillow is required. The text is in French only: Java shows the image before the settings, hence the language, are read.
The frame() function draws any moment of the animation (2.4 s per cycle), as the CSS of the mockup.
"""
import math
import os
import sys

from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")
CORE = os.path.join(ROOT, "gazeplay-core", "src", "main", "resources", "data")
BIBOULE = os.path.join(CORE, "common", "images", "bravo-1.png")
FONT = os.path.join(CORE, "fonts", "Fredoka-SemiBold.ttf")

W, H = 640, 400
SCALE = 3                      # drawn 3 times larger, then reduced: smooth edges
BACKGROUND = (255, 247, 238)   # #FFF7EE, the background of the menus
BORDER = (240, 223, 203)       # #F0DFCB
TEXT = (43, 33, 24)            # #2B2118
ACCENT = (242, 100, 58)        # #F2643A, the color of "Emmanuel" in the title of the menu
SHADOW = (43, 33, 24)
DOTS = [(232, 54, 79), (242, 183, 5), (30, 158, 74)]  # red, yellow and green of the logo

CYCLE = 2.4                    # seconds: three jumps
FPS = 25
TITLE_SIZE = 44                # pixels, as in SplashView
TITLE_GAP = 10                 # between "GazePlay" and "Emmanuel"
BIBOULE_WIDTH = 70
DOT = 20
DOT_STEP = 64                  # between the centers of two dots
JUMP = 44                      # height of a jump


def ease_in_out(t):
    """The CSS "ease-in-out" curve, approximated."""
    return 0.5 - 0.5 * math.cos(math.pi * t)


def ease_out(t):
    return 1 - (1 - t) ** 2


def keyframes(t, frames, easing):
    """Value at time t (0 to 1) between keyframes [(time, value), ...]."""
    for (t0, v0), (t1, v1) in zip(frames, frames[1:]):
        if t0 <= t <= t1:
            k = 0 if t1 == t0 else easing((t - t0) / (t1 - t0))
            return v0 + (v1 - v0) * k
    return frames[-1][1]


def mix(color, alpha):
    """A color drawn with an opacity over the background (the GIF has no partial transparency)."""
    return tuple(round(c * alpha + b * (1 - alpha)) for c, b in zip(color, BACKGROUND))


def frame(time, logo, biboule, font):
    s = SCALE
    image = Image.new("RGB", (W * s, H * s), BACKGROUND)
    draw = ImageDraw.Draw(image)
    draw.rectangle([0, 0, W * s - 1, H * s - 1], outline=BORDER, width=2 * s)

    # The logo, then the zone of the jumps (130 px), then the text, centered as in the mockup
    logo_h = logo.height
    text = "Chargement en cours…"
    text_box = draw.textbbox((0, 0), text, font=font)
    text_h = text_box[3] - text_box[1]
    gap = 18 * s
    total = logo_h + gap + 130 * s + gap + text_h
    top = (H * s - total) // 2
    image.paste(logo, ((W * s - logo.width) // 2, top), logo)

    zone_bottom = top + logo_h + gap + 130 * s
    dots_y = zone_bottom - 12 * s
    center_x = W * s // 2

    # The dots: each lights up (larger, opaque) when the Biboule lands on it, every 0.8 s
    for index, color in enumerate(DOTS):
        phase = ((time - index * CYCLE / 3) % CYCLE) / CYCLE
        scale = keyframes(phase, [(0, 1.15), (0.25, 0.75), (1, 0.75)], ease_out)
        alpha = keyframes(phase, [(0, 1.0), (0.25, 0.4), (1, 0.4)], ease_out)
        r = DOT * s * scale / 2
        x = center_x + (index - 1) * DOT_STEP * s
        draw.ellipse([x - r, dots_y - r, x + r, dots_y + r], fill=mix(color, alpha))

    # The Biboule: from dot to dot in 0.8 s, back to the first one at the end of the cycle
    t = (time % CYCLE) / CYCLE
    x_offset = keyframes(t, [(0, -1), (1 / 3, 0), (2 / 3, 1), (1, -1)], ease_in_out) * DOT_STEP * s
    hop = (time % (CYCLE / 3)) / (CYCLE / 3)
    y_offset = keyframes(hop, [(0, 0), (0.1, 0), (0.5, -JUMP), (0.9, 0), (1, 0)], ease_in_out) * s
    squash = keyframes(hop, [(0, 0.9), (0.1, 1.0), (0.5, 1.04), (0.9, 1.0), (1, 0.9)], ease_in_out)
    body = biboule.resize((biboule.width, max(1, round(biboule.height * squash))), Image.LANCZOS)
    feet = dots_y - 14 * s
    image.paste(body, (round(center_x + x_offset - body.width / 2), round(feet + y_offset - body.height)), body)

    draw.text(((W * s - (text_box[2] - text_box[0])) // 2 - text_box[0], zone_bottom + gap - text_box[1]),
              text, font=font, fill=TEXT)
    return image.resize((W, H), Image.LANCZOS)


def title(s):
    """The title "GazePlay Emmanuel", as in the menu: "GazePlay" dark, "Emmanuel" in the accent color."""
    font = ImageFont.truetype(FONT, TITLE_SIZE * s)
    words = [("GazePlay", TEXT), ("Emmanuel", ACCENT)]
    boxes = [font.getbbox(word) for word, _ in words]
    width = sum(box[2] for box in boxes) + TITLE_GAP * s
    top = min(box[1] for box in boxes)
    height = max(box[3] for box in boxes) - top
    image = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    x = 0
    for (word, color), box in zip(words, boxes):
        draw.text((x, -top), word, font=font, fill=color)
        x += box[2] + TITLE_GAP * s
    return image


def main(output):
    s = SCALE
    logo = title(s)
    biboule = Image.open(BIBOULE).convert("RGBA")
    biboule = biboule.crop(biboule.getbbox())
    biboule = biboule.resize((BIBOULE_WIDTH * s, round(biboule.height * BIBOULE_WIDTH * s / biboule.width)),
                             Image.LANCZOS)
    font = ImageFont.truetype(FONT, 22 * s * 4 // 3)

    image = frame(0, logo, biboule, font)
    os.makedirs(os.path.dirname(os.path.abspath(output)), exist_ok=True)
    image.save(output, optimize=True)
    print(f"{output}: {W} x {H}, {os.path.getsize(output) // 1024} KB")


if __name__ == "__main__":
    main(sys.argv[1])
