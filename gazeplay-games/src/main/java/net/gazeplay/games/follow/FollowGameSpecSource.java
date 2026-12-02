package net.gazeplay.games.follow;

import net.gazeplay.GameCategories;
import net.gazeplay.GameSpec;
import net.gazeplay.GameSpecSource;
import net.gazeplay.GameSummary;
import net.gazeplay.commons.gamevariants.generators.EnumGameVariantGenerator;

/**
 * Declares "Suivre le chemin" (name code Follow) to the menu: its name, thumbnail, category, launcher and its three
 * variants, one per level (decision of the maintainer of 1/12/2026).
 */
public class FollowGameSpecSource implements GameSpecSource {
    @Override
    public GameSpec getGameSpec() {
        final EnumGameVariantGenerator<FollowLevel> levels = new EnumGameVariantGenerator<>(FollowLevel.values(),
            FollowLevel::getLabelCode);
        levels.setVariantChooseText("FollowChooseLevel");
        return new GameSpec(
            GameSummary.builder().nameCode("Follow").gameThumbnail("follow").description("FollowDescription")
                .category(GameCategories.Category.ACTION_REACTION).build(),
            levels, new FollowGameLauncher());
    }
}
