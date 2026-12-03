package net.gazeplay.games.rushhour;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * The level of "Embouteillage": the fewest moves of its parkings, 2, 3, 4 or 5 (a move: one vehicle slid by as many
 * boxes as wanted, the red car counted; 2 moves: a single vehicle to push away, then the red car leaves), made by
 * outils/ressources/make_trafficjam_levels.py. Since 3/12/2026 (D12, maintainer's request): the main buttons of the
 * window of the variants; only to tell how hard a parking is, the player making as many moves as needed. (From
 * 9/11/2026: very easy, easy (3 to 8 moves), normal (9 to 16), hard (17 to 27), at the bottom of the window.)
 */
@Getter
@RequiredArgsConstructor
public enum RushHourLevel {
    MOVES_2("RushHourMoves2", 2),
    MOVES_3("RushHourMoves3", 3),
    MOVES_4("RushHourMoves4", 4),
    MOVES_5("RushHourMoves5", 5);

    /**
     * Key of translation, and value of the variants.
     */
    private final String key;

    /**
     * The fewest moves of its parkings, as in the file of the parkings.
     */
    private final int moves;

    /**
     * @return the level of a key, 2 moves for an unknown one
     */
    public static RushHourLevel of(final String key) {
        for (final RushHourLevel level : values()) {
            if (level.key.equals(key)) {
                return level;
            }
        }
        return MOVES_2;
    }
}
