package net.gazeplay.games.searchflag;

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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * "Chercher le drapeau" (GazePlayEmmanuel, 7/12/2026): the series drawn, the name in the middle then at the bottom
 * before the flags, the grids of the 3 levels, a wrong flag crossed out, the flag asked found then the next country, the
 * progress of the series shown or not (a setting), the screens in their order and the results.
 */
@ExtendWith(ApplicationExtension.class)
class SearchFlagTest {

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
        when(configuration.isSearchFlagProgressShown()).thenReturn(true);
    }

    private static <T> T fx(final Callable<T> action) throws Exception {
        return WaitForAsyncUtils.asyncFx(action).get();
    }

    private SearchFlag launched(final SearchFlagLevel level, final boolean chained, final long seed) throws Exception {
        return fx(() -> {
            gameArea.getChildren().clear();
            final SearchFlag game = new SearchFlag(gameContext, stats, level, chained, seed);
            launchedGames.add(game).launch();
            return game;
        });
    }

    /**
     * The name 2 s in the middle, then its slide of 1 s: the flags are shown.
     */
    private static void waitForTheFlags(final SearchFlag game) {
        game.tick(2);
        game.tick(1);
    }

    private static SearchFlag.Card card(final SearchFlag game, final boolean asked) {
        for (final SearchFlag.Card card : game.getCards()) {
            if ((card.place == game.getSeries().place()) == asked && !card.crossed) {
                return card;
            }
        }
        throw new AssertionError("no card");
    }

    /**
     * Looks at a card until its ring is full (a fixation of 20 ms in the tests).
     */
    private static void choose(final SearchFlag game, final SearchFlag.Card card) {
        game.aimAt(card.x + card.width / 2, card.y + card.height / 2);
        game.tick(0.03);
    }

    @Test
    void shouldAskEveryCountryOfTheLevelOnceAndShowEveryGroupOfContinents() {
        final SearchFlagDeck deck = new SearchFlagDeck(3);
        for (final SearchFlagLevel level : SearchFlagLevel.values()) {
            final long countries = java.util.Arrays.stream(SearchFlagCountry.values()).filter(level::contains).count();
            final Set<SearchFlagCountry> asked = EnumSet.noneOf(SearchFlagCountry.class);
            for (int i = 0; i < countries; i++) {
                final SearchFlagDeck.Series series = deck.next(level);
                asked.add(series.asked());
                assertEquals(level.getFlags(), series.flags().size());
                assertEquals(level.getFlags(), new HashSet<>(series.flags()).size(), series.flags().toString());
                assertEquals(series.asked(), series.flags().get(series.place()));
                assertTrue(series.flags().stream().allMatch(level::contains), series.flags().toString());
                for (final var group : level.getGroups()) {
                    assertTrue(series.flags().stream().anyMatch(country -> group.contains(country.getContinent())),
                        level + " " + series.flags());
                }
            }
            assertEquals(countries, asked.size(), level.name());
        }
        assertEquals(15, java.util.Arrays.stream(SearchFlagCountry.values()).filter(SearchFlagLevel.LEVEL_1::contains)
            .count());
        assertEquals(new SearchFlagDeck(5).next(SearchFlagLevel.LEVEL_3),
            new SearchFlagDeck(5).next(SearchFlagLevel.LEVEL_3));
    }

    @Test
    void shouldHaveAFlagForEveryCountry() {
        for (final SearchFlagCountry country : SearchFlagCountry.values()) {
            assertNotNull(getClass().getClassLoader().getResource(country.flagPath()), country.flagPath());
        }
    }

    @Test
    void shouldShowTheNameInTheMiddleThenAtTheBottomBeforeTheFlags() throws Exception {
        final SearchFlag game = launched(SearchFlagLevel.LEVEL_1, false, 7);
        fx(() -> {
            game.next();
            assertEquals(SearchFlag.Phase.NAME, game.getPhase());
            assertTrue(game.getCards().isEmpty());
            assertEquals("SearchFlagCountry_" + game.getSeries().asked().getCode(), game.getName().getText());
            final double middle = game.getName().getBoundsInParent().getCenterY();
            assertEquals(SearchFlag.HEIGHT / 2, middle, 2);
            // Nothing to choose while the name is shown
            game.aimAt(640, 300);
            assertEquals(-1, game.getLooked());
            game.tick(1.9);
            assertEquals(SearchFlag.Phase.NAME, game.getPhase());
            game.tick(0.6);
            assertEquals(SearchFlag.Phase.SLIDE, game.getPhase());
            assertTrue(game.getName().getBoundsInParent().getCenterY() > middle);
            game.tick(0.6);
            assertEquals(SearchFlag.Phase.CHOICE, game.getPhase());
            assertEquals(SearchFlag.NAME_BOTTOM_Y, game.getName().getBoundsInParent().getCenterY(), 2);
            assertEquals(4, game.getCards().size());
            for (final SearchFlag.Card card : game.getCards()) {
                assertTrue(card.y + card.height < game.getName().getBoundsInParent().getMinY(), card.y + "");
            }
            return null;
        });
    }

    @Test
    void shouldLayTheGridsOfTheThreeLevelsBetweenTheLabelAndTheName() throws Exception {
        for (final SearchFlagLevel level : SearchFlagLevel.values()) {
            final SearchFlag game = launched(level, false, 1);
            fx(() -> {
                game.next();
                waitForTheFlags(game);
                return null;
            });
            assertEquals(level.getFlags(), game.getCards().size());
            for (final SearchFlag.Card card : game.getCards()) {
                assertTrue(card.y >= SearchFlag.GRID_TOP && card.y + card.height <= SearchFlag.GRID_BOTTOM,
                    level.name());
                assertTrue(card.x >= 0 && card.x + card.width <= SearchFlag.WIDTH, level.name());
            }
        }
    }

    @Test
    void shouldCrossOutAWrongFlagThenGoToTheNextCountryWhenTheRightOneIsFound() throws Exception {
        final SearchFlag game = launched(SearchFlagLevel.LEVEL_2, false, 11);
        fx(() -> {
            game.next();
            waitForTheFlags(game);
            final SearchFlag.Card wrong = card(game, false);
            choose(game, wrong);
            assertTrue(wrong.crossed);
            assertEquals(1, game.getMistakes());
            assertEquals(-1, game.cardAt(wrong.x + wrong.width / 2, wrong.y + wrong.height / 2));

            choose(game, card(game, true));
            assertTrue(game.isPaused());
            assertEquals(1, game.getLevelFound());
            game.tick(2);
            assertEquals(1, game.getSeriesNumber());
            game.tick(1);
            assertEquals(2, game.getSeriesNumber());
            // The next country starts with its name in the middle
            assertEquals(SearchFlag.Phase.NAME, game.getPhase());
            assertTrue(game.getCards().isEmpty());
            return null;
        });
        verify(stats).incrementNumberOfMistakes();
        verify(stats).incrementNumberOfGoalsReached();
        verify(stats, times(2)).incrementNumberOfGoalsToReach();
    }

    @Test
    void shouldShowTheProgressOfTheSeriesUnlessTheSettingHidesIt() throws Exception {
        final SearchFlag game = launched(SearchFlagLevel.LEVEL_1, false, 1);
        fx(() -> {
            game.next();
            return null;
        });
        assertTrue(game.seriesLabel().contains("SearchFlagSeriesLabel"), game.seriesLabel());
        when(configuration.isSearchFlagProgressShown()).thenReturn(false);
        assertEquals("SearchFlagLevelLabel", game.seriesLabel());
    }

    @Test
    void shouldOfferEachLevelAloneAndChainedFromTheFirstTwo() {
        final List<GroupedGameVariant> variants = new ArrayList<>();
        for (final IGameVariant variant : SearchFlagGameLauncher.variants().getVariants()) {
            variants.add((GroupedGameVariant) variant);
        }
        assertEquals(5, variants.size());
        assertEquals(SearchFlagGameLauncher.variant(SearchFlagLevel.LEVEL_1, false), variants.getFirst());
        assertFalse(variants.contains(SearchFlagGameLauncher.variant(SearchFlagLevel.LEVEL_3, true)));
        assertTrue(variants.stream().allMatch(variant -> variant.getExtras().isEmpty()));
    }

    @Test
    void shouldPlayTheFiveSeriesThenWriteTheResults() throws Exception {
        final SearchFlag game = launched(SearchFlagLevel.LEVEL_1, false, 21);
        final List<String> asked = new ArrayList<>();
        fx(() -> {
            game.next();
            for (int series = 1; series <= SearchFlag.SERIES_PER_LEVEL; series++) {
                assertEquals(series, game.getSeriesNumber());
                asked.add(game.getSeries().asked().getResultsName());
                waitForTheFlags(game);
                if (series == 1) {
                    choose(game, card(game, false));
                }
                choose(game, card(game, true));
                game.tick(3);
            }
            assertEquals(SearchFlag.Screen.LEVEL_END, game.getScreen());
            assertFalse(game.hasNextLevel());
            game.next();
            return null;
        });
        assertEquals(SearchFlag.Screen.OVER, game.getScreen());
        verify(gameContext).backToMenu(stats, game);
        final Path folder = game.getSessionFolder().getFolder();
        assertTrue(folder.getFileName().toString().contains("_ChercherLeDrapeau_Niveau1"), folder.toString());
        final List<String> summary = Files.readAllLines(folder.resolve("resultats.csv"), StandardCharsets.UTF_8);
        assertEquals(2, summary.size(), String.join("\n", summary));
        final List<String> results = Files.readAllLines(folder.resolve("Niveau1").resolve("resultats.csv"),
            StandardCharsets.UTF_8);
        assertEquals(8, results.size(), String.join("\n", results));
        assertTrue(results.get(1).startsWith("1;consigne;1;"), results.get(1));
        for (int series = 1; series <= 5; series++) {
            final String row = results.get(series + 1);
            assertTrue(row.startsWith((series + 1) + ";serie;1;") && row.contains(";réussi;")
                && row.contains(";" + asked.get(series - 1) + ";Europe;"), row);
        }
        assertTrue(results.get(7).startsWith("7;fin_niveau;1;") && results.get(7).contains(";1;;;5;5;"),
            results.get(7));
        final String series = Files.readString(folder.resolve("Niveau1").resolve("series.json"),
            StandardCharsets.UTF_8);
        assertEquals(5, series.split("\"placeBonDrapeau\"").length - 1, series);
        final String session = Files.readString(folder.resolve("session.json"), StandardCharsets.UTF_8);
        assertTrue(session.contains("\"terminee\": true") && session.contains("\"avancementAffiche\": true"), session);
        final String events = Files.readString(folder.resolve("Niveau1").resolve("evenements.csv"),
            StandardCharsets.UTF_8);
        assertTrue(events.contains("mauvais_drapeau") && events.contains("drapeaux_affiches"), events);
    }

    @Test
    void shouldChainTheLevelsUpToTheThird() throws Exception {
        final SearchFlag game = launched(SearchFlagLevel.LEVEL_2, true, 4);
        final List<String> seen = new ArrayList<>();
        fx(() -> {
            while (game.getScreen() != SearchFlag.Screen.OVER) {
                if (game.getScreen() != SearchFlag.Screen.SERIES) {
                    seen.add(game.getScreen() + " " + game.getLevel().getNumber());
                }
                game.next();
            }
            return null;
        });
        assertEquals(List.of("INSTRUCTION 2", "LEVEL_END 2", "NEXT_LEVEL 2", "INSTRUCTION 3", "LEVEL_END 3"), seen);
        verify(gameContext).backToMenu(stats, game);
        final Path folder = game.getSessionFolder().getFolder();
        assertTrue(folder.getFileName().toString().contains("_ChercherLeDrapeau_Enchainement_Niveau2"),
            folder.toString());
        assertEquals(3, Files.readAllLines(folder.resolve("resultats.csv"), StandardCharsets.UTF_8).size());
        assertTrue(Files.isRegularFile(folder.resolve("Niveau3").resolve("series.json")));
    }
}
