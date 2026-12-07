package net.gazeplay.games.follow;

import lombok.Getter;

/**
 * The two games made of "Suivre le chemin" (decision of the maintainer of 2/12/2026; the client keeps both): the maze of
 * the mockups, and the same maze with more than half of its walls taken away, so that the person can wander
 * (proposition A of the mockups). Everything else is the same: the levels, the keys, the door, the ruby, the measures;
 * each has its own name in the menu, in the statistics and in the results.
 * <p>
 * 7/12/2026, client's request: the open maze, the easier, is now "Suivre le chemin" (Follow), and the maze "Suivre le
 * chemin 2" (Follow2); everything follows the name (thumbnail, guide, statistics, results), no data being kept (beta).
 */
@Getter
public enum FollowVersion {
    /**
     * The maze of the mockups validated on 2/12/2026: "Suivre le chemin 2" since 7/12/2026.
     */
    MAZE("Follow2", "Suivre le chemin 2", "SuivreLeChemin2"),
    /**
     * The open maze: a share of the walls left taken away ({@link FollowLevel#getOpenShare()}); "Suivre le chemin" since
     * 7/12/2026.
     */
    OPEN("Follow", "Suivre le chemin", "SuivreLeChemin");

    /**
     * The name code of the game: its translation key, its statistics folder, "nomCode" in session.json.
     */
    private final String nameCode;
    /**
     * The name of the game in the results (session.json, resultats.csv).
     */
    private final String resultsName;
    /**
     * The start of the name of the results folder, before "_Niveau&lt;n&gt;" (one level) or "_Enchainement_Niveau&lt;n&gt;"
     * (the levels chained from level n).
     */
    private final String folderName;

    FollowVersion(final String nameCode, final String resultsName, final String folderName) {
        this.nameCode = nameCode;
        this.resultsName = resultsName;
        this.folderName = folderName;
    }
}
