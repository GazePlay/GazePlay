package net.gazeplay.games.training;

import net.gazeplay.GameCategories;
import net.gazeplay.GameSpec;
import net.gazeplay.GameSpecSource;
import net.gazeplay.GameSummary;

/**
 * Declares "Entraînement" (name code Training) to the menu: its name, thumbnail, category and launcher, without
 * variants: a click on its card starts it at once, on the instruction of step 1 (decision of the maintainer of
 * 1/12/2026).
 */
public class TrainingGameSpecSource implements GameSpecSource {
    @Override
    public GameSpec getGameSpec() {
        return new GameSpec(
            GameSummary.builder().nameCode("Training").gameThumbnail("training").description("TrainingDescription")
                .category(GameCategories.Category.ACTION_REACTION).build(),
            new TrainingGameLauncher());
    }
}
