package net.gazeplay.games.space;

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
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.stats.Stats;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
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
 * "Space Game" (reviewed on 3/11/2026, maintainer's rules): three lives, the boss after the time or the aliens
 * destroyed (15, 30 or 50 points of life), none without end, the rocket following the mouse or the gaze, the variants.
 */
@ExtendWith(ApplicationExtension.class)
class SpaceGameTest {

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
    private final java.util.List<SpaceGame> games = new java.util.ArrayList<>();

    @org.junit.jupiter.api.AfterEach
    void tearDown() throws Exception {
        fx(() -> {
            games.forEach(SpaceGame::dispose);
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

    private SpaceGame launched(final SpaceLevel level, final SpaceEnd end) throws Exception {
        return fx(() -> {
            gameArea.getChildren().clear();
            final SpaceGame game = new SpaceGame(gameContext, stats, level, end, 5);
            games.add(game);
            game.setManual();
            game.launch();
            return game;
        });
    }

    private static void steps(final SpaceGame game, final double seconds) {
        for (double t = 0; t < seconds; t += 0.02) {
            game.step(0.02);
        }
    }

    /**
     * Menu Esc open (D8, 3/12/2026): the game lost waits for the menu to close before its statistics.
     */
    @Test
    void shouldWaitForTheMenuToCloseBeforeTheStatisticsOfAGameLost() throws Exception {
        final SpaceGame game = launched(SpaceLevel.EASY, SpaceEnd.ENDLESS);
        fx(() -> {
            for (int i = 0; i < 3; i++) {
                game.getShots().clear();
                game.getAliens().clear();
                steps(game, SpaceGame.INVINCIBLE + 0.1);
                if (i == 2) {
                    pause.setPaused(true);
                }
                game.hurt();
            }
            assertEquals(SpaceGame.Phase.OVER, game.getPhase());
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

    @Test
    void shouldLoseALifeWhenTouchedThenBlinkAndLoseAfterThreeLives() throws Exception {
        final SpaceGame game = launched(SpaceLevel.EASY, SpaceEnd.ENDLESS);
        fx(() -> {
            game.hurt();
            game.hurt();
            return null;
        });
        assertEquals(2, game.getLives(), "blinking: nothing touches it");
        fx(() -> {
            game.getShots().clear();
            game.getAliens().clear();
            steps(game, SpaceGame.INVINCIBLE + 0.1);
            game.hurt();
            return null;
        });
        assertEquals(1, game.getLives());
        fx(() -> {
            steps(game, SpaceGame.INVINCIBLE + 0.1);
            game.hurt();
            return null;
        });
        assertEquals(0, game.getLives());
        assertEquals(SpaceGame.Phase.OVER, game.getPhase());
        verify(gameContext, never()).playWinTransition(anyLong(), any());
    }

    /**
     * "Without hearts" (maintainer's choice of 17/11/2026): touched, the rocket blinks but loses nothing, and the game
     * cannot be lost; each touch is counted as a mistake.
     */
    @Test
    void shouldNeverLoseWithoutHearts() throws Exception {
        final SpaceGame game = fx(() -> {
            gameArea.getChildren().clear();
            final SpaceGame created = new SpaceGame(gameContext, stats, SpaceLevel.EASY, SpaceEnd.ENDLESS, 5);
            games.add(created);
            created.setWithLives(false);
            created.setManual();
            created.launch();
            return created;
        });
        fx(() -> {
            assertFalse(game.isWithLives());
            for (int touch = 0; touch < SpaceGame.LIVES + 1; touch++) {
                game.getShots().clear();
                game.getAliens().clear();
                steps(game, SpaceGame.INVINCIBLE + 0.1);
                game.hurt();
                assertNotEquals(SpaceGame.Phase.OVER, game.getPhase());
            }
            return null;
        });
        assertEquals(SpaceGame.LIVES, game.getLives());
        verify(stats, times(SpaceGame.LIVES + 1)).incrementNumberOfMistakes();
        verify(gameContext, never()).showRoundStats(any(), any());
        assertTrue(SpaceGameLauncher.withLives(game, new GroupedGameVariant(SpaceGameVariantGenerator.GROUP,
            SpaceLevel.EASY.getKey(), SpaceEnd.ENDLESS.getKey(), null, LivesVariant.WITH)).isWithLives());
    }

    @Test
    void shouldShootUpAndDestroyAnAlien() throws Exception {
        final SpaceGame game = launched(SpaceLevel.EASY, SpaceEnd.ENDLESS);
        fx(() -> {
            game.getAliens().clear();
            game.addAlien(game.getShipX(), game.getHeight() * 0.3);
            steps(game, 1.5);
            return null;
        });
        assertTrue(game.getDestroyed() >= 1, "the alien above the rocket is shot");
        verify(stats, atLeastOnce()).incrementNumberOfGoalsReached();
    }

    @Test
    void shouldCallTheBossAfterTheAliensThenWinWhenItIsBeaten() throws Exception {
        for (final SpaceLevel level : SpaceLevel.values()) {
            final SpaceGame game = launched(level, SpaceEnd.ALIENS_20);
            fx(() -> {
                for (int i = 0; i < 19; i++) {
                    game.destroy(game.addAlien(100, 300));
                }
                return null;
            });
            assertEquals(SpaceGame.Phase.PLAY, game.getPhase());
            assertNull(game.getBoss());
            fx(() -> {
                game.destroy(game.addAlien(100, 300));
                return null;
            });
            assertEquals(SpaceGame.Phase.BOSS, game.getPhase());
            assertTrue(game.getAliens().isEmpty(), "the other aliens go");
            final SpaceGame.Boss boss = game.getBoss();
            assertEquals(level.getBossLife(), boss.getLife());
            fx(() -> {
                // Not hit while it comes
                game.hit(boss);
                assertEquals(level.getBossLife(), boss.getLife());
                steps(game, SpaceGame.BOSS_ARRIVAL + 0.1);
                for (int i = 0; i < level.getBossLife() - 1; i++) {
                    game.hit(boss);
                }
                return null;
            });
            assertEquals(SpaceGame.Phase.BOSS, game.getPhase());
            fx(() -> {
                game.hit(boss);
                return null;
            });
            assertEquals(SpaceGame.Phase.OVER, game.getPhase());
        }
        verify(gameContext, times(3)).playWinTransition(anyLong(), any());
    }

    @Test
    void shouldCallTheBossAfterOneMinuteAndNeverWithoutEnd() throws Exception {
        final SpaceGame timed = launched(SpaceLevel.EASY, SpaceEnd.TIME_1);
        fx(() -> {
            steps(timed, 59);
            assertNull(timed.getBoss());
            // The lives do not matter here
            steps(timed, 1.5);
            return null;
        });
        assertTrue(timed.getPhase() != SpaceGame.Phase.PLAY);
        if (timed.getPhase() == SpaceGame.Phase.BOSS) {
            assertNotNull(timed.getBoss());
        }

        final SpaceGame endless = launched(SpaceLevel.EASY, SpaceEnd.ENDLESS);
        fx(() -> {
            for (int i = 0; i < 60; i++) {
                endless.destroy(endless.addAlien(100, 300));
            }
            endless.callTheBoss();
            return null;
        });
        assertNull(endless.getBoss(), "no boss without end");
        assertEquals(SpaceGame.Phase.PLAY, endless.getPhase());
    }

    @Test
    void shouldBringTheAliensOfTheLevel() throws Exception {
        for (final SpaceLevel level : SpaceLevel.values()) {
            final SpaceGame game = launched(level, SpaceEnd.ENDLESS);
            fx(() -> {
                steps(game, 10);
                return null;
            });
            assertTrue(game.getAliens().size() <= level.getAliens(), level.name());
        }
        assertEquals(15, SpaceLevel.EASY.getBossLife());
        assertEquals(30, SpaceLevel.NORMAL.getBossLife());
        assertEquals(50, SpaceLevel.HARD.getBossLife());
    }

    @Test
    void shouldFollowTheMouseAlongTheBottom() throws Exception {
        final SpaceGame game = launched(SpaceLevel.EASY, SpaceEnd.ENDLESS);
        final double y = game.getShipY();
        fx(() -> {
            final Node layer = gameArea.getChildren().get(0);
            Event.fireEvent(layer, new MouseEvent(MouseEvent.MOUSE_MOVED, 300, 100, 300, 100, MouseButton.NONE, 0,
                false, false, false, false, false, false, false, false, false, false, null));
            steps(game, 2);
            return null;
        });
        assertEquals(300, game.getShipX(), 5);
        assertEquals(y, game.getShipY(), 0.001, "it stays at the bottom");
        fx(() -> {
            game.aimAt(1100);
            steps(game, 2);
            return null;
        });
        assertEquals(1100, game.getShipX(), 5);
    }

    @Test
    void shouldGiveTheVariantsAndReadOnesOfBefore() {
        final Set<IGameVariant> variants = new SpaceGameVariantGenerator().getVariants();
        // With or without hearts (17/11/2026)
        assertEquals(SpaceLevel.values().length * SpaceEnd.values().length * 2, variants.size());
        final GroupedGameVariant variant = new GroupedGameVariant(SpaceGameVariantGenerator.GROUP,
            SpaceLevel.HARD.getKey(), SpaceEnd.TIME_3.getKey(), null, LivesVariant.WITH);
        assertTrue(variants.contains(variant));
        assertTrue(variants.contains(new GroupedGameVariant(SpaceGameVariantGenerator.GROUP,
            SpaceLevel.EASY.getKey(), SpaceEnd.ENDLESS.getKey(), null, LivesVariant.WITHOUT)));
        // The buttons of the end, without end last, on the right (rule of 17/11/2026)
        assertEquals(java.util.List.of(SpaceEnd.TIME_1, SpaceEnd.TIME_3, SpaceEnd.ALIENS_20, SpaceEnd.ALIENS_50,
            SpaceEnd.ENDLESS), java.util.List.of(SpaceEnd.values()));
        assertEquals(SpaceLevel.HARD, SpaceGameLauncher.levelOf(variant));
        assertEquals(SpaceEnd.TIME_3, SpaceGameLauncher.endOf(variant));
        assertEquals(SpaceLevel.NORMAL, SpaceGameLauncher.levelOf(new IntGameVariant(1)));
        assertEquals(SpaceEnd.ENDLESS, SpaceGameLauncher.endOf(null));
    }

    @Test
    void shouldRemoveEverythingWhenDisposed() throws Exception {
        final SpaceGame game = launched(SpaceLevel.HARD, SpaceEnd.ENDLESS);
        fx(() -> {
            steps(game, 5);
            game.dispose();
            return null;
        });
        assertTrue(gameArea.getChildren().isEmpty());
        assertTrue(game.getAliens().isEmpty());
        assertTrue(game.getShots().isEmpty());
    }
}
