package net.gazeplay.games.follow;

import net.gazeplay.GameCategories;
import net.gazeplay.GameSpec;
import net.gazeplay.GameSpecSource;
import net.gazeplay.GameSummary;

/**
 * Declares "Suivre le chemin 2" (name code Follow2) to the menu: since 7/12/2026 (client's request), the maze of the
 * mockups ({@link FollowVersion#MAZE}), the harder of the two games, with the same three levels.
 */
public class Follow2GameSpecSource implements GameSpecSource {
    @Override
    public GameSpec getGameSpec() {
        return new GameSpec(
            GameSummary.builder().nameCode("Follow2").gameThumbnail("follow2").description("Follow2Description")
                .category(GameCategories.Category.ACTION_REACTION).build(),
            FollowGameLauncher.variants(FollowVersion.MAZE), new FollowGameLauncher(FollowVersion.MAZE));
    }
}
