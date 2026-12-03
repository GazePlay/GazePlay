package net.gazeplay.games.divisor;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;

/**
 * When "Diviseur" ends (3/12/2026, maintainer's request: every game offers an end and a game without end): after 1, 2
 * or 3 rounds, a round being a big target burst down to its smallest targets, or never ("Sans fin" last, at the
 * right). The shortest first, chosen when the window of the variants opens: the game as before.
 */
@Getter
@RequiredArgsConstructor
public enum DivisorEnd {
    ROUNDS_1("DivisorEnd1", 1),
    ROUNDS_2("DivisorEnd2", 2),
    ROUNDS_3("DivisorEnd3", 3),
    ENDLESS("DivisorEndless", 0);

    /**
     * Key of translation, and value of the switch at the bottom of the window of the variants.
     */
    private final String key;

    /**
     * The rounds to play, 0 without end.
     */
    private final int rounds;

    /**
     * @return the end of a variant; one round, as before 3/12/2026, for none or a variant without it
     */
    public static DivisorEnd of(final IGameVariant variant) {
        if (variant instanceof GroupedGameVariant grouped) {
            for (final DivisorEnd end : values()) {
                if (grouped.getExtras().contains(end.key)) {
                    return end;
                }
            }
        }
        return ROUNDS_1;
    }
}
