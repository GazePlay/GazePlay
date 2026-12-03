package net.gazeplay.games.flowerOfNumbers;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;

/**
 * When "FlowerOfNumbers" ends (3/12/2026, maintainer's request: every game offers an end and a game without end): after
 * 3, 5 or 10 numbers made, or never ("Sans fin" last, at the right). The shortest first, chosen when the window of the
 * variants opens.
 */
@Getter
@RequiredArgsConstructor
public enum FlowerEnd {
    NUMBERS_3("FlowerEnd3", 3),
    NUMBERS_5("FlowerEnd5", 5),
    NUMBERS_10("FlowerEnd10", 10),
    ENDLESS("FlowerEndless", 0);

    /**
     * Key of translation, and value of the switch at the bottom of the window of the variants.
     */
    private final String key;

    /**
     * The numbers to make, 0 without end.
     */
    private final int numbers;

    /**
     * @return the end of a variant, without end for a variant without it (before 3/12/2026)
     */
    public static FlowerEnd of(final IGameVariant variant) {
        if (variant instanceof GroupedGameVariant grouped) {
            for (final FlowerEnd end : values()) {
                if (grouped.getExtras().contains(end.key)) {
                    return end;
                }
            }
        }
        return ENDLESS;
    }
}
