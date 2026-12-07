package net.gazeplay.games.oddoneout;

import javafx.geometry.Dimension2D;
import javafx.scene.layout.Pane;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.stats.Stats;
import net.gazeplay.games.LaunchedGames;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * "Trouvez l'intrus" (GazePlayEmmanuel, 7/12/2026): the series drawn, the grids of the 4 levels, a wrong image crossed
 * out, the odd one out found then the next series, the fixation kept or not, the progress of the series shown or not (a setting), the screens in their order and the results.
 */
@ExtendWith(ApplicationExtension.class)
class OddOneOutTest {

    @RegisterExtension
    final LaunchedGames launchedGames = new LaunchedGames();

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    IGameContext gameContext;

    @Mock
    Translator translator;

    @Mock
    Stats stats;

    private final Configuration configuration = mock(Configuration.class, withSettings().stubOnly());

    private final Pane gameArea = new Pane();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(gameContext.getChildren()).thenReturn(gameArea.getChildren());
        when(gameContext.getGamePanelDimensionProvider().getDimension2D()).thenReturn(new Dimension2D(1600, 900));
        when(gameContext.getConfiguration()).thenReturn(configuration);
        when(gameContext.getTranslator()).thenReturn(translator);
        when(gameContext.isSelectionBlocked()).thenReturn(false);
        when(translator.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(configuration.getFixationLength()).thenReturn(20);
        when(configuration.isMovingFixationKept()).thenReturn(true);
        when(configuration.isOddOneOutProgressShown()).thenReturn(true);
    }

    private static <T> T fx(final Callable<T> action) throws Exception {
        return WaitForAsyncUtils.asyncFx(action).get();
    }

    private OddOneOut launched(final OddOneOutLevel level, final boolean chained, final long seed) throws Exception {
        return fx(() -> {
            gameArea.getChildren().clear();
            final OddOneOut game = new OddOneOut(gameContext, stats, level, chained, seed);
            launchedGames.add(game).launch();
            return game;
        });
    }

    private static OddOneOut.Card card(final OddOneOut game, final boolean odd) {
        for (final OddOneOut.Card card : game.getCards()) {
            if ((card.place == game.getSeries().odd()) == odd && !card.crossed) {
                return card;
            }
        }
        throw new AssertionError("no card");
    }

    /**
     * Looks at a card until its ring is full (a fixation of 20 ms in the tests).
     */
    private static void choose(final OddOneOut game, final OddOneOut.Card card) {
        game.aimAt(card.x + card.size / 2, card.y + card.size / 2);
        game.tick(0.03);
    }

    @Test
    void shouldDrawEveryThemeOnceBeforeOneComesAgainAndTheOddOneOutFromAnotherTheme() {
        final OddOneOutDeck deck = new OddOneOutDeck(3);
        OddOneOutTheme last = null;
        for (int round = 0; round < 10; round++) {
            final Set<OddOneOutTheme> themes = EnumSet.noneOf(OddOneOutTheme.class);
            for (int i = 0; i < OddOneOutTheme.values().length; i++) {
                final OddOneOutDeck.Series series = deck.next(OddOneOutLevel.LEVEL_4.getImages());
                assertNotEquals(last, series.theme());
                last = series.theme();
                themes.add(series.theme());
                assertNotEquals(series.theme(), series.oddTheme());
                assertEquals(9, series.pictures().size());
                assertEquals(9, new HashSet<>(series.pictures()).size(), series.pictures().toString());
                assertTrue(series.oddTheme().getPictures().contains(series.oddPicture()));
                for (int place = 0; place < 9; place++) {
                    if (place != series.odd()) {
                        assertTrue(series.theme().getPictures().contains(series.pictures().get(place)));
                    }
                }
            }
            assertEquals(EnumSet.allOf(OddOneOutTheme.class), themes);
        }
        // The same seed, the same series (replay)
        assertEquals(new OddOneOutDeck(5).next(4), new OddOneOutDeck(5).next(4));
    }

    @Test
    void shouldHaveAnImageForEveryNameOfTheThemes() {
        for (final OddOneOutTheme theme : OddOneOutTheme.values()) {
            assertTrue(theme.getPictures().size() >= 8, theme.name());
            for (final String picture : theme.getPictures()) {
                assertTrue(getClass().getClassLoader().getResource(theme.path(picture)) != null, theme.path(picture));
            }
        }
    }

    @Test
    void shouldLayTheGridsOfTheFourLevelsBetweenTheLabelAndTheButtons() throws Exception {
        assertTrue(OddOneOut.cardSize(OddOneOutLevel.LEVEL_3) < OddOneOut.cardSize(OddOneOutLevel.LEVEL_2));
        assertTrue(OddOneOut.cardSize(OddOneOutLevel.LEVEL_4) <= OddOneOut.cardSize(OddOneOutLevel.LEVEL_3));
        for (final OddOneOutLevel level : OddOneOutLevel.values()) {
            final OddOneOut game = launched(level, false, 1);
            fx(() -> {
                game.next();
                return null;
            });
            assertEquals(OddOneOut.Screen.SERIES, game.getScreen());
            assertEquals(level.getImages(), game.getCards().size());
            for (final OddOneOut.Card card : game.getCards()) {
                assertTrue(card.y >= OddOneOut.GRID_TOP && card.y + card.size <= OddOneOut.GRID_BOTTOM, level.name());
                assertTrue(card.x >= 0 && card.x + card.size <= OddOneOut.WIDTH, level.name());
            }
        }
    }

    @Test
    void shouldCrossOutAWrongImageThenGoToTheNextSeriesWhenTheOddOneOutIsFound() throws Exception {
        final OddOneOut game = launched(OddOneOutLevel.LEVEL_1, false, 11);
        fx(() -> {
            game.next();
            final OddOneOut.Card wrong = card(game, false);
            choose(game, wrong);
            assertTrue(wrong.crossed);
            assertEquals(1, game.getMistakes());
            // A crossed image can no longer be chosen
            assertEquals(-1, game.cardAt(wrong.x + wrong.size / 2, wrong.y + wrong.size / 2));
            assertEquals(OddOneOut.Screen.SERIES, game.getScreen());
            assertEquals(1, game.getSeriesNumber());

            choose(game, card(game, true));
            assertTrue(game.isPaused());
            assertEquals(1, game.getLevelFound());
            // Nothing can be chosen during the pause, then the next series comes by itself
            game.tick(1);
            assertEquals(1, game.getSeriesNumber());
            game.tick(2);
            assertEquals(2, game.getSeriesNumber());
            assertFalse(game.isPaused());
            return null;
        });
        verify(stats).incrementNumberOfMistakes();
        verify(stats).incrementNumberOfGoalsReached();
        verify(stats, times(2)).incrementNumberOfGoalsToReach();
    }

    @Test
    void shouldKeepTheProgressOfTheRingOnlyForTheSameImage() throws Exception {
        final OddOneOut game = launched(OddOneOutLevel.LEVEL_2, false, 2);
        fx(() -> {
            game.next();
            final OddOneOut.Card first = game.getCards().get(0);
            final OddOneOut.Card second = game.getCards().get(1);
            game.aimAt(first.x + 10, first.y + 10);
            game.tick(0.01);
            assertEquals(10, game.getFixation(), 0.5);
            assertTrue(first.ring.isVisible());
            game.aimAt(-1, -1);
            assertEquals(10, game.getFixation(), 0.5);
            game.aimAt(first.x + 20, first.y + 20);
            game.tick(0.005);
            assertEquals(15, game.getFixation(), 0.5);
            // Another image starts its own ring from zero
            game.aimAt(second.x + 10, second.y + 10);
            assertEquals(0, game.getFixation(), 0.001);
            assertFalse(first.ring.isVisible());
            return null;
        });

        when(configuration.isMovingFixationKept()).thenReturn(false);
        fx(() -> {
            final OddOneOut.Card card = game.getCards().get(2);
            game.aimAt(card.x + 10, card.y + 10);
            game.tick(0.01);
            game.aimAt(-1, -1);
            assertEquals(0, game.getFixation(), 0.001);
            assertFalse(card.ring.isVisible());
            return null;
        });
    }

    @Test
    void shouldShowTheProgressOfTheSeriesUnlessTheSettingHidesIt() throws Exception {
        final OddOneOut game = launched(OddOneOutLevel.LEVEL_1, false, 1);
        fx(() -> {
            game.next();
            return null;
        });
        assertTrue(game.seriesLabel().contains("OddOneOutSeriesLabel"), game.seriesLabel());
        when(configuration.isOddOneOutProgressShown()).thenReturn(false);
        assertEquals("OddOneOutLevelLabel", game.seriesLabel());
    }

    @Test
    void shouldOfferEachLevelAloneAndChainedFromTheFirstThree() {
        final List<GroupedGameVariant> variants = new ArrayList<>();
        for (final IGameVariant variant : OddOneOutGameLauncher.variants().getVariants()) {
            variants.add((GroupedGameVariant) variant);
        }
        assertEquals(7, variants.size());
        assertEquals(OddOneOutGameLauncher.variant(OddOneOutLevel.LEVEL_1, false), variants.getFirst());
        assertFalse(variants.contains(OddOneOutGameLauncher.variant(OddOneOutLevel.LEVEL_4, true)));
        assertTrue(variants.contains(OddOneOutGameLauncher.variant(OddOneOutLevel.LEVEL_3, true)));
        // No other switch: the progress of the series is a setting
        assertTrue(variants.stream().allMatch(variant -> variant.getExtras().isEmpty()));
    }

    @Test
    void shouldPlayTheFiveSeriesThenWriteTheResults() throws Exception {
        final OddOneOut game = launched(OddOneOutLevel.LEVEL_1, false, 21);
        final List<String> odds = new ArrayList<>();
        fx(() -> {
            game.next();
            for (int series = 1; series <= OddOneOut.SERIES_PER_LEVEL; series++) {
                assertEquals(series, game.getSeriesNumber());
                odds.add(game.getSeries().oddPicture());
                if (series == 1) {
                    choose(game, card(game, false));
                }
                choose(game, card(game, true));
                game.tick(3);
            }
            assertEquals(OddOneOut.Screen.LEVEL_END, game.getScreen());
            assertFalse(game.hasNextLevel());
            game.next();
            return null;
        });
        assertEquals(OddOneOut.Screen.OVER, game.getScreen());
        verify(gameContext).backToMenu(stats, game);
        final Path folder = game.getSessionFolder().getFolder();
        assertTrue(folder.getFileName().toString().contains("_TrouvezLIntrus_Niveau1"), folder.toString());
        final List<String> summary = Files.readAllLines(folder.resolve("resultats.csv"), StandardCharsets.UTF_8);
        assertEquals(2, summary.size(), String.join("\n", summary));
        assertTrue(summary.get(1).startsWith("1;Niveau1;"), summary.get(1));
        final List<String> results = Files.readAllLines(folder.resolve("Niveau1").resolve("resultats.csv"),
            StandardCharsets.UTF_8);
        assertEquals(8, results.size(), String.join("\n", results));
        assertTrue(results.get(1).startsWith("1;consigne;1;"), results.get(1));
        for (int series = 1; series <= 5; series++) {
            final String row = results.get(series + 1);
            assertTrue(row.startsWith((series + 1) + ";serie;1;") && row.contains(";réussi;")
                && row.contains(odds.get(series - 1)), row);
        }
        assertTrue(results.get(7).startsWith("7;fin_niveau;1;"), results.get(7));
        // Séries jouées, intrus trouvés, then the time of the series, after the mistakes of the level (1)
        assertTrue(results.get(7).contains(";1;;;5;5;"), results.get(7));
        final String series = Files.readString(folder.resolve("Niveau1").resolve("series.json"),
            StandardCharsets.UTF_8);
        assertEquals(5, series.split("\"themeIntrus\"").length - 1, series);
        final String session = Files.readString(folder.resolve("session.json"), StandardCharsets.UTF_8);
        assertTrue(session.contains("\"terminee\": true") && session.contains("\"avancementAffiche\": true"), session);
        assertTrue(Files.readString(folder.resolve("Niveau1").resolve("evenements.csv"), StandardCharsets.UTF_8)
            .contains("mauvaise_image"));
    }

    @Test
    void shouldChainTheLevelsUpToTheFourth() throws Exception {
        final OddOneOut game = launched(OddOneOutLevel.LEVEL_3, true, 4);
        final List<String> seen = new ArrayList<>();
        fx(() -> {
            while (game.getScreen() != OddOneOut.Screen.OVER) {
                if (game.getScreen() != OddOneOut.Screen.SERIES) {
                    seen.add(game.getScreen() + " " + game.getLevel().getNumber());
                }
                game.next();
            }
            return null;
        });
        assertEquals(List.of("INSTRUCTION 3", "LEVEL_END 3", "NEXT_LEVEL 3", "INSTRUCTION 4", "LEVEL_END 4"), seen);
        verify(gameContext).backToMenu(stats, game);
        final Path folder = game.getSessionFolder().getFolder();
        assertTrue(folder.getFileName().toString().contains("_TrouvezLIntrus_Enchainement_Niveau3"),
            folder.toString());
        assertEquals(3, Files.readAllLines(folder.resolve("resultats.csv"), StandardCharsets.UTF_8).size());
        assertTrue(Files.isRegularFile(folder.resolve("Niveau4").resolve("series.json")));
    }
}
