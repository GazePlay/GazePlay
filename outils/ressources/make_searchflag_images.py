"""Makes the flags of "Chercher le drapeau" (SearchFlag, GazePlayEmmanuel, 7/12/2026) and its thumbnail.

The flags (gazeplay-games: data/searchflag/flags/<code>.png, 480 pixels wide, transparent around) are emojis of
OpenMoji (https://openmoji.org/), CC BY-SA 4.0, cropped to the flag and resized: 39 known countries whose flags are
easy to tell apart, chosen with the maintainer (no Ireland, Luxembourg, Tunisia or New Zealand, too close to Italy, the
Netherlands, Turkey and Australia). The codes are those of SearchFlagCountry.java (ISO 3166, in lower case).

The thumbnail (gazeplay-core: data/common/Thumbnails/searchflag.png, 960 x 540) is drawn from them: four cards of flags,
the name "France" under them, and the orange ring of the fixation on the French flag. Same license as the flags.

python make_searchflag_images.py <folder of the 618x618 color PNG files of OpenMoji> <gazeplay-games resources folder>
    <gazeplay-core Thumbnails folder> <file of a bold font (Andika Bold)>
Pillow is required.
"""
import os
import sys

from PIL import Image, ImageDraw, ImageFont

from make_oddoneout_images import ring_points

COUNTRIES = ['fr', 'de', 'it', 'es', 'gb', 'pt', 'be', 'ch', 'gr', 'se', 'no', 'dk', 'nl', 'pl', 'at',
             'us', 'ca', 'mx', 'br', 'ar', 'cl', 'co', 'pe', 'cu', 'jm',
             'cn', 'jp', 'in', 'kr', 'vn', 'th', 'tr', 'sa', 'au', 'ma', 'dz', 'eg', 'sn', 'za']

WIDTH = 480
BACKGROUND = (246, 243, 236)
BORDER = (227, 220, 203)
RING = (242, 100, 58)
INK = (27, 34, 48)
SCALE = 4


def code_point(country):
    return '-'.join('%X' % (0x1F1E6 + ord(letter) - ord('a')) for letter in country)


def flag(src, country, width):
    image = Image.open(os.path.join(src, code_point(country) + '.png')).convert('RGBA')
    image = image.crop(image.getbbox())
    return image.resize((width, round(image.height * width / image.width)), Image.LANCZOS)


def flags(src, games):
    folder = os.path.join(games, 'data', 'searchflag', 'flags')
    os.makedirs(folder, exist_ok=True)
    for country in COUNTRIES:
        flag(src, country, WIDTH).save(os.path.join(folder, country + '.png'), optimize=True)


def thumbnail(src, out, font_file):
    s = SCALE
    img = Image.new('RGB', (960 * s, 540 * s), BACKGROUND)
    draw = ImageDraw.Draw(img)
    card_w, card_h, gap = 240, 160, 28
    left, top = (960 - 2 * card_w - gap) // 2, 40
    for i, country in enumerate(['de', 'it', 'fr', 'es']):
        x, y = left + (i % 2) * (card_w + gap), top + (i // 2) * (card_h + gap)
        draw.rounded_rectangle([x * s, y * s, (x + card_w) * s, (y + card_h) * s], radius=20 * s, fill='white',
                               outline=BORDER, width=4 * s)
        picture = flag(src, country, int(card_w * 0.76) * s)
        img.paste(picture, (int((x + (card_w - picture.width / s) / 2) * s),
                            int((y + (card_h - picture.height / s) / 2) * s)), picture)
        if country == 'fr':
            points = ring_points(x * s, y * s, card_w * s, card_h * s, 20 * s, 0.7)
            draw.line(points, fill=RING, width=12 * s, joint='curve')
    font = ImageFont.truetype(font_file, 64 * s)
    text = 'France'
    box = draw.textbbox((0, 0), text, font=font)
    draw.text(((960 * s - (box[2] - box[0])) / 2 - box[0], 430 * s), text, font=font, fill=INK)
    img.resize((960, 540), Image.LANCZOS).save(os.path.join(out, 'searchflag.png'), optimize=True)


if __name__ == '__main__':
    flags(sys.argv[1], sys.argv[2])
    thumbnail(sys.argv[1], sys.argv[3], sys.argv[4])
