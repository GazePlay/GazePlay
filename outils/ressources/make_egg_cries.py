"""Makes the cries of the animals coming out of the eggs of "Egg Game" (gazeplay-games: data/egg/sounds/animals; tester's
feedback of 2/12/2026, D19: always the same sound when an egg hatched). Each cry is a short part of a free sound
already shipped with GazePlay Learning (their credits: data/whereIsTheSound/CREDITS.txt and
data/soundsoflife/CREDITS.txt), from its first sound, CRY seconds long, fading out at the end: the animal stays shown
3.2 s. Only the animals with a cry are kept in the game (maintainer's decision of 2/12/2026).

From the root of the repository:
    python outils/ressources/make_egg_cries.py <ffmpeg>
"""
import subprocess
import sys
from pathlib import Path

DATA = Path("gazeplay-games/src/main/resources/data")

# Animal of the egg: the sound it is cut from
SOURCES = {
    "chick": "whereIsTheSound/sounds/chicken.mp3",
    "duck": "whereIsTheSound/sounds/duck.mp3",
    "snake": "whereIsTheSound/sounds/snake.mp3",
    "bird": "whereIsTheSound/sounds/bird.mp3",
    "parrot": "soundsoflife/jungle/parrot.mp3",
}

CRY = 2.5
FADE = 0.6


def main():
    if len(sys.argv) < 2:
        raise SystemExit(__doc__)
    ffmpeg = sys.argv[1]
    target = DATA / "egg/sounds/animals"
    target.mkdir(parents=True, exist_ok=True)
    for animal, source in SOURCES.items():
        # From the first sound louder than -40 dB, CRY seconds, the last FADE seconds fading out; mono, 96 kb/s
        subprocess.run([ffmpeg, "-hide_banner", "-loglevel", "error", "-y", "-i", str(DATA / source), "-af",
                        "silenceremove=start_periods=1:start_threshold=-40dB,atrim=0:%s,afade=t=out:st=%s:d=%s"
                        % (CRY, CRY - FADE, FADE), "-ac", "1", "-c:a", "libmp3lame", "-b:a", "96k",
                        str(target / (animal + ".mp3"))], check=True)
        print(animal, "<-", source)


if __name__ == "__main__":
    main()
