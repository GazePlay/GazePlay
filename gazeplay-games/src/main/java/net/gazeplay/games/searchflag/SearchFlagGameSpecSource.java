package net.gazeplay.games.searchflag;

import net.gazeplay.GameCategories;
import net.gazeplay.GameSpec;
import net.gazeplay.GameSpecSource;
import net.gazeplay.GameSummary;

/**
 * Declares "Chercher le drapeau" (name code SearchFlag, GazePlayEmmanuel, 7/12/2026) to the menu: its name, thumbnail,
 * category, launcher and variants.
 */
public class SearchFlagGameSpecSource implements GameSpecSource {
    @Override
    public GameSpec getGameSpec() {
        return new GameSpec(
            GameSummary.builder().nameCode(SearchFlagStats.NAME_CODE).gameThumbnail("searchflag")
                .description("SearchFlagDescription").category(GameCategories.Category.SELECTION).build(),
            SearchFlagGameLauncher.variants(), new SearchFlagGameLauncher());
    }
}
