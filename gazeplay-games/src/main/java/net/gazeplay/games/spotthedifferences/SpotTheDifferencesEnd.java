package net.gazeplay.games.spotthedifferences;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;

/**
 * When "SpotDifference" ends (3/12/2026, maintainer's request: every game offers an end and a game without end): after
 * 1, 3 or 5 pictures, or never ("Sans fin" last, at the right; the 8 scenes come again in a new order). The shortest
 * first, chosen when the window of the variants opens.
 */
@Getter
@RequiredArgsConstructor
public enum SpotTheDifferencesEnd {
    PICTURES_1("SpotDifferencesEnd1", 1),
    PICTURES_3("SpotDifferencesEnd3", 3),
    PICTURES_5("SpotDifferencesEnd5", 5),
    ENDLESS("SpotDifferencesEndless", 0);

    /**
     * Key of translation, and value of the switch at the bottom of the window of the variants.
     */
    private final String key;

    /**
     * The pictures to finish, 0 without end.
     */
    private final int pictures;

    /**
     * @return the end of a variant, without end for none or a variant without it (before 3/12/2026)
     */
    public static SpotTheDifferencesEnd of(final GroupedGameVariant variant) {
        if (variant != null) {
            for (final SpotTheDifferencesEnd end : values()) {
                if (variant.getExtras().contains(end.key)) {
                    return end;
                }
            }
        }
        return ENDLESS;
    }
}
