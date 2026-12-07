package net.gazeplay.games.oddoneout;

import lombok.Getter;
import net.gazeplay.commons.gamevariants.LabelledEnum;

/**
 * The four levels of "Trouvez l'intrus" (decision of the maintainer of 7/12/2026): more images, smaller, at each level.
 * The menu shows "Niveau 1" to "Niveau 4" only, never the size of the grid.
 */
@Getter
public enum OddOneOutLevel implements LabelledEnum {
    /**
     * 2 lines of 2 images.
     */
    LEVEL_1(1, 2, 2),
    /**
     * 2 lines of 3 images.
     */
    LEVEL_2(2, 2, 3),
    /**
     * 3 lines of 2 images (smaller than at level 2).
     */
    LEVEL_3(3, 3, 2),
    /**
     * 3 lines of 3 images.
     */
    LEVEL_4(4, 3, 3);

    private final int number;
    private final int lines;
    private final int columns;

    OddOneOutLevel(final int number, final int lines, final int columns) {
        this.number = number;
        this.lines = lines;
        this.columns = columns;
    }

    /**
     * @return how many images a series of this level shows
     */
    public int getImages() {
        return lines * columns;
    }

    /**
     * @return the translation key of the label of the variant ("Niveau 1"...), also when the variant is read again
     *   from its text (statistics screen, replay)
     */
    @Override
    public String getLabelCode() {
        return "OddOneOutLevel" + number;
    }

    /**
     * @return the level after this one, null after the last one
     */
    public OddOneOutLevel next() {
        final OddOneOutLevel[] levels = values();
        return ordinal() + 1 < levels.length ? levels[ordinal() + 1] : null;
    }

    /**
     * @return the level of a label code ("OddOneOutLevel2"), the first one when unknown
     */
    public static OddOneOutLevel ofLabelCode(final String code) {
        for (final OddOneOutLevel level : values()) {
            if (level.getLabelCode().equals(code)) {
                return level;
            }
        }
        return LEVEL_1;
    }
}
