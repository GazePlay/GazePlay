package net.gazeplay.games.cups;

import javafx.geometry.Dimension2D;
import javafx.scene.layout.Pane;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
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

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * "Gobelets Pass Pass" (Cups and Balls, name code CupsBalls; reviewed on 10/11/2026, maintainer's rules): the ball shown,
 * the exchanges two by two at the speed of the settings, one try per round, the lives, the ends, the areas of interest
 * of the ball, the variants.
 */
@ExtendWith(ApplicationExtension.class)
class CupsAndBallsTest {

    /** The games launched by a test, closed after it (18/11/2026). */
    @org.junit.jupiter.api.extension.RegisterExtension
    final net.gazeplay.games.LaunchedGames launchedGames = new net.gazeplay.games.LaunchedGames();

    private static final double STEP = 1.0 / 60;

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
        when(gameContext.getConfiguration()).thenReturn(configuration);
        when(gameContext.getTranslator()).thenReturn(translator);
        when(translator.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(configuration.getAnimationSpeedRatio()).thenReturn(1.0);
        when(configuration.getGameStartDelay()).thenReturn(0);
        when(configuration.getFixationLength()).thenReturn(1000);
        when(gameContext.getPause()).thenReturn(pause);
        when(gameContext.getGamePanelDimensionProvider().getDimension2D()).thenReturn(new Dimension2D(1920, 1080));
    }

    private static <T> T fx(final Callable<T> action) throws Exception {
        return WaitForAsyncUtils.asyncFx(action).get();
    }

    private CupsAndBalls launched(final CupsLevel level, final CupsEnd end, final double seed) throws Exception {
        return fx(() -> {
            gameArea.getChildren().clear();
            final CupsAndBalls game = new CupsAndBalls(gameContext, stats, level, end, seed);
            game.setManual();
            launchedGames.add(game).launch();
            return game;
        });
    }

    private static void steps(final CupsAndBalls game, final double seconds) throws Exception {
        fx(() -> {
            for (double t = 0; t < seconds; t += STEP) {
                game.step(STEP);
            }
            return null;
        });
    }

    private static void untilPlay(final CupsAndBalls game) throws Exception {
        for (int i = 0; i < 4000 && game.getPhase() != CupsAndBalls.Phase.PLAY; i++) {
            steps(game, STEP);
        }
        assertEquals(CupsAndBalls.Phase.PLAY, game.getPhase());
    }

    private static void choose(final CupsAndBalls game, final CupsAndBalls.Cup cup) throws Exception {
        fx(() -> {
            game.choose(cup);
            return null;
        });
        // The cups shown, then going down (point 43)
        steps(game, CupsAndBalls.REVEAL + CupsAndBalls.LIFT + 0.05);
    }

    /**
     * Tester's feedback of 23/11/2026, point 43: the cups lifted at the end of a round go down before the next one, and
     * all the cups lift together at its start, a single ball under one of them.
     */
    @Test
    void shouldLowerTheCupsThenLiftThemAllAtTheStartOfARound() throws Exception {
        final CupsAndBalls game = launched(CupsLevel.NORMAL, CupsEnd.ENDLESS, 3);
        steps(game, 0.05);
        steps(game, CupsAndBalls.LIFT + 0.1);
        assertTrue(game.getCups().stream().allMatch(CupsAndBalls.Cup::isLifted));
        steps(game, CupsAndBalls.LIFT + CupsAndBalls.HOLD + CupsAndBalls.BEFORE);
        assertEquals(CupsAndBalls.Phase.EXCHANGE, game.getPhase());
        assertTrue(game.getCups().stream().noneMatch(CupsAndBalls.Cup::isLifted));

        untilPlay(game);
        final CupsAndBalls.Cup ballCup = game.getBallCup();
        fx(() -> {
            game.choose(ballCup);
            return null;
        });
        steps(game, CupsAndBalls.REVEAL - 0.05);
        assertTrue(ballCup.isLifted());
        // Going down, still the same round
        steps(game, CupsAndBalls.LIFT * 0.7);
        assertEquals(CupsAndBalls.Phase.REVEAL, game.getPhase());
        assertFalse(ballCup.isLifted());
        steps(game, CupsAndBalls.LIFT * 0.4);
        assertEquals(CupsAndBalls.Phase.SHOW_BALL, game.getPhase());
        // The next round starts with all the cups down
        assertTrue(game.getCups().stream().noneMatch(CupsAndBalls.Cup::isLifted));
    }

    private static CupsAndBalls.Cup wrongCup(final CupsAndBalls game) {
        return game.getCups().stream().filter(cup -> cup != game.getBallCup()).findFirst().orElseThrow();
    }

    @Test
    void shouldShowTheBallThenExchangeTheCupsTwoByTwoAtTheSpeedOfTheSettings() throws Exception {
        final CupsAndBalls game = launched(CupsLevel.NORMAL, CupsEnd.ENDLESS, 3);
        steps(game, 0.05);
        assertEquals(CupsAndBalls.Phase.SHOW_BALL, game.getPhase());
        assertEquals(4, game.getCups().size());
        steps(game, CupsAndBalls.LIFT + 0.1);
        assertTrue(game.getBallCup().isLifted());
        steps(game, CupsAndBalls.LIFT + CupsAndBalls.HOLD + CupsAndBalls.BEFORE);
        assertEquals(CupsAndBalls.Phase.EXCHANGE, game.getPhase());
        // Nothing can be chosen while the cups move
        fx(() -> {
            game.choose(game.getBallCup());
            return null;
        });
        assertEquals(0, game.getFound());
        // 8 exchanges of 0.7 second, twice as fast at the speed 2
        steps(game, CupsLevel.NORMAL.getExchangeSeconds() * 2);
        assertTrue(game.getExchangesDone() >= 1 && game.getExchangesDone() <= 2);
        when(configuration.getAnimationSpeedRatio()).thenReturn(2.0);
        final int done = game.getExchangesDone();
        steps(game, CupsLevel.NORMAL.getExchangeSeconds() * 2 / 2);
        assertEquals(done + 2, game.getExchangesDone(), 1);
        untilPlay(game);
        assertEquals(8, game.getExchangesDone());
        verify(stats).incrementNumberOfGoalsToReach();
        // The cups are still on their places, one per place
        final Set<Integer> slots = new HashSet<>();
        game.getCups().forEach(cup -> slots.add(cup.getSlot()));
        assertEquals(4, slots.size());
    }

    @Test
    void shouldFollowTheBallInItsCupAndGiveItsPlacesToTheStatistics() throws Exception {
        final CupsAndBalls game = launched(CupsLevel.HARD, CupsEnd.ENDLESS, 5);
        steps(game, 0.05);
        final CupsAndBalls.Cup ballCup = game.getBallCup();
        untilPlay(game);
        assertSame(ballCup, game.getBallCup());
        // An area of interest at each place of the ball, the last one where its cup stands now
        assertFalse(game.getTargetAOIList().isEmpty());
        final double lastX = game.getTargetAOIList().get(game.getTargetAOIList().size() - 1).getXValue();
        assertEquals(ballCup.getX(), lastX, 1e-6);
        fx(() -> {
            game.dispose();
            return null;
        });
        verify(stats).setTargetAOIList(game.getTargetAOIList());
        game.getTargetAOIList().forEach(aoi -> assertTrue(aoi.getTimeEnded() >= aoi.getTimeStarted()));
    }

    /**
     * Menu Esc open (D8, maintainer's decision of 3/12/2026): it counts as the gaze leaving the cup, whose fixation does
     * not go on when the menu closes.
     */
    @Test
    void shouldLeaveTheCupWhenTheMenuOpens() throws Exception {
        final CupsAndBalls game = launched(CupsLevel.EASY, CupsEnd.ENDLESS, 7);
        steps(game, 0.05);
        untilPlay(game);
        final CupsAndBalls.Cup cup = game.getBallCup();
        fx(() -> {
            game.lookAt(cup);
            return null;
        });
        steps(game, 0.6);
        fx(() -> {
            pause.setPaused(true);
            pause.setPaused(false);
            return null;
        });
        steps(game, 0.6);
        assertEquals(CupsAndBalls.Phase.PLAY, game.getPhase(), "not lifted without being looked at again");
    }

    @Test
    void shouldChooseACupAfterAFixationOfTheLengthOfTheSettingsReadAtEachStep() throws Exception {
        final CupsAndBalls game = launched(CupsLevel.EASY, CupsEnd.ENDLESS, 7);
        steps(game, 0.05);
        untilPlay(game);
        final CupsAndBalls.Cup cup = game.getBallCup();
        fx(() -> {
            game.lookAt(cup);
            return null;
        });
        steps(game, 0.5);
        assertEquals(CupsAndBalls.Phase.PLAY, game.getPhase());
        when(configuration.getFixationLength()).thenReturn(600);
        steps(game, 0.25);
        assertEquals(CupsAndBalls.Phase.PLAY, game.getPhase());
        steps(game, 0.07);
        assertEquals(CupsAndBalls.Phase.REVEAL, game.getPhase());
        assertEquals(1, game.getFound());
        verify(stats).incrementNumberOfGoalsReached();
        verify(gameContext.getSoundManager()).add("data/cups/sounds/found.wav");
    }

    /**
     * Point 22 (23/11/2026): when the cups stop and can be chosen, the delay of the settings is asked; a cup looked at
     * while they moved is not chosen while it runs, then after the fixation counted from its end.
     */
    @Test
    void shouldWaitForTheDelayWhenTheCupsCanBeChosen() throws Exception {
        final CupsAndBalls game = launched(CupsLevel.EASY, CupsEnd.ENDLESS, 7);
        steps(game, 0.05);
        final CupsAndBalls.Cup cup = game.getBallCup();
        fx(() -> {
            game.lookAt(cup);
            return null;
        });
        when(gameContext.isSelectionBlocked()).thenReturn(true);
        untilPlay(game);
        verify(gameContext).onGameStarted();
        steps(game, 2);
        assertEquals(CupsAndBalls.Phase.PLAY, game.getPhase(), "nothing chosen during the delay");
        when(gameContext.isSelectionBlocked()).thenReturn(false);
        steps(game, 0.9);
        assertEquals(CupsAndBalls.Phase.PLAY, game.getPhase(), "the fixation counts from the end of the delay");
        steps(game, 0.15);
        assertEquals(CupsAndBalls.Phase.REVEAL, game.getPhase());
    }

    @Test
    void shouldShowTheBallAfterAWrongCupAndCostALife() throws Exception {
        final CupsAndBalls game = launched(CupsLevel.EASY, CupsEnd.ENDLESS, 9);
        steps(game, 0.05);
        untilPlay(game);
        final CupsAndBalls.Cup ballCup = game.getBallCup();
        final CupsAndBalls.Cup wrong = wrongCup(game);
        fx(() -> {
            game.choose(wrong);
            return null;
        });
        assertEquals(CupsAndBalls.LIVES - 1, game.getLives());
        verify(gameContext.getSoundManager()).add("data/cups/sounds/missed.wav");
        // The wrong cup lifts, then the right one shows the ball
        steps(game, CupsAndBalls.LIFT + 0.05);
        assertTrue(wrong.isLifted());
        steps(game, CupsAndBalls.LIFT);
        assertTrue(ballCup.isLifted());
        verify(stats, never()).incrementNumberOfGoalsReached();
        steps(game, CupsAndBalls.REVEAL);
        // Only one try: a new round
        assertEquals(CupsAndBalls.Phase.SHOW_BALL, game.getPhase());
    }

    @Test
    void shouldEndWithLostAfterThreeMistakesAndNoBravo() throws Exception {
        final CupsAndBalls game = launched(CupsLevel.EASY, CupsEnd.ENDLESS, 11);
        steps(game, 0.05);
        for (int mistake = 0; mistake < CupsAndBalls.LIVES; mistake++) {
            untilPlay(game);
            choose(game, wrongCup(game));
        }
        assertEquals(CupsAndBalls.Phase.SHOW, game.getPhase());
        steps(game, CupsAndBalls.SHOW + 0.05);
        assertFalse(game.isBravo());
        verify(gameContext, never()).playWinTransition(anyLong(), any());
        verify(gameContext).showRoundStats(any(), any());
    }

    /**
     * "Without hearts" (17/11/2026): no life lost and the game never lost, the wrong cups counted as mistakes.
     */
    @Test
    void shouldNeverLoseWithoutHearts() throws Exception {
        final CupsAndBalls game = fx(() -> {
            gameArea.getChildren().clear();
            final CupsAndBalls created = new CupsAndBalls(gameContext, stats, CupsLevel.EASY, CupsEnd.ENDLESS, 11);
            created.setWithLives(false);
            created.setManual();
            launchedGames.add(created).launch();
            return created;
        });
        steps(game, 0.05);
        for (int mistake = 0; mistake <= CupsAndBalls.LIVES; mistake++) {
            untilPlay(game);
            choose(game, wrongCup(game));
        }
        assertEquals(CupsAndBalls.LIVES, game.getLives());
        assertNotEquals(CupsAndBalls.Phase.SHOW, game.getPhase());
        assertNotEquals(CupsAndBalls.Phase.OVER, game.getPhase());
        verify(stats, times(CupsAndBalls.LIVES + 1)).incrementNumberOfMistakes();
        verify(gameContext, never()).showRoundStats(any(), any());
    }

    @Test
    void shouldEndWithBravoAfterTheBallsToFind() throws Exception {
        final CupsAndBalls game = launched(CupsLevel.EASY, CupsEnd.FOUND_3, 13);
        steps(game, 0.05);
        for (int round = 0; round < 3; round++) {
            untilPlay(game);
            choose(game, game.getBallCup());
        }
        assertEquals(CupsAndBalls.Phase.OVER, game.getPhase());
        assertTrue(game.isBravo());
        verify(gameContext).playWinTransition(anyLong(), any());
        verify(stats, times(3)).notifyNewRoundReady();
    }

    @Test
    void shouldPutTheCupsInARowInsideTheScreen() throws Exception {
        for (final CupsLevel level : CupsLevel.values()) {
            final CupsAndBalls game = launched(level, CupsEnd.ENDLESS, 1);
            steps(game, 0.05);
            final double half = game.getCupWidth() / 2;
            double right = 0;
            for (int slot = 0; slot < level.getCups(); slot++) {
                final int place = slot;
                final CupsAndBalls.Cup cup = game.getCups().stream().filter(c -> c.getSlot() == place)
                    .findFirst().orElseThrow();
                assertTrue(cup.getX() - half > right, level.name());
                right = cup.getX() + half;
            }
            assertTrue(right < 1920, level.name());
            assertTrue(game.getCupWidth() > 1080 * 0.18, level.name());
            fx(() -> {
                game.dispose();
                return null;
            });
        }
    }

    @Test
    void shouldReplayTheSameExchanges() throws Exception {
        final int[] slots = new int[2];
        for (int k = 0; k < 2; k++) {
            final CupsAndBalls game = launched(CupsLevel.HARD, CupsEnd.ENDLESS, 17);
            steps(game, 0.05);
            untilPlay(game);
            slots[k] = game.getBallCup().getSlot();
        }
        assertEquals(slots[0], slots[1]);
    }

    @Test
    void shouldGiveAllTheVariantsAndPlayTheOldOnes() {
        final Set<IGameVariant> variants = new CupsBallsGameVariantGenerator().getVariants();
        // With or without hearts with every end, without end too (17/11/2026)
        assertEquals(3 * 4 * 2, variants.size());
        final IGameVariant variant = new GroupedGameVariant(CupsBallsGameVariantGenerator.GROUP,
            CupsLevel.HARD.getKey(), CupsEnd.FOUND_10.getKey(), null, LivesVariant.WITH);
        assertTrue(variants.contains(variant));
        final IGameVariant endlessWithout = new GroupedGameVariant(CupsBallsGameVariantGenerator.GROUP,
            CupsLevel.EASY.getKey(), CupsEnd.ENDLESS.getKey(), null, LivesVariant.WITHOUT);
        assertTrue(variants.contains(endlessWithout));
        assertTrue(CupsBallsGameLauncher.withLives(
            new CupsAndBalls(gameContext, stats, CupsLevel.EASY, CupsEnd.ENDLESS, 1), variant).isWithLives());
        assertFalse(CupsBallsGameLauncher.withLives(
            new CupsAndBalls(gameContext, stats, CupsLevel.EASY, CupsEnd.ENDLESS, 1), endlessWithout).isWithLives());
        // A variant of before the hearts keeps them
        assertTrue(CupsBallsGameLauncher.withLives(
            new CupsAndBalls(gameContext, stats, CupsLevel.EASY, CupsEnd.ENDLESS, 1),
            IGameVariant.toGameVariant("IntGameVariant:5")).isWithLives());
        assertEquals(CupsLevel.HARD, CupsBallsGameLauncher.levelOf(variant));
        assertEquals(CupsEnd.FOUND_10, CupsBallsGameLauncher.endOf(variant));
        assertEquals(CupsLevel.EASY, CupsBallsGameLauncher.levelOf(IGameVariant.toGameVariant("IntGameVariant:3")));
        assertEquals(CupsLevel.HARD, CupsBallsGameLauncher.levelOf(IGameVariant.toGameVariant("IntGameVariant:5")));
        assertEquals(CupsEnd.ENDLESS, CupsBallsGameLauncher.endOf(IGameVariant.toGameVariant("IntGameVariant:5")));
    }
}
