package net.gazeplay.games.gazeplayEval;

import net.gazeplay.GameCategories;
import net.gazeplay.GameSpec;
import net.gazeplay.GameSpecSource;
import net.gazeplay.GameSummary;

/**
 * Declares GazePlay Eval in the catalog: one variant per imported evaluation.
 */
public class GazeplayEvalGameSpecSource implements GameSpecSource {

    @Override
    public GameSpec getGameSpec() {
        return new GameSpec(
            GameSummary
                .builder()
                .nameCode("GazePlayEval")
                .gameThumbnail("whereIsIt")
                .category(GameCategories.Category.SELECTION)
                .category(GameCategories.Category.MEMORIZATION)
                .evaluation(true)
                .build(),
            new GazeplayEvalVariantGenerator(), new GazeplayEvalGameLauncher());
    }
}
