package net.gazeplay.games.oddoneout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Draws the series of a game of "Trouvez l'intrus" (decision of the maintainer of 7/12/2026): the theme of each series
 * at random, every theme once before one comes again (and never twice in a row), the images of the theme at random,
 * then one image of another theme, the odd one out, at a place at random. The same seed gives the same series (replay).
 */
public final class OddOneOutDeck {

    /**
     * A series: the images in the order of the grid (line by line), and the place of the odd one out among them.
     */
    public record Series(OddOneOutTheme theme, OddOneOutTheme oddTheme, List<String> pictures, int odd) {

        /**
         * @return the name of the odd one out
         */
        public String oddPicture() {
            return pictures.get(odd);
        }

        /**
         * @return the theme of the image at a place of the grid
         */
        public OddOneOutTheme themeAt(final int place) {
            return place == odd ? oddTheme : theme;
        }
    }

    private final Random random;
    private final List<OddOneOutTheme> bag = new ArrayList<>();
    private OddOneOutTheme last;

    public OddOneOutDeck(final long seed) {
        this.random = new Random(seed);
    }

    /**
     * @return the next series, of the number of images given
     */
    public Series next(final int images) {
        if (bag.isEmpty()) {
            bag.addAll(Arrays.asList(OddOneOutTheme.values()));
            Collections.shuffle(bag, random);
            // A new round of the themes never starts with the theme just played
            if (bag.getFirst() == last) {
                Collections.swap(bag, 0, bag.size() - 1);
            }
        }
        final OddOneOutTheme theme = bag.removeFirst();
        last = theme;
        final List<OddOneOutTheme> others = new ArrayList<>(Arrays.asList(OddOneOutTheme.values()));
        others.remove(theme);
        final OddOneOutTheme oddTheme = others.get(random.nextInt(others.size()));
        final List<String> pictures = new ArrayList<>(theme.getPictures());
        Collections.shuffle(pictures, random);
        final List<String> shown = new ArrayList<>(pictures.subList(0, images - 1));
        final int odd = random.nextInt(images);
        shown.add(odd, oddTheme.getPictures().get(random.nextInt(oddTheme.getPictures().size())));
        return new Series(theme, oddTheme, List.copyOf(shown), odd);
    }
}
