package net.gazeplay.games.follow;

import lombok.Getter;
import net.gazeplay.commons.gamevariants.LabelledEnum;

/**
 * The three levels of "Suivre le chemin" (decisions of the maintainer of 1/12/2026, mockups validated on 2/12/2026), from
 * the easiest to the hardest: a larger maze with smaller boxes, and more keys. Since 7/12/2026 (client's request), a
 * variant plays one level, or the levels one after the other from the one chosen ({@link FollowGameLauncher#variants}).
 * <p>
 * The boxes are a little smaller since 7/12/2026 (118, 88 and 68 pixels before): the maze leaves a band at the bottom
 * of the screen for the gear of the touch buttons.
 */
@Getter
public enum FollowLevel implements LabelledEnum {
    /**
     * 9 × 5 boxes of 112 pixels, a few loops (several ways), one key.
     */
    LEVEL_1(1, 9, 5, 112, 6, 1, 0.65),
    /**
     * 13 × 7 boxes of 80 pixels, fewer loops, three keys.
     */
    LEVEL_2(2, 13, 7, 80, 3, 3, 0.55),
    /**
     * 17 × 9 boxes of 62 pixels, no loop (one way only), five keys.
     */
    LEVEL_3(3, 17, 9, 62, 0, 5, 0.45);

    private final int number;
    private final int columns;
    private final int lines;
    /**
     * In pixels of the screen of 1280 × 720: the side of a box.
     */
    private final double box;
    /**
     * The walls taken away from the perfect maze, which make loops (never around the ruby).
     */
    private final int loops;
    private final int keys;
    /**
     * In "Suivre le chemin 2" ({@link FollowVersion#OPEN}): the share of the walls left by the perfect maze that are taken
     * away (never around the ruby), instead of {@link #loops}.
     */
    private final double openShare;

    FollowLevel(final int number, final int columns, final int lines, final double box, final int loops,
                final int keys, final double openShare) {
        this.number = number;
        this.columns = columns;
        this.lines = lines;
        this.box = box;
        this.loops = loops;
        this.keys = keys;
        this.openShare = openShare;
    }

    /**
     * @return the translation key of the label of the variant ("Niveau 1"...), also when the variant is read again
     *   from its text (statistics screen, replay)
     */
    @Override
    public String getLabelCode() {
        return "FollowLevel" + number;
    }

    /**
     * @return the level after this one, null after the last one
     */
    public FollowLevel next() {
        final FollowLevel[] levels = values();
        return ordinal() + 1 < levels.length ? levels[ordinal() + 1] : null;
    }

    /**
     * @return the level of a label code ("FollowLevel2"), the first one when unknown
     */
    public static FollowLevel ofLabelCode(final String code) {
        for (final FollowLevel level : values()) {
            if (level.getLabelCode().equals(code)) {
                return level;
            }
        }
        return LEVEL_1;
    }
}
