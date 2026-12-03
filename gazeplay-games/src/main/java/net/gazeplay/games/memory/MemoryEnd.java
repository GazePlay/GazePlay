package net.gazeplay.games.memory;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;

/**
 * When "Memory" ends (3/12/2026, maintainer's request: every game offers an end and a game without end): after 3, 5 or
 * 10 grids, or never ("Sans fin" last, at the right). The shortest first, chosen when the window of the variants opens.
 */
@Getter
@RequiredArgsConstructor
public enum MemoryEnd {
    GRIDS_3("MemoryEnd3", 3),
    GRIDS_5("MemoryEnd5", 5),
    GRIDS_10("MemoryEnd10", 10),
    ENDLESS("MemoryEndless", 0);

    /**
     * Key of translation, and value of the switch at the bottom of the window of the variants.
     */
    private final String key;

    /**
     * The grids to play, 0 without end.
     */
    private final int grids;

    /**
     * @return the end of a variant, without end for a variant without it (before 3/12/2026)
     */
    public static MemoryEnd of(final GroupedGameVariant variant) {
        for (final MemoryEnd end : values()) {
            if (variant.getExtras().contains(end.key)) {
                return end;
            }
        }
        return ENDLESS;
    }
}
