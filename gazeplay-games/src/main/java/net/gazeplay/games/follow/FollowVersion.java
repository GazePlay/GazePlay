package net.gazeplay.games.follow;

import lombok.Getter;

/**
 * The two games made of "Suivre le chemin" (decision of the maintainer of 2/12/2026, until the client chooses one): the
 * maze of the mockups, and "Suivre le chemin 2", the same maze with more than half of its walls taken away, so that the
 * person can wander (proposition A of the mockups). Everything else is the same: the levels, the keys, the door, the
 * ruby, the measures; each has its own name in the menu, in the statistics and in the results.
 */
@Getter
public enum FollowVersion {
    /**
     * The maze of the mockups validated on 2/12/2026.
     */
    MAZE("Follow", "Suivre le chemin", "SuivreLeChemin_Niveau"),
    /**
     * The open maze: a share of the walls left taken away ({@link FollowLevel#getOpenShare()}).
     */
    OPEN("Follow2", "Suivre le chemin 2", "SuivreLeChemin2_Niveau");

    /**
     * The name code of the game: its translation key, its statistics folder, "nomCode" in session.json.
     */
    private final String nameCode;
    /**
     * The name of the game in the results (session.json, resultats.csv).
     */
    private final String resultsName;
    /**
     * The start of the name of the results folder, before the number of the level.
     */
    private final String folderName;

    FollowVersion(final String nameCode, final String resultsName, final String folderName) {
        this.nameCode = nameCode;
        this.resultsName = resultsName;
        this.folderName = folderName;
    }
}
