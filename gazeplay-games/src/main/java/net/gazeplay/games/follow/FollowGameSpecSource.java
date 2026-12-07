package net.gazeplay.games.follow;

import net.gazeplay.GameCategories;
import net.gazeplay.GameSpec;
import net.gazeplay.GameSpecSource;
import net.gazeplay.GameSummary;

/**
 * Declares "Suivre le chemin" (name code Follow) to the menu: its name, thumbnail, category, launcher and its variants
 * (one per level, decision of the maintainer of 1/12/2026; since 7/12/2026, also the levels chained). Since 7/12/2026 (client's request), the open maze
 * ({@link FollowVersion#OPEN}), the easier of the two games.
 */
public class FollowGameSpecSource implements GameSpecSource {
    @Override
    public GameSpec getGameSpec() {
        return new GameSpec(
            GameSummary.builder().nameCode("Follow").gameThumbnail("follow").description("FollowDescription")
                .category(GameCategories.Category.ACTION_REACTION).build(),
            FollowGameLauncher.variants(FollowVersion.OPEN), new FollowGameLauncher(FollowVersion.OPEN));
    }
}
