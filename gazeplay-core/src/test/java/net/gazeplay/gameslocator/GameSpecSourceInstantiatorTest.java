package net.gazeplay.gameslocator;

import net.gazeplay.GameSpec;
import net.gazeplay.GameSpecSource;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameSpecSourceInstantiatorTest {

    /**
     * Two sources of the test itself: the games of the catalog were removed on 1/12/2026 (GazePlayEmmanuel), before
     * the games of the project are written again.
     */
    public static class FirstSource implements GameSpecSource {
        @Override
        public GameSpec getGameSpec() {
            return null;
        }
    }

    public static class SecondSource implements GameSpecSource {
        @Override
        public GameSpec getGameSpec() {
            return null;
        }
    }

    @Test
    void shouldInstantiateFromListOfSources() {
        List<Class> classList = new ArrayList<>(List.of(FirstSource.class, SecondSource.class));

        GameSpecSourceInstantiator instantiator = new GameSpecSourceInstantiator();
        List<GameSpecSource> result = instantiator.instantiateGameSpecSources(classList);

        assertEquals(2, result.size());
    }

    @Test
    void shouldInstantiateEmptyListFromEmptyListOfSources() {
        List<Class> classList = new ArrayList<>();

        GameSpecSourceInstantiator instantiator = new GameSpecSourceInstantiator();
        List<GameSpecSource> result = instantiator.instantiateGameSpecSources(classList);

        assertEquals(0, result.size());
    }

    @Test
    void shouldThrowExceptionForIncorrectClass() {
        assertThrows(GameSpecSourceInstantiator.GameSpecInstantiationException.class, () -> {
            List<Class> classList = new ArrayList<>(List.of(
                Class.forName("net.gazeplay.commons.utils.FileUtils")
            ));

            GameSpecSourceInstantiator instantiator = new GameSpecSourceInstantiator();
            instantiator.instantiateGameSpecSources(classList);
        });
    }
}
