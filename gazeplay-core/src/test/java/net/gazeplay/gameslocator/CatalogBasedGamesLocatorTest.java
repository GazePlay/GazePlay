package net.gazeplay.gameslocator;

import net.gazeplay.GameSpec;
import net.gazeplay.GameSpecSource;
import net.gazeplay.commons.utils.ThumbnailImage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The catalog of the games: the *SpecSource classes of gazeplay-games, generated at the build. Empty since the games
 * were removed on 1/12/2026 (GazePlayEmmanuel), until the games of the project are written again; GazePlay Eval is no
 * longer in it.
 */
class CatalogBasedGamesLocatorTest {

    @Test
    void shouldListTheGamesOfTheCatalog() {
        List<Class> games = new CatalogBasedGamesLocator().findGameSpecSourceClasses();

        assertTrue(games.stream().noneMatch(game -> game.getName().contains("gazeplayEval")), games.toString());
        games.forEach(game -> assertTrue(GameSpecSource.class.isAssignableFrom(game), game.getName()));
    }

    /**
     * Every game of the catalog has its thumbnail in ThumbnailImage, and the image exists: the menu did not start
     * with "Suivre le chemin 2" missing from it (2/12/2026).
     */
    @Test
    void shouldFindTheThumbnailOfEveryGame() throws Exception {
        final ThumbnailImage thumbnails = new ThumbnailImage();
        for (final Class game : new CatalogBasedGamesLocator().findGameSpecSourceClasses()) {
            final GameSpec spec = ((GameSpecSource) game.getDeclaredConstructor().newInstance()).getGameSpec();
            final String name = spec.getGameSummary().getGameThumbnail();
            final String path = thumbnails.getPathThumbnailImg(name);
            assertNotNull(path, game.getName() + ": " + name);
            assertNotNull(getClass().getClassLoader().getResource(path), path);
        }
    }
}
