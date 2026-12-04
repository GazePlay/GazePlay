package net.gazeplay.games.follow;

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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * "Suivre le chemin" (GazePlayEmmanuel, 2/12/2026): the screens in their order with Space, the boy selected by a
 * fixation then following the gaze, the keys picked up and exchanged, the door opened by the right key, the wrong key
 * brought to the door (two mistakes, back to the start, the key taken out), the ruby, and the results.
 */
@ExtendWith(ApplicationExtension.class)
class FollowThePathTest {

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

    private FollowThePath launched(final FollowLevel level, final long seed) throws Exception {
        return fx(() -> {
            gameArea.getChildren().clear();
            final FollowThePath game = new FollowThePath(gameContext, stats, level, seed);
            launchedGames.add(game).launch();
            return game;
        });
    }

    /**
     * Launched, on the level itself, the boy selected.
     */
    private FollowThePath playing(final FollowLevel level, final long seed) throws Exception {
        final FollowThePath game = launched(level, seed);
        fx(() -> {
            game.next();
            return null;
        });
        selectTheBoy(game);
        assertTrue(game.isBoySelected());
        return game;
    }

    /**
     * Looks at the boy until his ring is full (a fixation of 20 ms in the tests).
     */
    private static void selectTheBoy(final FollowThePath game) throws Exception {
        fx(() -> {
            game.aimAt(game.getBoyX(), game.getBoyY());
            return null;
        });
        WaitForAsyncUtils.sleep(400, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Leads the boy with the gaze from box to box, by the shortest way, to a box.
     */
    private static void walkTo(final FollowThePath game, final FollowMaze.Cell target) throws Exception {
        fx(() -> {
            final FollowMaze maze = game.getMaze();
            final FollowMaze.Cell from = maze.cellAt(game.getBoyX(), game.getBoyY());
            for (final FollowMaze.Cell cell : maze.path(from, target)) {
                goTowards(game, maze.centerX(cell), maze.centerY(cell));
            }
            return null;
        });
    }

    /**
     * Looks at a point until the boy is there, or stopped (a wall, the door, a pause, the end of the level).
     */
    private static void goTowards(final FollowThePath game, final double x, final double y) {
        game.aimAt(x, y);
        for (int i = 0; i < 300 && Math.hypot(game.getBoyX() - x, game.getBoyY() - y) > 0.5
            && game.getScreen() == FollowThePath.Screen.LEVEL && !game.isPaused(); i++) {
            game.move(0.02);
        }
    }

    /**
     * From the box in front of the door, towards the door.
     */
    private static void pushTheDoor(final FollowThePath game) throws Exception {
        fx(() -> {
            final FollowMaze maze = game.getMaze();
            goTowards(game, maze.centerX(maze.getRuby()), maze.centerY(maze.getRuby()));
            return null;
        });
    }

    /**
     * A maze and the keys to pick up in it, in their order.
     */
    private record Found(long seed, List<FollowMaze.Key> keys) {
    }

    /**
     * @return the first seed of a level where keys can be picked up in the order given (true: the right key, false: a
     *   wrong one), then the door reached, by ways that cross no other key
     */
    private static Found find(final FollowLevel level, final Boolean... rights) {
        for (long seed = 0; seed < 2000; seed++) {
            final FollowMaze maze = FollowMaze.generate(level, seed);
            final List<FollowMaze.Key> chosen = choose(maze, maze.getStart(), List.of(rights), new ArrayList<>());
            if (chosen != null) {
                return new Found(seed, chosen);
            }
        }
        throw new AssertionError("no seed found");
    }

    private static List<FollowMaze.Key> choose(final FollowMaze maze, final FollowMaze.Cell from,
                                               final List<Boolean> rights, final List<FollowMaze.Key> chosen) {
        if (chosen.size() == rights.size()) {
            return free(maze, from, maze.getDoorFront(), null) ? chosen : null;
        }
        final boolean right = rights.get(chosen.size());
        for (final FollowMaze.Key key : maze.getKeys()) {
            if (chosen.contains(key) || (key.color() == maze.getRightKey()) != right
                || !free(maze, from, key.cell(), key)) {
                continue;
            }
            final List<FollowMaze.Key> next = new ArrayList<>(chosen);
            next.add(key);
            final List<FollowMaze.Key> result = choose(maze, key.cell(), rights, next);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    private static boolean free(final FollowMaze maze, final FollowMaze.Cell from, final FollowMaze.Cell to,
                                final FollowMaze.Key allowed) {
        for (final FollowMaze.Cell cell : maze.path(from, to)) {
            for (final FollowMaze.Key key : maze.getKeys()) {
                if (key != allowed && key.cell().equals(cell) && !cell.equals(from)) {
                    return false;
                }
            }
        }
        return true;
    }

    @Test
    void shouldGoThroughTheScreensInTheirOrderWithSpace() throws Exception {
        final FollowThePath game = launched(FollowLevel.LEVEL_1, 1);
        assertEquals(FollowThePath.Screen.INSTRUCTION, game.getScreen());
        fx(() -> {
            game.next();
            return null;
        });
        assertEquals(FollowThePath.Screen.LEVEL, game.getScreen());
        verify(gameContext).onGameStarted();
        verify(stats).incrementNumberOfGoalsToReach();
        fx(() -> {
            game.next();
            return null;
        });
        assertEquals(FollowThePath.Screen.LEVEL_END, game.getScreen());
        verify(gameContext, never()).showRoundStats(stats, game);
        fx(() -> {
            game.next();
            return null;
        });
        assertEquals(FollowThePath.Screen.OVER, game.getScreen());
        verify(gameContext).showRoundStats(stats, game);
    }

    @Test
    void shouldNotMoveTheBoyBeforeHeIsSelected() throws Exception {
        final FollowThePath game = launched(FollowLevel.LEVEL_1, 1);
        when(gameContext.isSelectionBlocked()).thenReturn(true);
        fx(() -> {
            game.next();
            return null;
        });
        final double startX = game.getBoyX();
        selectTheBoy(game);
        assertFalse(game.isBoySelected(), "no fixation during the delay");
        fx(() -> {
            goTowards(game, startX + 200, game.getBoyY());
            return null;
        });
        assertEquals(startX, game.getBoyX());

        when(gameContext.isSelectionBlocked()).thenReturn(false);
        fx(() -> {
            game.aimAt(0, 0);
            return null;
        });
        selectTheBoy(game);
        assertTrue(game.isBoySelected());
        assertEquals(1, game.getSelections());
    }

    /**
     * Level 1: the key, the door opened, the ruby; one goal, no mistake.
     */
    @Test
    void shouldPlayALevelWithTheRightKey() throws Exception {
        final Found found = find(FollowLevel.LEVEL_1, true);
        final FollowThePath game = playing(FollowLevel.LEVEL_1, found.seed());
        final FollowMaze maze = game.getMaze();
        walkTo(game, found.keys().get(0).cell());
        assertEquals(maze.getRightKey(), game.getCarried());
        walkTo(game, maze.getDoorFront());
        assertFalse(game.isDoorOpen());
        pushTheDoor(game);
        assertTrue(game.isDoorOpen(), () -> "boy " + game.getBoyX() + "," + game.getBoyY() + " door "
            + java.util.Arrays.toString(maze.getDoor()) + " front " + maze.getDoorFront() + " ruby " + maze.getRuby()
            + " carried " + game.getCarried() + " seed " + found.seed());
        assertNull(game.getCarried(), "the key stays in the door");
        walkTo(game, maze.getRuby());
        assertTrue(game.isPaused(), "a short pause by the ruby");
        assertTrue(game.getDistance() > 0);
        WaitForAsyncUtils.sleep(1500, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(FollowThePath.Screen.LEVEL_END, game.getScreen());
        verify(stats).incrementNumberOfGoalsReached();
        verify(stats, never()).incrementNumberOfMistakes();
        assertEquals(0, game.getMistakes());
    }

    /**
     * Without key, the door is only a wall.
     */
    @Test
    void shouldStopAtTheClosedDoorWithoutKey() throws Exception {
        final FollowThePath game = playing(FollowLevel.LEVEL_1, find(FollowLevel.LEVEL_1).seed());
        final FollowMaze maze = game.getMaze();
        walkTo(game, maze.getDoorFront());
        pushTheDoor(game);
        assertFalse(game.isDoorOpen());
        assertFalse(game.isPaused());
        assertEquals(maze.getDoorFront(), maze.cellAt(game.getBoyX(), game.getBoyY()));
    }

    /**
     * Level 2: a wrong key picked up (a mistake), brought to the door (a mistake more): a pause, then the boy back at
     * the start, to be selected again, and the key out of the game.
     */
    @Test
    void shouldSendTheBoyBackWithAWrongKey() throws Exception {
        final Found found = find(FollowLevel.LEVEL_2, false);
        final FollowThePath game = playing(FollowLevel.LEVEL_2, found.seed());
        final FollowMaze maze = game.getMaze();
        final FollowMaze.Key wrong = found.keys().get(0);
        walkTo(game, wrong.cell());
        assertEquals(wrong.color(), game.getCarried());
        assertEquals(1, game.getMistakes());
        walkTo(game, maze.getDoorFront());
        pushTheDoor(game);
        assertTrue(game.isPaused(), "the mark of the wrong key");
        assertFalse(game.isDoorOpen());
        WaitForAsyncUtils.sleep(1500, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertFalse(game.isPaused());
        assertFalse(game.isBoySelected(), "to be selected again");
        assertNull(game.getCarried());
        assertEquals(maze.getStart(), maze.cellAt(game.getBoyX(), game.getBoyY()));
        assertEquals(1, game.getReturns());
        assertTrue(game.getKeysInGame().stream().noneMatch(key -> key.color() == wrong.color()), "out of the game");
        assertEquals(2, game.getKeysInGame().size());
        assertEquals(2, game.getMistakes());
        verify(stats, times(2)).incrementNumberOfMistakes();
    }

    /**
     * Over another key, the boy exchanges them: the first goes back to its place.
     */
    @Test
    void shouldExchangeTheKeys() throws Exception {
        final Found found = find(FollowLevel.LEVEL_2, false, true);
        final FollowThePath game = playing(FollowLevel.LEVEL_2, found.seed());
        final FollowMaze maze = game.getMaze();
        final FollowMaze.Key wrong = found.keys().get(0);
        final FollowMaze.Key right = found.keys().get(1);
        walkTo(game, wrong.cell());
        walkTo(game, right.cell());
        assertEquals(maze.getRightKey(), game.getCarried());
        assertEquals(List.of(wrong.color(), right.color()), game.getKeysPickedUp());
        assertEquals(3, game.getKeysInGame().size(), "the wrong key is back at its place");
        assertEquals(1, game.getMistakes());
    }

    /**
     * "Appuyez sur [Espace] pour continuer" at the bottom right of every screen but the level (asked by the client on
     * 4/12/2026).
     */
    @Test
    void shouldShowTheKeyToGoOnOnEveryScreenButTheLevel() throws Exception {
        final FollowThePath game = launched(FollowLevel.LEVEL_3, 2);
        for (int i = 0; i < 3; i++) {
            final String seen = fx(() -> {
                final String screen = game.getScreen() + (gameArea.lookup("#spaceHint") == null ? "" : " hint");
                game.next();
                return screen;
            });
            assertEquals(!seen.split(" ")[0].equals("LEVEL"), seen.endsWith(" hint"), seen);
        }
    }

    /**
     * The results of a whole level: a row per screen, the measures of the level, the plan of the maze in session.json,
     * the events of the keys and of the door.
     */
    @Test
    void shouldWriteTheResultsOfTheSession() throws Exception {
        final Found found = find(FollowLevel.LEVEL_2, false);
        final long seed = found.seed();
        final FollowThePath game = playing(FollowLevel.LEVEL_2, seed);
        final FollowMaze maze = game.getMaze();
        walkTo(game, found.keys().get(0).cell());
        walkTo(game, maze.getDoorFront());
        pushTheDoor(game);
        WaitForAsyncUtils.sleep(1500, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        fx(() -> {
            game.next();
            game.next();
            return null;
        });
        assertEquals(FollowThePath.Screen.OVER, game.getScreen());
        final Path folder = game.getSessionFolder().getFolder();
        assertTrue(folder.getFileName().toString().contains("_SuivreLeChemin_Niveau2"), folder.toString());
        final List<String> results = Files.readAllLines(folder.resolve("resultats.csv"), StandardCharsets.UTF_8);
        assertEquals(4, results.size(), String.join("\n", results));
        assertTrue(results.get(0).contains("Mauvaise clé à la porte") && results.get(0).contains("Retours au départ"));
        assertTrue(results.get(1).startsWith("1;consigne;2;"));
        assertTrue(results.get(2).startsWith("2;niveau;2;") && results.get(2).contains(";passé par l'examinateur;"),
            results.get(2));
        assertTrue(results.get(3).startsWith("3;fin_niveau;2;"));
        final String events = Files.readString(folder.resolve("evenements.csv"), StandardCharsets.UTF_8);
        for (final String event : List.of("garcon_selectionne", "cle_ramassee", "erreur", "porte_mauvaise_cle",
            "cle_retiree", "retour_depart", "fin_session")) {
            assertTrue(events.contains(";" + event + ";"), event);
        }
        final String session = Files.readString(folder.resolve("session.json"), StandardCharsets.UTF_8);
        assertTrue(session.contains("\"graine\": " + seed), session);
        assertTrue(session.contains("\"bonneCle\"") && session.contains("\"passages\""));
        assertTrue(session.contains("\"terminee\": true"));
        assertTrue(Files.isRegularFile(folder.resolve("echantillons.csv")));
        assertTrue(Files.isRegularFile(folder.resolve("resultats.xlsx")));
    }

    /**
     * "Suivre le chemin 2" (2/12/2026): the open maze, its own name in the results and its own folder.
     */
    @Test
    void shouldPlaySuivreLeChemin2InTheOpenMaze() throws Exception {
        final FollowThePath game = fx(() -> {
            gameArea.getChildren().clear();
            final FollowThePath created = new FollowThePath(gameContext, stats, FollowVersion.OPEN,
                FollowLevel.LEVEL_1, 5);
            launchedGames.add(created).launch();
            return created;
        });
        assertEquals(FollowMaze.generate(FollowLevel.LEVEL_1, FollowVersion.OPEN, 5).plan(), game.getMaze().plan());
        fx(() -> {
            game.next();
            game.next();
            game.next();
            return null;
        });
        assertEquals(FollowThePath.Screen.OVER, game.getScreen());
        final Path folder = game.getSessionFolder().getFolder();
        assertTrue(folder.getFileName().toString().contains("_SuivreLeChemin2_Niveau1"), folder.toString());
        final String session = Files.readString(folder.resolve("session.json"), StandardCharsets.UTF_8);
        assertTrue(session.contains("\"nomCode\": \"Follow2\""), session);
        assertTrue(session.contains("\"version\": \"ouvert\""), session);
        assertTrue(session.contains("Suivre le chemin 2"), session);
    }

    @Test
    void shouldWriteAnInterruptedSessionWhenLeft() throws Exception {
        final FollowThePath game = launched(FollowLevel.LEVEL_1, 1);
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
     * The same seed gives the same maze, for the replay.
     */
    @Test
    void shouldPlayTheMazeOfItsSeed() throws Exception {
        final FollowThePath game = launched(FollowLevel.LEVEL_3, 1234);
        assertEquals(FollowMaze.generate(FollowLevel.LEVEL_3, 1234).plan(), game.getMaze().plan());
        verify(stats).setGameSeed(1234);
        verify(stats).countMistakes();
    }

    /**
     * Every text of the game is translated in French and in English (formal "vous" in French).
     */
    @Test
    void shouldTranslateEveryTextInFrenchAndEnglish() throws IOException {
        final Path csv = Path.of("..", "gazeplay-core", "src", "main", "resources", "data", "multilinguism",
            "multilinguism.csv");
        final List<String> lines = Files.readAllLines(csv, StandardCharsets.UTF_8);
        final List<String> keys = List.of("Follow", "Follow2", "FollowChooseLevel", "FollowLevel1", "FollowLevel2",
            "FollowLevel3", "FollowLevelLabel", "FollowInstructionTitle1", "FollowInstructionText1",
            "FollowInstructionTitle2", "FollowInstructionText2", "FollowInstructionTitle3", "FollowInstructionText3",
            "FollowBravo", "FollowLevelDone");
        for (final String key : keys) {
            final String line = lines.stream().filter(l -> l.startsWith(key + ",")).findFirst()
                .orElseThrow(() -> new AssertionError("No translation of " + key));
            final String[] columns = line.split("(?<!\\\\),", -1);
            assertFalse(columns[7].isBlank(), key + " in English");
            assertFalse(columns[9].isBlank(), key + " in French");
        }
        assertTrue(lines.stream().anyMatch(l -> l.startsWith("FollowLevelDone,") && l.contains("Vous avez")));
        assertTrue(lines.stream().anyMatch(l -> l.startsWith("FollowInstructionText1,") && l.contains("regardez")));
    }
}
