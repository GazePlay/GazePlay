package net.gazeplay.games.cassebrique;

import javafx.event.Event;
import javafx.geometry.Dimension2D;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.gamevariants.IntGameVariant;
import net.gazeplay.commons.gamevariants.LivesVariant;
import net.gazeplay.commons.gamevariants.UserImagesVariant;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.stats.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.util.Set;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * "Casse-brique" (reviewed on 3/11/2026, maintainer's rules): three lives, the win when all the bricks are broken
 * (once only: the loop of before started it again and again), the levels and their hard bricks, the paddle following
 * the mouse or the gaze inside the screen, the drawings and the variants.
 */
@ExtendWith(ApplicationExtension.class)
class CasseBriqueTest {

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    IGameContext gameContext;

    @Mock
    Configuration configuration;

    @Mock
    Translator translator;

    @Mock
    Stats stats;

    private final Pane gameArea = new Pane();

    /** The pause of the menu Esc (D8). */
    private final net.gazeplay.components.GamePause pause = new net.gazeplay.components.GamePause();

    /**
     * The games launched by a test, closed after it: else "Lost!" shows the statistics after the end of the test, on
     * the mocks of the next class (see "Mémoire des tests" in docs/suivi/REVUE_DES_JEUX.md).
     */
    private final java.util.List<CasseBrique> games = new java.util.ArrayList<>();

    @org.junit.jupiter.api.AfterEach
    void tearDown() throws Exception {
        fx(() -> {
            games.forEach(CasseBrique::dispose);
            games.clear();
            pause.dispose();
            return null;
        });
    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        when(gameContext.getChildren()).thenReturn(gameArea.getChildren());
        when(gameContext.getGamePanelDimensionProvider().getDimension2D()).thenReturn(new Dimension2D(1366, 768));
        when(gameContext.getConfiguration()).thenReturn(configuration);
        when(gameContext.getTranslator()).thenReturn(translator);
        when(translator.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(configuration.getAnimationSpeedRatio()).thenReturn(1.0);
        when(gameContext.getPause()).thenReturn(pause);
    }

    private static <T> T fx(final Callable<T> action) throws Exception {
        return WaitForAsyncUtils.asyncFx(action).get();
    }

    private CasseBrique launched(final CasseBriqueMap map, final CasseBriqueLevel level) throws Exception {
        return fx(() -> {
            gameArea.getChildren().clear();
            final CasseBrique game = new CasseBrique(gameContext, stats, map, level, CasseBriqueBackground.DRAWN, 5);
            games.add(game);
            game.setManual();
            game.launch();
            return game;
        });
    }

    private static void steps(final CasseBrique game, final double seconds) {
        for (double t = 0; t < seconds; t += 0.02) {
            game.step(0.02);
        }
    }

    @Test
    void shouldLoseALifeWhenTheBallFallsThenLoseAfterThree() throws Exception {
        final CasseBrique game = launched(CasseBriqueMap.SMILEY, CasseBriqueLevel.EASY);
        fx(() -> {
            assertEquals(3, game.getLives());
            // A ball going down, far from the paddle
            game.aimAt(100);
            steps(game, 0.1);
            game.throwBall(game.getWidth() - 50, game.getHeight() * 0.8, 0, 1);
            steps(game, 1);
            assertEquals(2, game.getLives());
            assertTrue(game.getWaiting() > 0, "the ball back on the paddle");
            game.fall();
            game.fall();
            return null;
        });
        assertEquals(0, game.getLives());
        assertEquals(CasseBrique.Phase.OVER, game.getPhase());
        verify(gameContext, never()).playWinTransition(anyLong(), any());
    }

    /**
     * Menu Esc open (D8, 3/12/2026): the game lost waits for the menu to close before its statistics.
     */
    @Test
    void shouldWaitForTheMenuToCloseBeforeTheStatisticsOfAGameLost() throws Exception {
        final CasseBrique game = launched(CasseBriqueMap.SMILEY, CasseBriqueLevel.EASY);
        fx(() -> {
            pause.setPaused(true);
            game.fall();
            game.fall();
            game.fall();
            return null;
        });
        WaitForAsyncUtils.sleep(2500, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        verify(gameContext, never()).showRoundStats(any(), any());
        fx(() -> {
            pause.setPaused(false);
            return null;
        });
        WaitForAsyncUtils.sleep(2500, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        verify(gameContext).showRoundStats(any(), any());
    }

    /**
     * "Without hearts" (maintainer's request of 17/11/2026): a fallen ball comes back on the paddle, no life lost, the
     * game never lost; each fallen ball is counted as a mistake.
     */
    @Test
    void shouldBringTheBallBackOnThePaddleWithoutHearts() throws Exception {
        final CasseBrique game = fx(() -> {
            gameArea.getChildren().clear();
            final CasseBrique created = new CasseBrique(gameContext, stats, CasseBriqueMap.SMILEY,
                CasseBriqueLevel.EASY, CasseBriqueBackground.DRAWN, 5);
            games.add(created);
            created.setWithLives(false);
            created.setManual();
            created.launch();
            return created;
        });
        fx(() -> {
            assertFalse(game.isWithLives());
            game.aimAt(100);
            steps(game, 0.1);
            game.throwBall(game.getWidth() - 50, game.getHeight() * 0.8, 0, 1);
            steps(game, 1);
            assertTrue(game.getWaiting() > 0, "the ball back on the paddle");
            for (int i = 0; i < CasseBrique.LIVES + 1; i++) {
                game.fall();
                assertEquals(CasseBrique.Phase.PLAY, game.getPhase());
            }
            assertEquals(CasseBrique.LIVES, game.getLives());
            return null;
        });
        verify(stats, times(CasseBrique.LIVES + 2)).incrementNumberOfMistakes();
        verify(gameContext, never()).showRoundStats(any(), any());
        assertTrue(CasseBriqueGameLauncher.withLives(game,
            new GroupedGameVariant(CasseBriqueBackground.DRAWN.getKey(), CasseBriqueLevel.EASY.getKey(),
                CasseBriqueMap.BLOC.getKey(), null, LivesVariant.WITH)).isWithLives());
    }

    @Test
    void shouldSendTheBallBackWithThePaddle() throws Exception {
        final CasseBrique game = launched(CasseBriqueMap.SMILEY, CasseBriqueLevel.EASY);
        fx(() -> {
            game.aimAt(game.getWidth() / 2);
            steps(game, 0.1);
            game.throwBall(game.getWidth() / 2, game.getHeight() * 0.8, 0, 0.6);
            steps(game, 0.5);
            assertEquals(3, game.getLives(), "not fallen");
            assertTrue(game.getBallY() < game.getHeight() * 0.85, "going up again");
            return null;
        });
    }

    /**
     * The ball goes up to the top of the screen before it bounces (it used to bounce under the lives and the score).
     */
    @Test
    void shouldBounceOnTheTopOfTheScreen() throws Exception {
        // The smile of the normal level has columns without bricks on its sides
        final CasseBrique game = launched(CasseBriqueMap.SMILEY, CasseBriqueLevel.NORMAL);
        fx(() -> {
            // Straight up in a column without bricks (the smile has holes)
            final double margin = game.getHeight() * 0.03;
            double x = margin;
            while (x < game.getWidth() - margin) {
                final double cx = x;
                if (game.getBricks().stream().noneMatch(b -> b.getX() - margin < cx
                    && cx < b.getX() + b.getWidth() + margin)) {
                    break;
                }
                x += 2;
            }
            assertTrue(x < game.getWidth() - margin, "a column without bricks");
            game.throwBall(x, game.getHeight() * 0.5, 0, -1);
            double highest = game.getBallY();
            for (int i = 0; i < 200 && highest > 0; i++) {
                game.step(0.01);
                highest = Math.min(highest, game.getBallY());
            }
            assertTrue(highest < game.getHeight() * 0.03, "up to the top: " + highest);
            return null;
        });
    }

    /**
     * Two walls (3/12/2026): "Bravo", a new wall of the same drawing with all the hearts again, then after the second
     * wall "Bravo" and the statistics.
     */
    @Test
    void shouldBuildTheWallsOfTheVariantWithAllTheHeartsAgain() throws Exception {
        final CasseBrique game = fx(() -> {
            gameArea.getChildren().clear();
            final CasseBrique created = new CasseBrique(gameContext, stats, CasseBriqueMap.SMILEY,
                CasseBriqueLevel.NORMAL, CasseBriqueBackground.DRAWN, 5);
            created.setEnd(CasseBriqueEnd.WALLS_2);
            games.add(created);
            created.setManual();
            created.launch();
            return created;
        });
        @SuppressWarnings("unchecked") final ArgumentCaptor<javafx.event.EventHandler<javafx.event.ActionEvent>>
            bravo = ArgumentCaptor.forClass(javafx.event.EventHandler.class);
        fx(() -> {
            game.fall();
            assertEquals(2, game.getLives());
            for (final CasseBrique.Brick brick : java.util.List.copyOf(game.getBricks())) {
                game.hit(brick);
            }
            assertEquals(1, game.getWallsDone());
            return null;
        });
        verify(gameContext).playWinTransition(anyLong(), bravo.capture());
        fx(() -> {
            bravo.getValue().handle(null);
            assertEquals(CasseBrique.LIVES, game.getLives(), "all the hearts again");
            assertEquals(0, game.getBroken());
            assertEquals(19, game.getBricks().size(), "the same drawing");
            assertEquals(CasseBrique.Phase.PLAY, game.getPhase());
            for (final CasseBrique.Brick brick : java.util.List.copyOf(game.getBricks())) {
                game.hit(brick);
            }
            return null;
        });
        verify(gameContext, never()).showRoundStats(any(), any());
        verify(gameContext, times(2)).playWinTransition(anyLong(), bravo.capture());
        fx(() -> {
            bravo.getValue().handle(null);
            return null;
        });
        verify(gameContext).showRoundStats(stats, game);
        verify(stats, times(38)).incrementNumberOfGoalsReached();
    }

    @Test
    void shouldBreakTheBricksAndWinOnceWhenAllAreBroken() throws Exception {
        final CasseBrique game = launched(CasseBriqueMap.SMILEY, CasseBriqueLevel.NORMAL);
        fx(() -> {
            final int total = game.getToBreak();
            assertEquals(19, total, "the bricks of the smile");
            for (final CasseBrique.Brick brick : java.util.List.copyOf(game.getBricks())) {
                game.hit(brick);
            }
            assertEquals(total, game.getBroken());
            // Steps after the win: no other win
            steps(game, 1);
            return null;
        });
        assertEquals(CasseBrique.Phase.OVER, game.getPhase());
        verify(gameContext, times(1)).playWinTransition(anyLong(), any());
        verify(stats, times(19)).incrementNumberOfGoalsToReach();
        verify(stats, times(19)).incrementNumberOfGoalsReached();
    }

    /**
     * The level changes the number and the size of the bricks only (20/11/2026): 6, 32, 78 and 120 bricks of the block,
     * smaller from level to level, each broken at the first hit; the same paddle in every level.
     */
    @Test
    void shouldGiveMoreAndSmallerBricksFromLevelToLevel() throws Exception {
        final int[] expected = {6, 32, 78, 120};
        double paddle = -1;
        double brickWidth = Double.MAX_VALUE;
        for (final CasseBriqueLevel level : CasseBriqueLevel.values()) {
            final CasseBrique game = launched(CasseBriqueMap.BLOC, level);
            assertEquals(expected[level.ordinal()], game.getToBreak(), level.name());
            assertTrue(game.getBricks().stream().allMatch(b -> b.getHits() == 1), level.name());
            final double width = game.getBricks().getFirst().getWidth();
            assertTrue(width < brickWidth, level + " has smaller bricks");
            brickWidth = width;
            if (paddle >= 0) {
                assertEquals(paddle, game.getPaddleWidth(), 1e-9, "the same paddle");
            }
            paddle = game.getPaddleWidth();
        }
    }

    @Test
    void shouldBreakABrickHitByTheBall() throws Exception {
        final CasseBrique game = launched(CasseBriqueMap.BLOC, CasseBriqueLevel.NORMAL);
        fx(() -> {
            final CasseBrique.Brick low = game.getBricks().stream()
                .max(java.util.Comparator.comparingDouble(CasseBrique.Brick::getY)).orElseThrow();
            game.throwBall(low.getX() + 20, game.getHeight() * 0.8, 0, -0.75);
            steps(game, 1.5);
            assertFalse(game.getBricks().contains(low), "broken");
            return null;
        });
        assertTrue(game.getBroken() >= 1);
    }

    @Test
    void shouldFollowTheMouseInsideTheScreen() throws Exception {
        final CasseBrique game = launched(CasseBriqueMap.BLOC, CasseBriqueLevel.EASY);
        fx(() -> {
            final Node layer = gameArea.getChildren().get(0);
            Event.fireEvent(layer, new MouseEvent(MouseEvent.MOUSE_MOVED, 400, 300, 400, 300, MouseButton.NONE, 0,
                false, false, false, false, false, false, false, false, false, false, null));
            game.step(0.02);
            assertEquals(400, game.getPaddleX(), 1e-9);
            game.aimAt(5000);
            game.step(0.02);
            assertEquals(game.getWidth() - game.getPaddleWidth() / 2, game.getPaddleX(), 1e-9, "inside the screen");
            return null;
        });
    }

    @Test
    void shouldGiveTheVariantsWithMyImagesAndReadOnesOfBefore() {
        final Set<IGameVariant> variants = new CasseBriqueGameVariantGenerator().getVariants();
        // The 4 ends (3/12/2026), with or without hearts (17/11/2026)
        assertEquals(CasseBriqueBackground.values().length * CasseBriqueLevel.values().length
            * CasseBriqueMap.values().length * 4 * 2, variants.size());
        assertEquals(CasseBriqueEnd.WALLS_1, CasseBriqueEnd.of(variants.iterator().next()));
        final GroupedGameVariant mine = new GroupedGameVariant(CasseBriqueBackground.MY_IMAGES.getKey(),
            CasseBriqueLevel.HARD.getKey(), CasseBriqueMap.ARC.getKey(), CasseBriqueBackground.USER_IMAGES_FOLDER,
            CasseBriqueEnd.ENDLESS.getKey(), LivesVariant.WITHOUT);
        assertTrue(variants.contains(mine));
        assertEquals(CasseBriqueEnd.ENDLESS, CasseBriqueEnd.of(mine));
        assertTrue(variants.contains(new GroupedGameVariant(CasseBriqueBackground.DRAWN.getKey(),
            CasseBriqueLevel.EASY.getKey(), CasseBriqueMap.BLOC.getKey(), null, CasseBriqueEnd.WALLS_2.getKey(),
            LivesVariant.WITH)));
        assertFalse(LivesVariant.withLives(mine));
        // A variant of before the hearts keeps them
        assertTrue(LivesVariant.withLives(new GroupedGameVariant(CasseBriqueBackground.DRAWN.getKey(),
            CasseBriqueLevel.EASY.getKey(), CasseBriqueMap.BLOC.getKey(), null)));
        assertEquals("images", UserImagesVariant.folderOf(mine), "the images shared by all the games");
        assertEquals(CasseBriqueMap.ARC, CasseBriqueGameLauncher.mapOf(mine));
        assertEquals(CasseBriqueLevel.HARD, CasseBriqueGameLauncher.levelOf(mine));
        assertEquals(CasseBriqueBackground.MY_IMAGES, CasseBriqueGameLauncher.backgroundOf(mine));
        final IGameVariant old = new IntGameVariant(1);
        assertEquals(CasseBriqueMap.BLOC, CasseBriqueGameLauncher.mapOf(old));
        assertEquals(CasseBriqueLevel.NORMAL, CasseBriqueGameLauncher.levelOf(old));
        assertEquals(CasseBriqueBackground.DRAWN, CasseBriqueGameLauncher.backgroundOf(null));
        assertEquals(CasseBriqueEnd.WALLS_1, CasseBriqueEnd.of(old), "one wall, as before");
        // Each drawing drawn on the grid of each level (20/11/2026)
        for (final CasseBriqueMap map : CasseBriqueMap.values()) {
            for (final CasseBriqueLevel level : CasseBriqueLevel.values()) {
                final String[] rows = map.rows(level);
                assertEquals(level.getLines(), rows.length, map + " " + level);
                for (final String row : rows) {
                    assertEquals(level.getColumns(), row.length(), map + " " + level + " has rows of its width");
                }
            }
        }
    }

    /**
     * "My images": a light veil hides the image of the user and fades as the bricks break (maintainer's request of
     * 3/11/2026).
     */
    @Test
    void shouldFadeTheVeilOverTheImageOfTheUserAsTheBricksBreak() throws Exception {
        final java.io.File folder = UserImagesVariant.directory(CasseBriqueBackground.USER_IMAGES_FOLDER);
        final java.io.File image = new java.io.File(folder, "test-casse-brique.png");
        try (java.io.InputStream in = getClass().getClassLoader()
            .getResourceAsStream("data/surviveAgainstRobots/images/sky.png")) {
            java.nio.file.Files.copy(in, image.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        try {
            final CasseBrique game = fx(() -> {
                gameArea.getChildren().clear();
                final CasseBrique g = new CasseBrique(gameContext, stats, CasseBriqueMap.SMILEY,
                    CasseBriqueLevel.NORMAL, CasseBriqueBackground.MY_IMAGES, 5);
                games.add(g);
                g.setManual();
                g.launch();
                return g;
            });
            fx(() -> {
                assertNotNull(game.getVeil());
                assertEquals(CasseBrique.VEIL_OPACITY, game.getVeil().getOpacity(), 1e-9);
                final java.util.List<CasseBrique.Brick> all = java.util.List.copyOf(game.getBricks());
                for (int i = 0; i < all.size() / 2; i++) {
                    game.hit(all.get(i));
                }
                final double half = game.getVeil().getOpacity();
                assertTrue(half < CasseBrique.VEIL_OPACITY && half > 0, "fading: " + half);
                for (int i = all.size() / 2; i < all.size(); i++) {
                    game.hit(all.get(i));
                }
                assertEquals(0, game.getVeil().getOpacity(), 1e-9, "the image whole at the end");
                return null;
            });
            // Without images of the user, no veil
            assertNull(launched(CasseBriqueMap.SMILEY, CasseBriqueLevel.NORMAL).getVeil());
        } finally {
            assertTrue(image.delete());
        }
    }

    /**
     * "My images" (3/12/2026): a new image at each wall, the first one again when all were shown.
     */
    @Test
    void shouldShowANewImageOfTheUserAtEachWall() throws Exception {
        final java.io.File folder = UserImagesVariant.directory(CasseBriqueBackground.USER_IMAGES_FOLDER);
        final java.util.List<java.io.File> images = java.util.List.of(new java.io.File(folder, "test-mur-1.png"),
            new java.io.File(folder, "test-mur-2.png"));
        for (final java.io.File image : images) {
            try (java.io.InputStream in = getClass().getClassLoader()
                .getResourceAsStream("data/surviveAgainstRobots/images/sky.png")) {
                java.nio.file.Files.copy(in, image.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        }
        try {
            final CasseBrique game = fx(() -> {
                gameArea.getChildren().clear();
                final CasseBrique g = new CasseBrique(gameContext, stats, CasseBriqueMap.SMILEY,
                    CasseBriqueLevel.DISCOVERY, CasseBriqueBackground.MY_IMAGES, 5);
                g.setEnd(CasseBriqueEnd.ENDLESS);
                games.add(g);
                g.setManual();
                g.launch();
                return g;
            });
            @SuppressWarnings("unchecked") final ArgumentCaptor<javafx.event.EventHandler<javafx.event.ActionEvent>>
                bravo = ArgumentCaptor.forClass(javafx.event.EventHandler.class);
            final java.util.List<Integer> shown = new java.util.ArrayList<>();
            for (int wall = 1; wall <= 3; wall++) {
                shown.add(game.getUserImageIndex());
                final int done = wall;
                fx(() -> {
                    java.util.List.copyOf(game.getBricks()).forEach(game::hit);
                    return null;
                });
                verify(gameContext, times(done)).playWinTransition(anyLong(), bravo.capture());
                fx(() -> {
                    bravo.getValue().handle(null);
                    return null;
                });
            }
            assertNotEquals(shown.get(0), shown.get(1), "a new image");
            assertEquals(shown.get(0), shown.get(2), "the first one again");
            verify(gameContext, never()).showRoundStats(any(), any());
        } finally {
            images.forEach(image -> assertTrue(image.delete()));
        }
    }

    @Test
    void shouldRemoveEverythingWhenDisposed() throws Exception {
        final CasseBrique game = launched(CasseBriqueMap.BLOC, CasseBriqueLevel.HARD);
        fx(() -> {
            steps(game, 4);
            game.dispose();
            return null;
        });
        assertTrue(gameArea.getChildren().isEmpty());
        assertTrue(game.getBricks().isEmpty());
    }
}
