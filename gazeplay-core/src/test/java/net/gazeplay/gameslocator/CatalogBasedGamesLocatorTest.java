package net.gazeplay.gameslocator;

import net.gazeplay.GameSpecSource;
import org.junit.jupiter.api.Test;

import java.util.List;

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
}
