"""Makes the images of "Trouvez l'intrus" (OddOneOut, GazePlayEmmanuel, 7/12/2026) and its thumbnail.

The images (gazeplay-games: data/oddoneout/images/<theme>/<name>.png, 400 x 400, transparent) are emojis of OpenMoji
(https://openmoji.org/), CC BY-SA 4.0, resized: 6 themes chosen by the maintainer (fruits, tools, clothes, objects of
the house, flowers, farm animals), without what could belong to two themes (broom, bucket, scissors). The names are
those written in the results of the game, and must stay the same as in OddOneOutTheme.java.

The thumbnail (gazeplay-core: data/common/Thumbnails/oddoneout.png, 960 x 540) is drawn from them: four cards, three
fruits and a hammer, the hammer being filled by the orange ring of the fixation. Same license as the images (CC BY-SA
4.0).

python make_oddoneout_images.py <folder of the 618x618 color PNG files of OpenMoji> <gazeplay-games resources folder>
    <gazeplay-core Thumbnails folder>
Pillow is required.
"""
import math
import os
import sys

from PIL import Image, ImageDraw

THEMES = {
    'fruits': {
        'pomme': '1F34E', 'poire': '1F350', 'banane': '1F34C', 'cerises': '1F352', 'citron': '1F34B',
        'raisin': '1F347', 'fraise': '1F353', 'orange': '1F34A', 'peche': '1F351', 'ananas': '1F34D',
        'kiwi': '1F95D', 'pasteque': '1F349',
    },
    'outils': {
        'marteau': '1F528', 'tournevis': '1FA9B', 'cle-plate': '1F527', 'scie': '1FA9A', 'boite-a-outils': '1F9F0',
        'hache': '1FA93', 'pioche': '26CF', 'boulon': '1F529', 'echelle': '1FA9C', 'pinceau': '1F58C',
    },
    'vetements': {
        'tee-shirt': '1F455', 'jean': '1F456', 'robe': '1F457', 'manteau': '1F9E5', 'echarpe': '1F9E3',
        'gants': '1F9E4', 'chaussettes': '1F9E6', 'haut-de-forme': '1F3A9', 'casquette': '1F9E2',
        'chaussure': '1F45E', 'chemise': '1F454', 'chapeau': '1F452',
    },
    'maison': {
        'chaise': '1FA91', 'lit': '1F6CF', 'canape': '1F6CB', 'porte': '1F6AA', 'fenetre': '1FA9F',
        'toilettes': '1F6BD', 'baignoire': '1F6C1', 'miroir': '1FA9E', 'theiere': '1FAD6', 'pendule': '1F570',
        'reveil': '23F0', 'televiseur': '1F4FA',
    },
    'fleurs': {
        'rose': '1F339', 'tulipe': '1F337', 'tournesol': '1F33B', 'hibiscus': '1F33A', 'fleur-de-cerisier': '1F338',
        'marguerite': '1F33C', 'jacinthe': '1FABB', 'lotus': '1FAB7', 'bouquet': '1F490',
    },
    'ferme': {
        'vache': '1F404', 'cochon': '1F416', 'mouton': '1F411', 'chevre': '1F410', 'cheval': '1F40E', 'coq': '1F413',
        'canard': '1F986', 'lapin': '1F407', 'ane': '1FACF', 'dindon': '1F983', 'boeuf': '1F402',
    },
}

SIZE = 400
BACKGROUND = (246, 243, 236)
BORDER = (227, 220, 203)
RING = (242, 100, 58)
SCALE = 4


def emoji(src, code, size):
    return Image.open(os.path.join(src, code + '.png')).convert('RGBA').resize((size, size), Image.LANCZOS)


def images(src, games):
    for theme, pictures in THEMES.items():
        folder = os.path.join(games, 'data', 'oddoneout', 'images', theme)
        os.makedirs(folder, exist_ok=True)
        for name, code in pictures.items():
            emoji(src, code, SIZE).save(os.path.join(folder, name + '.png'), optimize=True)


def ring_points(x, y, w, h, r, progress, steps=400):
    """The points of the outline of a rounded card, clockwise from the middle of its top, up to the progress given."""
    straight_w, straight_h = w - 2 * r, h - 2 * r
    arc = math.pi * r / 2
    parts = [('line', (x + w / 2, y), (x + w - r, y), straight_w / 2),
             ('arc', (x + w - r, y + r), -90, arc), ('line', (x + w, y + r), (x + w, y + h - r), straight_h),
             ('arc', (x + w - r, y + h - r), 0, arc), ('line', (x + w - r, y + h), (x + r, y + h), straight_w),
             ('arc', (x + r, y + h - r), 90, arc), ('line', (x, y + h - r), (x, y + r), straight_h),
             ('arc', (x + r, y + r), 180, arc), ('line', (x + r, y), (x + w / 2, y), straight_w / 2)]
    total = sum(part[-1] for part in parts)
    wanted = total * progress
    points = []
    done = 0
    for part in parts:
        length = part[-1]
        take = max(0, min(length, wanted - done))
        n = max(2, int(steps * length / total))
        for i in range(n + 1):
            t = take / length * i / n if length else 0
            if part[0] == 'line':
                (ax, ay), (bx, by) = part[1], part[2]
                points.append((ax + (bx - ax) * t, ay + (by - ay) * t))
            else:
                (cx, cy), start = part[1], part[2]
                angle = math.radians(start + 90 * t)
                points.append((cx + r * math.cos(angle), cy + r * math.sin(angle)))
        done += length
        if done >= wanted:
            break
    return points


def thumbnail(src, out):
    s = SCALE
    img = Image.new('RGB', (960 * s, 540 * s), BACKGROUND)
    draw = ImageDraw.Draw(img)
    card, gap = 210, 30
    left, top = (960 - 2 * card - gap) // 2, (540 - 2 * card - gap) // 2
    codes = ['1F34E', '1F350', '1F528', '1F34C']
    for i, code in enumerate(codes):
        x, y = left + (i % 2) * (card + gap), top + (i // 2) * (card + gap)
        draw.rounded_rectangle([x * s, y * s, (x + card) * s, (y + card) * s], radius=24 * s, fill='white',
                               outline=BORDER, width=4 * s)
        picture = emoji(src, code, int(card * 0.72) * s)
        img.paste(picture, (int((x + card * 0.14) * s), int((y + card * 0.14) * s)), picture)
        if code == '1F528':
            points = ring_points(x * s, y * s, card * s, card * s, 24 * s, 0.7)
            draw.line(points, fill=RING, width=12 * s, joint='curve')
    img.resize((960, 540), Image.LANCZOS).save(os.path.join(out, 'oddoneout.png'), optimize=True)


if __name__ == '__main__':
    images(sys.argv[1], sys.argv[2])
    thumbnail(sys.argv[1], sys.argv[3])
