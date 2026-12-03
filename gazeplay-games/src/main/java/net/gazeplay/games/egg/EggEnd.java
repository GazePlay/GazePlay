package net.gazeplay.games.egg;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;

/**
 * When "Egg Game" ends (3/12/2026, maintainer's request: every game offers an end and a game without end): after 3, 5
 * or 10 eggs hatched, or never ("Sans fin" last, at the right). The shortest first, chosen when the window of the
 * variants opens.
 */
@Getter
@RequiredArgsConstructor
public enum EggEnd {
    EGGS_3("EggEnd3", 3),
    EGGS_5("EggEnd5", 5),
    EGGS_10("EggEnd10", 10),
    ENDLESS("EggEndless", 0);

    /**
     * Key of translation, and value of the last switch at the bottom of the window of the variants.
     */
    private final String key;

    /**
     * The eggs to hatch, 0 without end.
     */
    private final int eggs;

    /**
     * @return the end of a variant, without end for a variant without it (before 3/12/2026)
     */
    public static EggEnd of(final IGameVariant variant) {
        if (variant instanceof GroupedGameVariant grouped) {
            for (final EggEnd end : values()) {
                if (grouped.getExtras().contains(end.key)) {
                    return end;
                }
            }
        }
        return ENDLESS;
    }
}
