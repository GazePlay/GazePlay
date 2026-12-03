package net.gazeplay.games.race;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * When "FrogsRace" ends (3/12/2026, maintainer's request: every game offers an end and a game without end): after 1, 3
 * or 5 races, or never ("Sans fin" last, at the right). The shortest first, chosen when the window of the variants opens.
 */
@Getter
@RequiredArgsConstructor
public enum RaceEnd {
    RACES_1("RaceEnd1", 1),
    RACES_3("RaceEnd3", 3),
    RACES_5("RaceEnd5", 5),
    ENDLESS("RaceEndless", 0);

    /**
     * Key of translation, and value of the switch at the bottom of the window of the variants.
     */
    private final String key;

    /**
     * The races to run, 0 without end.
     */
    private final int races;

    /**
     * @return the end of a key, without end for an unknown one (a variant of before 3/12/2026)
     */
    public static RaceEnd of(final String key) {
        for (final RaceEnd end : values()) {
            if (end.key.equals(key)) {
                return end;
            }
        }
        return ENDLESS;
    }
}
