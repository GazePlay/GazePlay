package net.gazeplay.games.bubbles;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;

/**
 * When "Bubbles" ends (3/12/2026, maintainer's request: every game offers an end and a game without end): after 3, 5 or
 * 10 pictures, or never ("Sans fin" last, at the right). The shortest first, chosen when the window of the variants
 * opens. After the last picture, its arrow brings the "Bravo", then the statistics.
 */
@Getter
@RequiredArgsConstructor
public enum BubblesEnd {
    PICTURES_3("BubblesEnd3", 3),
    PICTURES_5("BubblesEnd5", 5),
    PICTURES_10("BubblesEnd10", 10),
    ENDLESS("BubblesEndless", 0);

    /**
     * Key of translation, and value of the last switch at the bottom of the window of the variants.
     */
    private final String key;

    /**
     * The pictures to find, 0 without end.
     */
    private final int pictures;

    /**
     * @return the end of a variant, without end for a variant without it (before 3/12/2026)
     */
    public static BubblesEnd of(final IGameVariant variant) {
        if (variant instanceof GroupedGameVariant grouped) {
            for (final BubblesEnd end : values()) {
                if (grouped.getExtras().contains(end.key)) {
                    return end;
                }
            }
        }
        return ENDLESS;
    }
}
