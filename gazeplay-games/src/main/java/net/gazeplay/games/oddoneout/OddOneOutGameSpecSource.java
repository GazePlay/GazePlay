package net.gazeplay.games.oddoneout;

import net.gazeplay.GameCategories;
import net.gazeplay.GameSpec;
import net.gazeplay.GameSpecSource;
import net.gazeplay.GameSummary;

/**
 * Declares "Trouvez l'intrus" (name code OddOneOut, GazePlayEmmanuel, 7/12/2026) to the menu: its name, thumbnail,
 * category, launcher and variants.
 */
public class OddOneOutGameSpecSource implements GameSpecSource {
    @Override
    public GameSpec getGameSpec() {
        return new GameSpec(
            GameSummary.builder().nameCode(OddOneOutStats.NAME_CODE).gameThumbnail("oddoneout")
                .description("OddOneOutDescription").category(GameCategories.Category.SELECTION).build(),
            OddOneOutGameLauncher.variants(), new OddOneOutGameLauncher());
    }
}
