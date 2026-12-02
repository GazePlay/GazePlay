package net.gazeplay.games.follow;

import net.gazeplay.GameCategories;
import net.gazeplay.GameSpec;
import net.gazeplay.GameSpecSource;
import net.gazeplay.GameSummary;
import net.gazeplay.commons.gamevariants.generators.EnumGameVariantGenerator;

/**
 * Declares "Suivre le chemin 2" (name code Follow2) to the menu: the open maze (decision of the maintainer of 2/12/2026,
 * until the client chooses between the two games; {@link FollowVersion#OPEN}), the same three levels.
 */
public class Follow2GameSpecSource implements GameSpecSource {
    @Override
    public GameSpec getGameSpec() {
        final EnumGameVariantGenerator<FollowLevel> levels = new EnumGameVariantGenerator<>(FollowLevel.values(),
            FollowLevel::getLabelCode);
        levels.setVariantChooseText("FollowChooseLevel");
        return new GameSpec(
            GameSummary.builder().nameCode("Follow2").gameThumbnail("follow2").description("Follow2Description")
                .category(GameCategories.Category.ACTION_REACTION).build(),
            levels, new FollowGameLauncher(FollowVersion.OPEN));
    }
}
