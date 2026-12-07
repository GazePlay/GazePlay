package net.gazeplay.games.training;

import javafx.geometry.Dimension2D;
import javafx.scene.layout.Pane;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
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

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * "Entraînement" (GazePlayEmmanuel, 1/12/2026): the corridors, the screens in their order with Space, the fixation of
 * the key, the key following the gaze and stopped by the walls, the end on the statistics.
 */
@ExtendWith(ApplicationExtension.class)
class TrainingTest {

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
        when(configuration.getAnimationSpeedRatio()).thenReturn(1.0);
    }

    private static <T> T fx(final Callable<T> action) throws Exception {
        return WaitForAsyncUtils.asyncFx(action).get();
    }

    private Training launched() throws Exception {
        return fx(() -> {
            gameArea.getChildren().clear();
            final Training game = new Training(gameContext, stats);
            launchedGames.add(game).launch();
            return game;
        });
    }

    /**
     * Looks at the key until its ring is full (a fixation of 20 ms in the tests).
     */
    private static void fixTheKey(final Training game) throws Exception {
        fx(() -> {
            game.aimAt(game.getKeyX(), game.getKeyY());
            return null;
        });
        WaitForAsyncUtils.sleep(400, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Looks at a point for a while: the selected key goes towards it.
     */
    private static void lookAt(final Training game, final double x, final double y, final double seconds)
        throws Exception {
        fx(() -> {
            game.aimAt(x, y);
            for (double t = 0; t < seconds && game.getScreen() == Training.Screen.STEP; t += 0.02) {
                game.move(0.02);
            }
            return null;
        });
    }

    @Test
    void shouldGoThroughTheScreensInTheirOrderWithSpace() throws Exception {
        final Training game = launched();
        final List<String> seen = fx(() -> {
            final java.util.ArrayList<String> screens = new java.util.ArrayList<>();
            screens.add(game.getScreen() + " " + game.getStep());
            for (int i = 0; i < 9; i++) {
                game.next();
                screens.add(game.getScreen() + " " + game.getStep());
            }
            return screens;
        });
        assertEquals(List.of("INSTRUCTION 1", "STEP 1", "STEP_END 1", "INSTRUCTION 2", "STEP 2", "STEP_END 2",
            "INSTRUCTION 3", "STEP 3", "STEP_END 3", "FINAL 3"), seen);
        verify(gameContext, never()).backToMenu(stats, game);
        fx(() -> {
            game.next();
            return null;
        });
        assertEquals(Training.Screen.OVER, game.getScreen());
        // Back to the menu, without the statistics screen (client's request of 7/12/2026)
        verify(gameContext).backToMenu(stats, game);
        verify(gameContext, never()).showRoundStats(stats, game);
    }

    /**
     * Step 1: the key in the middle; looked at until its ring is full, the step is done. Nothing can be selected while
     * the delay of the settings runs.
     */
    @Test
    void shouldEndStepOneWhenTheKeyIsFixed() throws Exception {
        final Training game = launched();
        fx(() -> {
            game.next();
            return null;
        });
        assertEquals(Training.WIDTH / 2, game.getKeyX());
        verify(gameContext).onGameStarted();

        when(gameContext.isSelectionBlocked()).thenReturn(true);
        fixTheKey(game);
        assertEquals(Training.Screen.STEP, game.getScreen(), "no fixation during the delay");

        when(gameContext.isSelectionBlocked()).thenReturn(false);
        fx(() -> {
            game.aimAt(0, 0);
            return null;
        });
        fixTheKey(game);
        assertEquals(Training.Screen.STEP_END, game.getScreen());
        verify(stats).incrementNumberOfGoalsReached();
    }

    @Test
    void shouldStopTheFixationWhenTheGazeLeavesTheKey() throws Exception {
        final Training game = launched();
        when(configuration.getFixationLength()).thenReturn(300);
        fx(() -> {
            game.next();
            game.aimAt(game.getKeyX(), game.getKeyY());
            game.aimAt(10, 10);
            return null;
        });
        WaitForAsyncUtils.sleep(600, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(Training.Screen.STEP, game.getScreen());
    }

    /**
     * The gaze leaves the key during its fixation: the ring starts again from zero, or keeps its progress, as chosen in
     * the settings ("Si le regard quitte la cible").
     */
    @Test
    void shouldRestartOrKeepTheFixationAsChosen() throws Exception {
        when(configuration.getFixationLength()).thenReturn(1000);
        for (final boolean kept : new boolean[]{false, true}) {
            when(configuration.isMovingFixationKept()).thenReturn(kept);
            final Training game = launched();
            final double left = fx(() -> {
                game.next();
                game.aimAt(game.getKeyX(), game.getKeyY());
                game.fixate(0.6);
                game.aimAt(10, 10);
                return game.getFixation();
            });
            assertEquals(kept ? 600 : 0, left, 1);
            fx(() -> {
                game.aimAt(game.getKeyX(), game.getKeyY());
                game.fixate(0.5);
                return null;
            });
            assertEquals(kept ? Training.Screen.STEP_END : Training.Screen.STEP, game.getScreen(), "kept: " + kept);
        }
    }

    /**
     * The touch buttons (7/12/2026, client's request, they replace "Appuyez sur [Espace] pour continuer"): the gear at
     * the bottom left of every screen, the arrow at the bottom right of every screen but the steps; the arrow goes on,
     * the gear opens the menu of the game.
     */
    @Test
    void shouldShowTheTouchButtons() throws Exception {
        final Training game = launched();
        for (int i = 0; i < 10; i++) {
            final String seen = fx(() -> {
                final javafx.scene.Node gear = gameArea.lookup("#touchGear");
                final javafx.scene.Node next = gameArea.lookup("#touchNext");
                final String screen = game.getScreen() + (gear == null ? "" : " gear") + (next == null ? "" : " next");
                if (next != null) {
                    final javafx.geometry.Bounds bounds = next.getBoundsInParent();
                    assertTrue(bounds.getMaxX() <= Training.WIDTH && bounds.getMaxY() <= Training.HEIGHT);
                    assertTrue(bounds.getMinX() > Training.WIDTH / 2 && bounds.getMinY() > Training.HEIGHT * 0.8);
                    assertEquals(Boolean.TRUE, next.getProperties().get(IGameContext.MOUSE_ALLOWED_PROPERTY));
                }
                game.next();
                return screen;
            });
            assertEquals(seen.split(" ")[0] + (seen.startsWith("STEP ") ? " gear" : " gear next"), seen);
        }
        final Training other = launched();
        fx(() -> {
            other.nextByButton();
            other.nextByButton();
            other.openMenuByButton();
            return null;
        });
        assertEquals(Training.Screen.STEP, other.getScreen(), "the arrow goes on, but not during a step");
        verify(gameContext).openGameMenu();
    }

    /**
     * Step 2: the key must be selected first; then it follows the gaze to the lock.
     */
    @Test
    void shouldSelectTheKeyThenBringItToTheLock() throws Exception {
        final Training game = launched();
        fx(() -> {
            for (int i = 0; i < 4; i++) {
                game.next();
            }
            return null;
        });
        assertEquals(2, game.getStep());
        assertEquals(Training.Screen.STEP, game.getScreen());

        // Not selected: the key does not move
        lookAt(game, 600, 340, 1);
        assertEquals(170, game.getKeyX());
        assertFalse(game.isKeySelected());

        fixTheKey(game);
        assertTrue(game.isKeySelected());
        final TrainingMap map = game.getMap();
        lookAt(game, map.getLockX(), map.getLockY(), 6);
        assertEquals(Training.Screen.STEP_END, game.getScreen());
        assertEquals(2, game.getStep());
    }

    /**
     * Step 3: the wall stops the key going straight to the lock; it goes round by the passage below.
     */
    @Test
    void shouldGoRoundTheWallAtStepThree() throws Exception {
        final Training game = launched();
        fx(() -> {
            for (int i = 0; i < 7; i++) {
                game.next();
            }
            return null;
        });
        assertEquals(3, game.getStep());
        fixTheKey(game);
        assertTrue(game.isKeySelected());
        final TrainingMap map = game.getMap();

        lookAt(game, map.getLockX(), map.getLockY(), 6);
        assertEquals(Training.Screen.STEP, game.getScreen(), "the wall stops it");
        assertTrue(game.getKeyX() + Training.KEY_RADIUS <= 14 * TrainingMap.BOX + 0.001, "before the wall");

        lookAt(game, 470, 500, 3);
        lookAt(game, 760, 500, 3);
        lookAt(game, 760, 300, 3);
        lookAt(game, map.getLockX(), map.getLockY(), 6);
        assertEquals(Training.Screen.STEP_END, game.getScreen());
    }

    /**
     * The walls of the corridors: the key fits at its start and at the lock, not in a wall, and the slow key does not go
     * faster than its speed.
     */
    @Test
    void shouldBuildTheCorridors() {
        for (final TrainingMap map : List.of(TrainingMap.straight(), TrainingMap.detour())) {
            assertTrue(map.fits(map.getStartX(), map.getStartY(), Training.KEY_RADIUS));
            assertTrue(map.fits(map.getLockX(), map.getLockY(), Training.KEY_RADIUS));
            assertFalse(map.fits(map.getStartX(), 60, Training.KEY_RADIUS), "above the corridor");
        }
        final TrainingMap detour = TrainingMap.detour();
        assertFalse(detour.fits(620, detour.getStartY(), Training.KEY_RADIUS), "in the wall");
        assertTrue(detour.fits(620, 500, Training.KEY_RADIUS), "under the wall");
        assertTrue(detour.fits(480, 500, Training.KEY_RADIUS), "left side of the passage");
        assertTrue(detour.fits(760, 500, Training.KEY_RADIUS), "right side of the passage");
    }

    @Test
    void shouldCountOneGoalPerStep() throws Exception {
        final Training game = launched();
        fx(() -> {
            for (int i = 0; i < 9; i++) {
                game.next();
            }
            return null;
        });
        verify(stats, times(3)).incrementNumberOfGoalsToReach();
        verify(stats, times(3)).notifyNewRoundReady();
    }

    /**
     * The results of a whole session (1/12/2026): its folder, a row per screen (3 instructions, 3 steps, 3 ends of steps
     * and the final screen), the measures of a step done, the events of the key and of Space, the positions.
     */
    @Test
    void shouldWriteTheResultsOfTheSession() throws Exception {
        final Training game = launched();
        fx(() -> {
            game.next();
            return null;
        });
        fixTheKey(game);
        fx(() -> {
            game.aimAt(5, 5);
            // From the end of step 1 to the final screen: 7 screens
            for (int i = 0; i < 7; i++) {
                game.next();
            }
            return null;
        });
        assertEquals(Training.Screen.FINAL, game.getScreen());
        fx(() -> {
            game.next();
            return null;
        });
        final Path folder = game.getSessionFolder().getFolder();
        // "_2", "_3"... after it when other sessions started in the same second
        assertTrue(folder.getFileName().toString().contains("_Entrainement"), folder.toString());
        final List<String> results = Files.readAllLines(folder.resolve("resultats.csv"), StandardCharsets.UTF_8);
        assertEquals(11, results.size(), String.join("\n", results));
        assertTrue(results.get(0).contains("Clé sélectionnée (ms)"));
        assertTrue(results.get(1).startsWith("1;consigne;1;"));
        assertTrue(results.get(2).startsWith("2;etape;1;") && results.get(2).contains(";réussie;"), results.get(2));
        assertTrue(results.get(5).contains(";passée par l'examinateur;"), results.get(5));
        assertTrue(results.get(10).startsWith("10;fin;;"));
        final String events = Files.readString(folder.resolve("evenements.csv"), StandardCharsets.UTF_8);
        for (final String event : List.of("entree_cle", "cle_selectionnee", "selection_possible", "fin_session")) {
            assertTrue(events.contains(";" + event + ";"), event);
        }
        assertTrue(Files.isRegularFile(folder.resolve("echantillons.csv")));
        assertTrue(Files.isRegularFile(folder.resolve("resultats.xlsx")));
        assertTrue(Files.readString(folder.resolve("session.json"), StandardCharsets.UTF_8)
            .contains("\"terminee\": true"));
    }

    /**
     * Left by the menu before the end: the session is written, interrupted.
     */
    @Test
    void shouldWriteAnInterruptedSessionWhenLeft() throws Exception {
        final Training game = launched();
        fx(() -> {
            game.next();
            game.dispose();
            return null;
        });
        final Path folder = game.getSessionFolder().getFolder();
        final List<String> results = Files.readAllLines(folder.resolve("resultats.csv"), StandardCharsets.UTF_8);
        assertTrue(results.get(2).contains(";interrompu;"), results.get(2));
        assertTrue(Files.readString(folder.resolve("session.json"), StandardCharsets.UTF_8)
            .contains("\"terminee\": false"));
    }

    /**
     * Every text of the game is translated in French and in English (formal "vous" in French).
     */
    @Test
    void shouldTranslateEveryTextInFrenchAndEnglish() throws IOException {
        final Path csv = Path.of("..", "gazeplay-core", "src", "main", "resources", "data", "multilinguism",
            "multilinguism.csv");
        final List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
        final List<String> keys = List.of("Training", "TrainingStepOf", "TrainingInstructionTitle1",
            "TrainingInstructionText1", "TrainingInstructionTitle2", "TrainingInstructionText2",
            "TrainingInstructionTitle3", "TrainingInstructionText3", "TrainingBravo", "TrainingStepDone",
            "TrainingAllDone");
        for (final String key : keys) {
            final String line = lines.stream().filter(l -> l.startsWith(key + ",")).findFirst()
                .orElseThrow(() -> new AssertionError("No translation of " + key));
            final String[] columns = line.split("(?<!\\\\),", -1);
            assertFalse(columns[7].isBlank(), key + " in English");
            assertFalse(columns[9].isBlank(), key + " in French");
        }
        assertTrue(lines.stream().anyMatch(l -> l.startsWith("TrainingStepDone,") && l.contains("Vous avez")));
        // The instructions of the client (7/12/2026): the orange disc, then blue
        assertTrue(lines.stream().anyMatch(l -> l.startsWith("TrainingInstructionText2,") && l.contains("disque orange")
            && l.contains("devienne bleu")));
    }
}
