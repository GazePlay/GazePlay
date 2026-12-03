package net.gazeplay.games.ladder;

import javafx.geometry.Dimension2D;
import javafx.scene.layout.Pane;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.LivesVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;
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
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * "Échelle" (reviewed on 13/11/2026): each start leads to its own picture, the delay and the fixation, the descent, the
 * watch, the aim (a wrong start, the hint), the end, the variants.
 */
@ExtendWith(ApplicationExtension.class)
class LadderTest {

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

    private Ladder launched(final LadderMode mode, final LadderLevel level, final LadderEnd end, final double seed)
        throws Exception {
        return fx(() -> {
            gameArea.getChildren().clear();
            final Ladder game = new Ladder(gameContext, stats, mode, level, end, LadderPictures.ANIMALS, seed);
            game.setManual();
            launchedGames.add(game).launch();
            game.step(0.02);
            return game;
        });
    }

    private static void steps(final Ladder game, final double seconds) {
        for (double t = 0; t < seconds; t += 0.02) {
            game.step(0.02);
        }
    }

    /**
     * Chooses a start and waits for the Biboule at the bottom.
     */
    private static void go(final Ladder game, final int start) {
        final double time = game.runTime(start);
        game.choose(game.getStarts().get(start));
        steps(game, time + 0.1);
    }

    @Test
    void shouldLeadEachStartToItsOwnPicture() throws Exception {
        for (final LadderLevel level : LadderLevel.values()) {
            for (int seed = 1; seed <= 20; seed++) {
                final Ladder game = launched(LadderMode.AIM, level, LadderEnd.ENDLESS, seed);
                fx(() -> {
                    final Set<Integer> arrivals = new HashSet<>();
                    for (int start = 0; start < level.getLines(); start++) {
                        arrivals.add(game.arrivalFrom(start));
                    }
                    assertEquals(level.getLines(), arrivals.size(), level.toString());
                    // The animals at the bottom are all different (each is twice in the default images)
                    assertEquals(level.getLines(), new HashSet<>(game.getAnimals()).size(), game.getAnimals()
                        .toString());
                    return null;
                });
            }
        }
    }

    /**
     * Menu Esc open (D8, maintainer's decision of 3/12/2026): it counts as the gaze leaving the start, whose fixation
     * does not go on when the menu closes.
     */
    @Test
    void shouldLeaveTheStartWhenTheMenuOpens() throws Exception {
        final Ladder game = launched(LadderMode.AIM, LadderLevel.EASY, LadderEnd.ENDLESS, 3);
        fx(() -> {
            final Ladder.Start start = game.getStarts().get(1);
            steps(game, 0.04);
            game.lookAt(start);
            steps(game, 0.3);
            pause.setPaused(true);
            pause.setPaused(false);
            steps(game, 0.5);
            assertEquals(Ladder.Phase.CHOOSE, game.getPhase(), "not chosen without being looked at again");
            return null;
        });
    }

    @Test
    void shouldChooseNothingDuringTheDelayThenAfterTheFixationOnly() throws Exception {
        when(configuration.getGameStartDelay()).thenReturn(1000);
        final Ladder game = launched(LadderMode.AIM, LadderLevel.EASY, LadderEnd.ENDLESS, 3);
        fx(() -> {
            final Ladder.Start start = game.getStarts().get(1);
            game.choose(start);
            assertEquals(Ladder.Phase.WAIT, game.getPhase());
            steps(game, 1.02);
            game.lookAt(start);
            steps(game, 0.3);
            game.lookAway(start);
            steps(game, 0.5);
            assertEquals(Ladder.Phase.CHOOSE, game.getPhase());
            game.lookAt(start);
            steps(game, 0.52);
            assertEquals(Ladder.Phase.RUN, game.getPhase());
            return null;
        });
    }

    @Test
    void shouldGoDownToThePictureAskedThenGiveAnotherLadder() throws Exception {
        final Ladder game = launched(LadderMode.AIM, LadderLevel.NORMAL, LadderEnd.ENDLESS, 5);
        fx(() -> {
            final int right = game.startFor(game.getTarget());
            final int other = (right + 1) % LadderLevel.NORMAL.getLines();
            game.choose(game.getStarts().get(right));
            // Nothing is chosen while the Biboule goes down
            game.choose(game.getStarts().get(other));
            steps(game, game.runTime(right) + 0.1);
            assertEquals(game.getTarget(), game.getArrival());
            assertEquals(Ladder.Phase.REWARD, game.getPhase());
            assertEquals(1, game.getGames());
            verify(stats).incrementNumberOfGoalsReached();
            verify(gameContext.getSoundManager()).add("data/goosegame/sounds/win.wav");
            steps(game, Ladder.REWARD + 0.04);
            assertEquals(Ladder.Phase.CHOOSE, game.getPhase());
            assertEquals(-1, game.getArrival());
            verify(stats, times(2)).incrementNumberOfGoalsToReach();
            return null;
        });
    }

    @Test
    void shouldCountAWrongStartThenFrameTheRightOneInTheAim() throws Exception {
        final Ladder game = launched(LadderMode.AIM, LadderLevel.HARD, LadderEnd.ENDLESS, 7);
        fx(() -> {
            final int target = game.getTarget();
            assertTrue(target >= 0);
            final int right = game.startFor(target);
            for (int attempt = 1; attempt <= 2; attempt++) {
                assertFalse(game.isHintShown());
                // Another wrong start each time: a start tried is no longer chosen (16/11/2026)
                final int wrong = (right + attempt) % LadderLevel.HARD.getLines();
                go(game, wrong);
                assertEquals(Ladder.Phase.RESULT, game.getPhase());
                assertNotEquals(target, game.getArrival());
                verify(stats, times(attempt)).incrementNumberOfMistakes();
                steps(game, Ladder.RESULT + 0.04);
                assertEquals(Ladder.Phase.CHOOSE, game.getPhase());
                assertEquals(target, game.getTarget());
            }
            assertTrue(game.isHintShown());
            go(game, right);
            assertEquals(Ladder.Phase.REWARD, game.getPhase());
            assertEquals(1, game.getGames());
            verify(gameContext.getSoundManager(), times(2)).add("data/dice/sounds/wrong.wav");
            return null;
        });
    }

    /**
     * All the hearts again at each new ladder (maintainer's rule of 3/12/2026; they were for the whole game).
     */
    @Test
    void shouldGiveAllTheHeartsBackAtEachNewLadder() throws Exception {
        final Ladder game = launched(LadderMode.AIM, LadderLevel.HARD, LadderEnd.GAMES_5, 7);
        fx(() -> {
            final int right = game.startFor(game.getTarget());
            for (int attempt = 1; attempt <= 2; attempt++) {
                go(game, (right + attempt) % LadderLevel.HARD.getLines());
                steps(game, Ladder.RESULT + 0.04);
            }
            assertEquals(Ladder.LIVES - 2, game.getLives());
            go(game, right);
            assertEquals(Ladder.Phase.REWARD, game.getPhase());
            assertEquals(Ladder.LIVES - 2, game.getLives(), "during the Bravo");
            steps(game, Ladder.REWARD + 0.04);
            assertEquals(Ladder.Phase.CHOOSE, game.getPhase());
            assertEquals(Ladder.LIVES, game.getLives());
            return null;
        });
    }

    /**
     * 3 lives (maintainer's request of 16/11/2026): a wrong start costs one and is greyed, no longer chosen until the
     * next ladder; the third loses the game ("Lost!", then the statistics); without end too since 17/11/2026.
     */
    @Test
    void shouldLoseALifeAtEachWrongStartThenTheGame() throws Exception {
        final Ladder game = launched(LadderMode.AIM, LadderLevel.HARD, LadderEnd.GAMES_5, 7);
        fx(() -> {
            assertTrue(game.hasLives());
            final int right = game.startFor(game.getTarget());
            final Ladder.Start first = game.getStarts().get((right + 1) % LadderLevel.HARD.getLines());
            go(game, first.getColumn());
            assertEquals(Ladder.LIVES - 1, game.getLives());
            steps(game, Ladder.RESULT + 0.04);
            assertTrue(first.isTried());
            // Tried: no longer chosen
            game.choose(first);
            assertEquals(Ladder.Phase.CHOOSE, game.getPhase());
            for (int attempt = 2; attempt <= 3; attempt++) {
                go(game, (right + attempt) % LadderLevel.HARD.getLines());
                assertEquals(Ladder.LIVES - attempt, game.getLives());
                steps(game, Ladder.RESULT + 0.04);
            }
            assertEquals(Ladder.Phase.LOST, game.getPhase());
            verify(gameContext, never()).showRoundStats(any(), any());
            steps(game, Ladder.LOST_SHOWN + 0.04);
            assertEquals(Ladder.Phase.OVER, game.getPhase());
            verify(gameContext).showRoundStats(stats, game);
            return null;
        });
        // Without end too (17/11/2026)
        final Ladder endless = launched(LadderMode.AIM, LadderLevel.HARD, LadderEnd.ENDLESS, 7);
        assertTrue(endless.hasLives());
        fx(() -> {
            final int right = endless.startFor(endless.getTarget());
            for (int attempt = 1; attempt <= 3; attempt++) {
                go(endless, (right + attempt) % LadderLevel.HARD.getLines());
                steps(endless, Ladder.RESULT + 0.04);
            }
            assertEquals(Ladder.Phase.LOST, endless.getPhase());
            return null;
        });
    }

    /**
     * "Without hearts": no lives, never lost, the mistakes still counted.
     */
    @Test
    void shouldNeverLoseWithoutHearts() throws Exception {
        final Ladder game = fx(() -> {
            gameArea.getChildren().clear();
            final Ladder created = new Ladder(gameContext, stats, LadderMode.AIM, LadderLevel.HARD, LadderEnd.ENDLESS,
                LadderPictures.ANIMALS, 7);
            created.setWithLives(false);
            created.setManual();
            launchedGames.add(created).launch();
            created.step(0.02);
            return created;
        });
        fx(() -> {
            assertFalse(game.hasLives());
            final int right = game.startFor(game.getTarget());
            for (int attempt = 1; attempt <= 3; attempt++) {
                go(game, (right + attempt) % LadderLevel.HARD.getLines());
                steps(game, Ladder.RESULT + 0.04);
                assertEquals(Ladder.Phase.CHOOSE, game.getPhase());
            }
            return null;
        });
        verify(stats, times(3)).incrementNumberOfMistakes();
    }

    @Test
    void shouldEndWithBravoAfterTheGamesOfTheVariant() throws Exception {
        final Ladder game = launched(LadderMode.AIM, LadderLevel.EASY, LadderEnd.GAMES_3, 9);
        fx(() -> {
            for (int i = 0; i < 3; i++) {
                go(game, game.startFor(game.getTarget()));
                steps(game, Ladder.REWARD + 0.04);
            }
            assertEquals(3, game.getGames());
            assertEquals(Ladder.Phase.OVER, game.getPhase());
            verify(gameContext).playWinTransition(anyLong(), any());
            return null;
        });
    }

    @Test
    void shouldStopAndLeaveTheGameArea() throws Exception {
        final Ladder game = launched(LadderMode.AIM, LadderLevel.NORMAL, LadderEnd.ENDLESS, 2);
        fx(() -> {
            game.dispose();
            assertTrue(gameArea.getChildren().isEmpty());
            assertTrue(game.getStarts().isEmpty());
            assertEquals(Ladder.Phase.OVER, game.getPhase());
            return null;
        });
    }

    @Test
    void shouldReadTheVariantsAndALaunchWithoutVariant() {
        final Set<IGameVariant> variants = new LadderGameVariantGenerator().getVariants();
        // One mode (the free one removed on 17/11/2026), each end with or without hearts, 2 kinds of pictures, 3 levels
        assertEquals(LadderEnd.values().length * 2 * 2 * 3, variants.size());
        assertEquals(List.of(LadderMode.AIM), List.of(LadderMode.values()));
        assertTrue(LadderGameLauncher.create(gameContext,
            new GroupedGameVariant("LadderAim", "LadderEndless", "LadderHard", null, "LadderAnimals",
                LivesVariant.WITH), stats, 1).hasLives());
        // A variant of the free mode of before: played aiming
        assertEquals(LadderMode.AIM, LadderGameLauncher.create(gameContext,
            new GroupedGameVariant("LadderWatch", "LadderEnd3", "LadderEasy", null, "LadderAnimals"), stats, 1)
            .getMode());
        assertTrue(LadderGameLauncher.create(gameContext,
            new GroupedGameVariant("LadderAim", "LadderEnd10", "LadderHard", null, "LadderAnimals",
                LivesVariant.WITH), stats, 1).hasLives());
        assertFalse(LadderGameLauncher.create(gameContext,
            new GroupedGameVariant("LadderAim", "LadderEnd10", "LadderHard", null, "LadderAnimals",
                LivesVariant.WITHOUT), stats, 1).hasLives());
        final Ladder aim = LadderGameLauncher.create(gameContext,
            new GroupedGameVariant("LadderAim", "LadderEnd10", "LadderHard", "images", "LadderMyImages"), stats, 1);
        assertEquals(LadderMode.AIM, aim.getMode());
        assertEquals(LadderEnd.GAMES_10, aim.getEnd());
        assertEquals(LadderLevel.HARD, aim.getLevel());
        assertEquals(LadderPictures.MY_IMAGES, aim.getPictures());
        final Ladder before = LadderGameLauncher.create(gameContext, null, stats, 1);
        assertEquals(LadderMode.AIM, before.getMode());
        assertEquals(LadderEnd.GAMES_3, before.getEnd());
    }
}
