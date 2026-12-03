package net.gazeplay.games.cassebrique;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;

/**
 * When "Casse-brique" ends (3/12/2026, maintainer's request: every game offers an end and a game without end): after
 * 1, 2 or 3 walls of bricks broken, or never ("Sans fin" last, at the right). The shortest first, chosen when the
 * window of the variants opens: the game as before.
 */
@Getter
@RequiredArgsConstructor
public enum CasseBriqueEnd {
    WALLS_1("CasseBriqueEnd1", 1),
    WALLS_2("CasseBriqueEnd2", 2),
    WALLS_3("CasseBriqueEnd3", 3),
    ENDLESS("CasseBriqueEndless", 0);

    /**
     * Key of translation, and value of the switch at the bottom of the window of the variants.
     */
    private final String key;

    /**
     * The walls to break, 0 without end.
     */
    private final int walls;

    /**
     * @return the end of a variant; one wall, as before 3/12/2026, for none or a variant without it
     */
    public static CasseBriqueEnd of(final IGameVariant variant) {
        if (variant instanceof GroupedGameVariant grouped) {
            for (final CasseBriqueEnd end : values()) {
                if (grouped.getExtras().contains(end.key)) {
                    return end;
                }
            }
        }
        return WALLS_1;
    }
}
