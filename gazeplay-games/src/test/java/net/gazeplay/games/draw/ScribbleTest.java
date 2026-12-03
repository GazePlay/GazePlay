package net.gazeplay.games.draw;

import javafx.geometry.Dimension2D;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.games.GazePlayDirectories;
import net.gazeplay.commons.utils.stats.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Set;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * "Gribouille" (reviewed on 12/11/2026, maintainer's rules): the start delay, the line drawn and smoothed, the pen
 * lifted, the tool bar (colors, eraser, widths, new sheet, keeping the drawing), the goals, the variants.
 */
@ExtendWith(ApplicationExtension.class)
class ScribbleTest {

    /** The games launched by a test, closed after it (18/11/2026). */
    @org.junit.jupiter.api.extension.RegisterExtension
    final net.gazeplay.games.LaunchedGames launchedGames = new net.gazeplay.games.LaunchedGames();

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    IGameContext gameContext;

    private final Configuration configuration = mock(Configuration.class, withSettings().stubOnly());

    @Mock
    Translator translator;

    @Mock
    Stats stats;

    private final Pane gameArea = new Pane();

    /** The pause of the menu Esc (D8). */
    private final net.gazeplay.components.GamePause pause = new net.gazeplay.components.GamePause();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        when(gameContext.getChildren()).thenReturn(gameArea.getChildren());
        when(gameContext.getGamePanelDimensionProvider().getDimension2D()).thenReturn(new Dimension2D(1600, 900));
        when(gameContext.getConfiguration()).thenReturn(configuration);
        when(gameContext.getTranslator()).thenReturn(translator);
        when(translator.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(configuration.getFixationLength()).thenReturn(500);
        when(configuration.getGameStartDelay()).thenReturn(0);
        when(gameContext.getPause()).thenReturn(pause);
    }

    private static <T> T fx(final Callable<T> action) throws Exception {
        return WaitForAsyncUtils.asyncFx(action).get();
    }

    private Scribble launched(final ScribbleBackground background) throws Exception {
        return launched(ScribbleTrace.FREE, background);
    }

    /**
     * @return a game on this background, the rainbow of the palette chosen or not
     */
    private Scribble launched(final ScribbleBackground background, final boolean rainbow) throws Exception {
        final Scribble game = launched(background);
        if (rainbow) {
            fx(() -> {
                game.use(tool(game, Scribble.Tool.Kind.RAINBOW));
                return null;
            });
        }
        return game;
    }

    private Scribble launched(final ScribbleTrace trace, final ScribbleBackground background) throws Exception {
        return launched(trace, background, true);
    }

    private Scribble launched(final ScribbleTrace trace, final ScribbleBackground background,
                              final boolean penShown) throws Exception {
        return fx(() -> {
            gameArea.getChildren().clear();
            final Scribble game = new Scribble(gameContext, stats, trace, background, penShown, 3);
            game.setManual();
            launchedGames.add(game).launch();
            game.step(0.02);
            return game;
        });
    }

    private static Scribble.Tool tool(final Scribble game, final Scribble.Tool.Kind kind) {
        return game.getTools().stream().filter(tool -> tool.getKind() == kind).findFirst().orElseThrow();
    }

    private static Color pixel(final Scribble game, final double x, final double y) {
        final WritableImage image = game.getCanvas().snapshot(null, null);
        return image.getPixelReader().getColor((int) x, (int) y);
    }

    private static void line(final Scribble game, final Scribble.Pen pen, final double smoothing) {
        for (int x = 100; x <= 400; x += 10) {
            game.draw(pen, x, 200, smoothing);
            game.step(0.01);
        }
    }

    @Test
    void shouldDrawNothingDuringTheStartDelay() throws Exception {
        when(configuration.getGameStartDelay()).thenReturn(1000);
        final Scribble game = launched(ScribbleBackground.SHEET);
        fx(() -> {
            assertEquals(Scribble.Phase.WAIT, game.getPhase());
            game.draw(game.getGazePen(), 100, 100, Scribble.GAZE_SMOOTHING);
            assertFalse(game.isDrawn());
            for (int i = 0; i < 60; i++) {
                game.step(0.02);
            }
            assertEquals(Scribble.Phase.PLAY, game.getPhase());
            game.draw(game.getGazePen(), 100, 100, Scribble.GAZE_SMOOTHING);
            assertTrue(game.isDrawn());
            return null;
        });
    }

    @Test
    void shouldDrawASmoothedLineWithTheInk() throws Exception {
        final Scribble game = launched(ScribbleBackground.SHEET);
        fx(() -> {
            final Scribble.Pen pen = game.getGazePen();
            game.draw(pen, 100, 200, Scribble.GAZE_SMOOTHING);
            assertTrue(pen.isDown());
            game.draw(pen, 200, 200, Scribble.GAZE_SMOOTHING);
            // Only part of the way: the trembling is smoothed
            assertEquals(100 + 100 * Scribble.GAZE_SMOOTHING, pen.x, 1e-9);
            line(game, pen, Scribble.GAZE_SMOOTHING);
            assertEquals(ScribbleBackground.SHEET.getInk(), pixel(game, 300, 200));
            assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 300, 400));
            return null;
        });
    }

    @Test
    void shouldLiftThePenWhenTheSourceIsSilent() throws Exception {
        final Scribble game = launched(ScribbleBackground.SHEET);
        fx(() -> {
            final Scribble.Pen pen = game.getGazePen();
            game.draw(pen, 100, 200, Scribble.GAZE_SMOOTHING);
            game.step(Scribble.LIFT_AFTER + 0.05);
            game.draw(pen, 500, 500, Scribble.GAZE_SMOOTHING);
            // A new line starts where the gaze is: nothing joins the two points
            assertEquals(500, pen.x, 1e-9);
            assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 300, 350));
            return null;
        });
    }

    @Test
    void shouldKeepTheGazeAndTheMouseApart() throws Exception {
        final Scribble game = launched(ScribbleBackground.SHEET);
        fx(() -> {
            game.draw(game.getGazePen(), 100, 100, Scribble.GAZE_SMOOTHING);
            game.draw(game.getMousePen(), 600, 600, Scribble.MOUSE_SMOOTHING);
            game.draw(game.getGazePen(), 120, 100, Scribble.GAZE_SMOOTHING);
            assertEquals(100 + 20 * Scribble.GAZE_SMOOTHING, game.getGazePen().x, 1e-9);
            assertEquals(600, game.getMousePen().x, 1e-9);
            return null;
        });
    }

    /**
     * Menu Esc open (D8, maintainer's decision of 3/12/2026): it counts as the gaze leaving the tool and the sheet; the
     * fixation on the tool stops, and the pencil lifts, so that no line is drawn from where it was to where the gaze is
     * when the menu closes.
     */
    @Test
    void shouldLeaveTheToolAndTheSheetWhenTheMenuOpens() throws Exception {
        final Scribble game = launched(ScribbleBackground.SHEET);
        fx(() -> {
            final Scribble.Tool red = game.getTools().stream()
                .filter(tool -> tool.getKind() == Scribble.Tool.Kind.COLOR)
                .skip(1).findFirst().orElseThrow();
            game.lookAt(red);
            game.step(0.3);
            final Scribble.Pen pen = game.getGazePen();
            game.draw(pen, 100, 200, 1);
            assertTrue(pen.isDown());
            pause.setPaused(true);
            pause.setPaused(false);
            assertNull(game.getLooked());
            assertFalse(pen.isDown());
            game.step(0.5);
            assertNotEquals(red.getColor(), game.getColor(), "not chosen without being looked at again");
            final Color before = pixel(game, 300, 200);
            game.draw(pen, 500, 200, 1);
            assertEquals(before, pixel(game, 300, 200), "no line across the sheet");
            return null;
        });
    }

    @Test
    void shouldChooseAToolAfterTheFixation() throws Exception {
        final Scribble game = launched(ScribbleBackground.SHEET);
        fx(() -> {
            final Scribble.Tool red = game.getTools().stream()
                .filter(tool -> tool.getKind() == Scribble.Tool.Kind.COLOR)
                .skip(1).findFirst().orElseThrow();
            game.lookAt(red);
            game.step(0.3);
            assertNotEquals(red.getColor(), game.getColor());
            game.step(0.25);
            assertEquals(red.getColor(), game.getColor());
            assertTrue(red.isChosen());
            assertNull(game.getLooked());

            final Scribble.Tool wide = game.getTools().stream()
                .filter(tool -> tool.getKind() == Scribble.Tool.Kind.WIDTH && tool.getWidthIndex() == 2)
                .findFirst().orElseThrow();
            game.lookAt(wide);
            game.step(0.2);
            game.lookAway(wide);
            game.step(0.5);
            assertEquals(1, game.getWidthIndex());
            game.use(wide);
            assertEquals(2, game.getWidthIndex());
            return null;
        });
    }

    @Test
    void shouldEraseWithThePaper() throws Exception {
        final Scribble game = launched(ScribbleBackground.BOARD);
        fx(() -> {
            line(game, game.getGazePen(), Scribble.GAZE_SMOOTHING);
            assertEquals(ScribbleBackground.BOARD.getInk(), pixel(game, 300, 200));
            game.use(tool(game, Scribble.Tool.Kind.ERASER));
            assertTrue(game.isEraser());
            game.step(1);
            line(game, game.getGazePen(), Scribble.GAZE_SMOOTHING);
            assertEquals(ScribbleBackground.BOARD.getPaper(), pixel(game, 300, 200));
            return null;
        });
    }

    /**
     * Tester's feedback of 23/11/2026, point 46 (maintainer's choice of 26/11/2026): an eraser drawn follows the pen
     * while the eraser is chosen, and erases as wide as its tip.
     */
    @Test
    void shouldShowTheEraserUnderThePen() throws Exception {
        for (final boolean rainbow : new boolean[] {false, true}) {
            final Scribble game = launched(ScribbleBackground.SHEET, rainbow);
            fx(() -> {
                assertFalse(game.getRubber().isVisible());
                line(game, game.getGazePen(), Scribble.GAZE_SMOOTHING);
                game.use(tool(game, Scribble.Tool.Kind.ERASER));
                assertTrue(game.getRubber().isVisible());
                // At first in the middle of the sheet
                final double left = game.getCanvas().getLayoutX();
                final double top = game.getCanvas().getLayoutY();
                assertEquals(left + game.getCanvas().getWidth() / 2, game.getRubber().getLayoutX(), 1e-9);
                game.step(1);
                final Scribble.Pen pen = game.getGazePen();
                line(game, pen, Scribble.GAZE_SMOOTHING);
                assertEquals(left + pen.x, game.getRubber().getLayoutX(), 1e-9);
                assertEquals(top + pen.y, game.getRubber().getLayoutY(), 1e-9);
                // The first line erased, also off its middle
                assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 300, 200));
                assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 300, 204));
                // Looking at the tool bar does not move it; a width changes its size
                final double x = game.getRubber().getLayoutX();
                final double before = game.getRubber().getBoundsInLocal().getHeight();
                game.use(game.getTools().stream()
                    .filter(tool -> tool.getKind() == Scribble.Tool.Kind.WIDTH && tool.getWidthIndex() == 2)
                    .findFirst().orElseThrow());
                assertEquals(x, game.getRubber().getLayoutX(), 1e-9);
                assertTrue(game.getRubber().getBoundsInLocal().getHeight() > before);
                // Back to drawing: hidden
                final Scribble.Tool pencil = game.getTools().stream()
                    .filter(tool -> tool.getKind() == Scribble.Tool.Kind.COLOR
                        || tool.getKind() == Scribble.Tool.Kind.RAINBOW)
                    .findFirst().orElseThrow();
                game.use(pencil);
                assertFalse(game.getRubber().isVisible());
                return null;
            });
        }
        // On the blackboard, a sponge (tester's feedback of 2/12/2026, in place of the board brush): a shadow, the yellow
        // block, its holes
        final Scribble board = launched(ScribbleBackground.BOARD);
        fx(() -> {
            board.use(tool(board, Scribble.Tool.Kind.ERASER));
            assertTrue(board.getRubber().isVisible());
            final javafx.scene.Group picture = (javafx.scene.Group) board.getRubber().getChildren().get(0);
            assertEquals(3, picture.getChildren().size());
            assertEquals(Scribble.SPONGE_HOLES.length,
                ((javafx.scene.Group) picture.getChildren().get(2)).getChildren().size());
            line(board, board.getGazePen(), Scribble.GAZE_SMOOTHING);
            assertEquals(ScribbleBackground.BOARD.getPaper(), pixel(board, 300, 200));
            return null;
        });
    }

    /**
     * Tester's feedback of 23/11/2026, point 47: the dots of the widths take the color chosen (the rainbow when it is
     * chosen), and keep it with the eraser.
     */
    @Test
    void shouldPaintTheDotsOfTheWidthsWithTheColorChosen() throws Exception {
        final Scribble game = launched(ScribbleBackground.BOARD);
        fx(() -> {
            final java.util.List<Scribble.Tool> widths = game.getTools().stream()
                .filter(tool -> tool.getKind() == Scribble.Tool.Kind.WIDTH).toList();
            assertEquals(Scribble.WIDTHS.length, widths.size());
            for (final Scribble.Tool width : widths) {
                assertEquals(ScribbleBackground.BOARD.getInk(), width.getDot().getFill());
            }
            final Scribble.Tool red = game.getTools().stream()
                .filter(tool -> tool.getKind() == Scribble.Tool.Kind.COLOR).skip(1).findFirst().orElseThrow();
            game.use(red);
            game.use(tool(game, Scribble.Tool.Kind.ERASER));
            for (final Scribble.Tool width : widths) {
                assertEquals(red.getColor(), width.getDot().getFill());
            }
            assertNull(tool(game, Scribble.Tool.Kind.SAVE).getDot());
            return null;
        });
        final Scribble rainbow = launched(ScribbleBackground.SHEET, true);
        fx(() -> {
            assertInstanceOf(javafx.scene.paint.LinearGradient.class,
                tool(rainbow, Scribble.Tool.Kind.WIDTH).getDot().getFill());
            return null;
        });
    }

    /**
     * Tester's feedback of 2/12/2026 (D5): no rainbow mode, the rainbow is a color of the palette, after the others; its
     * colors change along the line.
     */
    @Test
    void shouldChangeTheColorAlongTheLineWithTheRainbow() throws Exception {
        final Scribble game = launched(ScribbleBackground.SHEET, true);
        fx(() -> {
            final java.util.List<Scribble.Tool.Kind> kinds = game.getTools().stream().map(Scribble.Tool::getKind)
                .toList();
            assertEquals(kinds.lastIndexOf(Scribble.Tool.Kind.COLOR) + 1, kinds.indexOf(Scribble.Tool.Kind.RAINBOW));
            assertTrue(game.isRainbow());
            assertTrue(tool(game, Scribble.Tool.Kind.RAINBOW).isChosen());
            assertTrue(game.getTools().stream().filter(tool -> tool.getKind() == Scribble.Tool.Kind.COLOR)
                .noneMatch(Scribble.Tool::isChosen));
            final Scribble.Pen pen = game.getGazePen();
            for (int x = 100; x <= 900; x += 10) {
                game.draw(pen, x, 200, 1);
            }
            assertNotEquals(pixel(game, 150, 200), pixel(game, 600, 200));
            return null;
        });
    }

    /**
     * Tester's feedback of 23/11/2026, point 44: nothing left the eraser for the rainbow; then a color leaves it too.
     */
    @Test
    void shouldGoBackFromTheEraserToTheRainbowPencil() throws Exception {
        final Scribble game = launched(ScribbleBackground.SHEET, true);
        fx(() -> {
            final Scribble.Tool rainbow = tool(game, Scribble.Tool.Kind.RAINBOW);
            final Scribble.Tool eraser = tool(game, Scribble.Tool.Kind.ERASER);
            assertTrue(rainbow.isChosen());
            game.use(eraser);
            assertTrue(game.isEraser());
            assertTrue(eraser.isChosen());
            assertFalse(rainbow.isChosen());
            game.lookAt(rainbow);
            game.step(0.55);
            assertFalse(game.isEraser());
            assertTrue(rainbow.isChosen());
            assertFalse(eraser.isChosen());
            line(game, game.getGazePen(), Scribble.GAZE_SMOOTHING);
            assertNotEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 300, 200));
            // A color: the rainbow no longer chosen
            final Scribble.Tool red = game.getTools().stream()
                .filter(tool -> tool.getKind() == Scribble.Tool.Kind.COLOR).skip(1).findFirst().orElseThrow();
            game.use(red);
            assertFalse(game.isRainbow());
            assertTrue(red.isChosen());
            assertFalse(rainbow.isChosen());
            return null;
        });
    }

    @Test
    void shouldCountEachSheetDrawnOnce() throws Exception {
        final Scribble game = launched(ScribbleBackground.SHEET);
        fx(() -> {
            verify(stats, times(1)).incrementNumberOfGoalsToReach();
            game.newSheet();
            // An empty sheet does not count
            verify(stats, never()).incrementNumberOfGoalsReached();
            line(game, game.getGazePen(), Scribble.GAZE_SMOOTHING);
            game.newSheet();
            verify(stats, times(1)).incrementNumberOfGoalsReached();
            verify(stats, times(3)).incrementNumberOfGoalsToReach();
            assertEquals(3, game.getSheets());
            assertFalse(game.isDrawn());
            assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 300, 200));
            return null;
        });
    }

    /**
     * Tester's feedback of 23/11/2026, point 45: the new sheet erased the drawing at once. It is now alone at the
     * bottom, apart, and asks first: ✔ erases, ✖ or no answer keeps the drawing.
     */
    @Test
    void shouldAskBeforeErasingTheDrawing() throws Exception {
        for (final boolean rainbow : new boolean[] {false, true}) {
            final Scribble game = launched(ScribbleBackground.SHEET, rainbow);
            fx(() -> {
                final Scribble.Tool newSheet = tool(game, Scribble.Tool.Kind.NEW_SHEET);
                final Scribble.Tool confirm = tool(game, Scribble.Tool.Kind.CONFIRM);
                final Scribble.Tool cancel = tool(game, Scribble.Tool.Kind.CANCEL);
                final double radius = game.getTools().get(0).getDisc().getRadius();
                // Below all the other buttons, with space between, and in the middle of its row
                for (final Scribble.Tool other : game.getTools()) {
                    if (other != newSheet && other != confirm && other != cancel) {
                        assertTrue(newSheet.getY() - other.getY() > 2.5 * radius, other.getKind().toString());
                    }
                }
                assertTrue(confirm.getX() < newSheet.getX() && newSheet.getX() < cancel.getX());
                assertFalse(isShown(confirm));
                assertTrue(isShown(newSheet));

                line(game, game.getGazePen(), Scribble.GAZE_SMOOTHING);
                game.lookAt(newSheet);
                game.step(0.55);
                assertTrue(game.isAsking());
                assertTrue(game.isDrawn());
                assertNotEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 300, 200));
                assertTrue(isShown(confirm) && isShown(cancel));
                assertFalse(isShown(newSheet));
                assertFalse(game.getMessage().getChildren().isEmpty());

                // ✖: the drawing stays
                game.use(cancel);
                assertFalse(game.isAsking());
                assertTrue(isShown(newSheet));
                assertFalse(isShown(confirm));
                assertTrue(game.getMessage().getChildren().isEmpty());
                assertNotEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 300, 200));

                // No answer: the question goes away, still after the message would have
                game.use(newSheet);
                game.step(Scribble.MESSAGE + 0.1);
                assertTrue(game.isAsking());
                game.step(Scribble.ASK);
                assertFalse(game.isAsking());
                assertTrue(isShown(newSheet));
                assertEquals(1, game.getSheets());

                // The time stops while ✔ or ✖ is being chosen (maintainer, 26/11/2026), with a slow fixation
                when(configuration.getFixationLength()).thenReturn(8000);
                game.use(newSheet);
                game.lookAt(cancel);
                game.step(Scribble.ASK + 1);
                assertTrue(game.isAsking());
                assertTrue(isShown(cancel));
                assertFalse(game.getMessage().getChildren().isEmpty());
                game.lookAway(cancel);
                game.step(Scribble.ASK);
                assertFalse(game.isAsking());
                when(configuration.getFixationLength()).thenReturn(500);

                // Another button: the question goes away too
                game.use(newSheet);
                game.use(tool(game, Scribble.Tool.Kind.ERASER));
                assertFalse(game.isAsking());

                // ✔ by a fixation: the sheet is erased
                game.use(newSheet);
                game.lookAt(confirm);
                game.step(0.55);
                assertFalse(game.isAsking());
                assertEquals(2, game.getSheets());
                assertFalse(game.isDrawn());
                assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 300, 200));
                assertTrue(isShown(newSheet));
                return null;
            });
        }
    }

    private static boolean isShown(final Scribble.Tool tool) {
        return tool.getNode().getParent() != null;
    }

    @Test
    void shouldKeepTheDrawingAsAPictureInTheDrawingsFolder() throws Exception {
        final Scribble game = launched(ScribbleBackground.BOARD);
        final File saved = fx(() -> {
            line(game, game.getGazePen(), Scribble.GAZE_SMOOTHING);
            game.use(tool(game, Scribble.Tool.Kind.SAVE));
            return game.getLastSaved();
        });
        assertNotNull(saved);
        try {
            assertEquals(GazePlayDirectories.getDrawingsDirectory().getCanonicalFile(),
                saved.getParentFile().getCanonicalFile());
            assertTrue(saved.getName().matches("gribouille_\\d{4}-\\d{2}-\\d{2}_\\d{2}-\\d{2}-\\d{2}(-\\d+)?\\.png"),
                saved.getName());
            final BufferedImage image = ImageIO.read(saved);
            assertEquals((int) game.getCanvas().getWidth(), image.getWidth());
            assertEquals(ScribbleBackground.BOARD.getPaper(), argb(image.getRGB(10, image.getHeight() - 10)));
            assertEquals(ScribbleBackground.BOARD.getInk(), argb(image.getRGB(300, 200)));
            verify(stats, times(1)).incrementNumberOfGoalsReached();
            fx(() -> {
                assertFalse(game.getMessage().getChildren().isEmpty());
                game.step(Scribble.MESSAGE + 0.1);
                assertTrue(game.getMessage().getChildren().isEmpty());
                // Kept then a new sheet: counted once
                game.newSheet();
                return null;
            });
            verify(stats, times(1)).incrementNumberOfGoalsReached();
        } finally {
            assertTrue(saved.delete());
        }
    }

    private static Color argb(final int value) {
        return Color.rgb((value >> 16) & 0xFF, (value >> 8) & 0xFF, value & 0xFF);
    }

    @Test
    void shouldStopAndLeaveTheGameArea() throws Exception {
        final Scribble game = launched(ScribbleBackground.SHEET);
        fx(() -> {
            assertFalse(gameArea.getChildren().isEmpty());
            game.dispose();
            assertTrue(gameArea.getChildren().isEmpty());
            assertEquals(Scribble.Phase.OVER, game.getPhase());
            game.draw(game.getGazePen(), 100, 100, 1);
            assertFalse(game.isDrawn());
            return null;
        });
    }

    /**
     * Tester's feedback of 23/11/2026, point 48 (maintainer's choices of 26/11/2026): by fixation, nothing is drawn
     * while the pencil is up (a hollow circle follows the gaze); a fixation puts it down, another one lifts it, and
     * another fixation needs the gaze to move first; a still mouse is a fixation; leaving the sheet lifts the pencil.
     */
    @Test
    void shouldStartAndEndTheLineByFixation() throws Exception {
        final Scribble game = launched(ScribbleTrace.FIXATION, ScribbleBackground.SHEET);
        fx(() -> {
            final Scribble.Pen gaze = game.getGazePen();
            line(game, gaze, Scribble.GAZE_SMOOTHING);
            assertFalse(gaze.isDown());
            assertFalse(game.isDrawn());
            assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 300, 200));
            assertTrue(game.getLiftedPencil().isVisible());

            hold(game, gaze, 400, 200, 0.3);
            assertFalse(gaze.isDown());
            hold(game, gaze, 400, 200, 0.4);
            assertTrue(gaze.isDown());
            assertFalse(game.getLiftedPencil().isVisible());
            assertEquals(ScribbleBackground.SHEET.getInk(), pixel(game, 400, 200));

            for (int x = 400; x <= 700; x += 10) {
                game.draw(gaze, x, 200, Scribble.GAZE_SMOOTHING);
                game.step(0.01);
            }
            assertEquals(ScribbleBackground.SHEET.getInk(), pixel(game, 550, 200));

            hold(game, gaze, 700, 200, 1.0);
            assertFalse(gaze.isDown());
            assertTrue(game.getLiftedPencil().isVisible());
            // Still there: the pencil stays up until the gaze has moved
            hold(game, gaze, 700, 200, 1.0);
            assertFalse(gaze.isDown());
            for (int y = 200; y <= 600; y += 10) {
                game.draw(gaze, 700, y, Scribble.GAZE_SMOOTHING);
                game.step(0.01);
            }
            assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 700, 400));

            // The eye tracker silent: no fixation
            game.step(1);
            assertFalse(gaze.isDown());

            // A still mouse: a fixation without any new point
            game.leaveSheet(gaze);
            final Scribble.Pen mouse = game.getMousePen();
            game.draw(mouse, 200, 600, Scribble.MOUSE_SMOOTHING);
            for (int i = 0; i < 6; i++) {
                game.step(0.1);
            }
            assertTrue(mouse.isDown());
            game.leaveSheet(mouse);
            assertFalse(mouse.isDown());
            assertFalse(game.getLiftedPencil().isVisible());
            return null;
        });
    }

    /**
     * The gaze kept on a point for this time, a point each tenth of a second (the eye tracker does not stay silent).
     */
    private static void hold(final Scribble game, final Scribble.Pen pen, final double x, final double y,
                             final double seconds) {
        for (double t = 0; t < seconds - 1e-9; t += 0.1) {
            game.draw(pen, x, y, Scribble.GAZE_SMOOTHING);
            game.step(0.1);
        }
    }

    /**
     * Tester's feedback of 2/12/2026 (D3): with the pen, a pencil of the ink chosen follows the line, its tip on the pen,
     * and gives way to the eraser; without it, nothing follows the line.
     */
    @Test
    void shouldShowThePenFollowingTheLineWhenChosen() throws Exception {
        final Scribble game = launched(ScribbleTrace.FREE, ScribbleBackground.SHEET, true);
        fx(() -> {
            assertTrue(game.getPencil().isVisible());
            line(game, game.getGazePen(), Scribble.GAZE_SMOOTHING);
            assertEquals(game.getCanvas().getLayoutX() + game.getGazePen().x, game.getPencil().getLayoutX(), 1e-9);
            assertEquals(game.getCanvas().getLayoutY() + game.getGazePen().y, game.getPencil().getLayoutY(), 1e-9);
            final javafx.scene.Group picture = (javafx.scene.Group) game.getPencil().getChildren().get(0);
            final javafx.scene.shape.Rectangle body = (javafx.scene.shape.Rectangle) picture.getChildren().get(2);
            assertEquals(game.getColor(), body.getFill());
            game.use(tool(game, Scribble.Tool.Kind.ERASER));
            assertFalse(game.getPencil().isVisible(), "the eraser instead");
            assertTrue(game.getRubber().isVisible());
            return null;
        });
        // On the blackboard, a stick of chalk of the ink (maintainer's choice of 2/12/2026): its shadow, the stick, a streak
        final Scribble board = launched(ScribbleTrace.FREE, ScribbleBackground.BOARD, true);
        fx(() -> {
            assertTrue(board.getPencil().isVisible());
            final javafx.scene.Group picture = (javafx.scene.Group) board.getPencil().getChildren().get(0);
            assertEquals(3, picture.getChildren().size());
            assertEquals(ScribbleBackground.BOARD.getInk(),
                ((javafx.scene.shape.Rectangle) picture.getChildren().get(1)).getFill());
            return null;
        });
        final Scribble without = launched(ScribbleTrace.FIXATION, ScribbleBackground.BOARD,
            false);
        fx(() -> {
            line(without, without.getGazePen(), Scribble.GAZE_SMOOTHING);
            assertFalse(without.getPencil().isVisible());
            return null;
        });
    }

    /**
     * Tester's feedback of 2/12/2026 (D4): by fixation, each line between putting the pen down and lifting it is kept;
     * "Undo" removes the last one, then the one before, the sheet under them as it was. Not in the free line.
     */
    @Test
    void shouldUndoTheLastLinesDrawnByFixation() throws Exception {
        final Scribble game = launched(ScribbleTrace.FIXATION, ScribbleBackground.SHEET);
        fx(() -> {
            final Scribble.Pen gaze = game.getGazePen();
            assertNotNull(game.getUndoTool());
            assertEquals(0.4, game.getUndoTool().getNode().getOpacity(), 1e-9, "greyed: nothing to undo");
            // A first line, across y = 200
            stroke(game, gaze, 200);
            assertEquals(1, game.getUndoable());
            assertEquals(1, game.getUndoTool().getNode().getOpacity(), 1e-9);
            // A second one, across y = 400
            stroke(game, gaze, 400);
            assertEquals(2, game.getUndoable());
            assertEquals(ScribbleBackground.SHEET.getInk(), pixel(game, 450, 400));

            game.use(game.getUndoTool());
            assertEquals(1, game.getUndoable());
            assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 450, 400), "the last line removed");
            assertEquals(ScribbleBackground.SHEET.getInk(), pixel(game, 450, 200), "the first one kept");

            game.use(game.getUndoTool());
            assertEquals(0, game.getUndoable());
            assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 450, 200));
            assertEquals(0.4, game.getUndoTool().getNode().getOpacity(), 1e-9);
            // Nothing left: nothing happens
            game.use(game.getUndoTool());
            assertEquals(ScribbleBackground.SHEET.getPaper(), pixel(game, 450, 200));
            return null;
        });
        final Scribble free = launched(ScribbleTrace.FREE, ScribbleBackground.SHEET);
        fx(() -> {
            assertNull(free.getUndoTool());
            assertTrue(free.getTools().stream().noneMatch(tool -> tool.getKind() == Scribble.Tool.Kind.UNDO));
            return null;
        });
    }

    /**
     * By fixation: the pen put down at (300, y), a line to (600, y), then lifted by another fixation there.
     */
    private static void stroke(final Scribble game, final Scribble.Pen pen, final double y) {
        for (int x = 100; x <= 300; x += 20) {
            game.draw(pen, x, y, Scribble.GAZE_SMOOTHING);
            game.step(0.01);
        }
        hold(game, pen, 300, y, 0.8);
        assertTrue(pen.isDown());
        for (int x = 300; x <= 600; x += 10) {
            game.draw(pen, x, y, Scribble.GAZE_SMOOTHING);
            game.step(0.01);
        }
        hold(game, pen, 600, y, 1.0);
        assertFalse(pen.isDown());
    }

    /**
     * D5: with the rainbow in the palette, "Undo" adds a row by fixation; the tool bar still fits in the screen, beside
     * the sheet, its buttons apart.
     */
    @Test
    void shouldFitTheToolBarInTheScreen() throws Exception {
        assertEquals(8.5, Scribble.toolRows(ScribbleTrace.FREE));
        assertEquals(9.5, Scribble.toolRows(ScribbleTrace.FIXATION));
        for (final ScribbleTrace trace : ScribbleTrace.values()) {
            final Scribble game = launched(trace, ScribbleBackground.SHEET);
            fx(() -> {
                final double sheetRight = game.getCanvas().getLayoutX() + game.getCanvas().getWidth();
                for (final Scribble.Tool tool : game.getTools()) {
                    final javafx.geometry.Bounds bounds = tool.getNode().getBoundsInParent();
                    assertTrue(bounds.getMinY() >= 0 && bounds.getMaxY() <= 900, trace + " " + tool.getKind());
                    assertTrue(bounds.getMinX() > sheetRight && bounds.getMaxX() <= 1600, trace + " " + tool.getKind());
                }
                return null;
            });
        }
    }

    @Test
    void shouldReadTheVariants() {
        final Set<IGameVariant> variants = new ScribbleGameVariantGenerator().getVariants();
        assertEquals(8, variants.size());
        final Scribble board = ScribbleGameLauncher.create(gameContext,
            new GroupedGameVariant("ScribbleFixationLine", "ScribblePenHidden", "ScribbleBoard", null), stats, 1);
        assertEquals(ScribbleTrace.FIXATION, board.getTrace());
        assertEquals(ScribbleBackground.BOARD, board.getBackground());
        assertFalse(board.isPenShown());
        final Scribble other = ScribbleGameLauncher.create(gameContext, null, stats, 1);
        assertEquals(ScribbleTrace.FREE, other.getTrace());
        assertEquals(ScribbleBackground.SHEET, other.getBackground());
        assertTrue(other.isPenShown());
    }
}
