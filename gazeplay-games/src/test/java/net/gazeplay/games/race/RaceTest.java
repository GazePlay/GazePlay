package net.gazeplay.games.race;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Dimension2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gamevariants.EnumGameVariant;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.stats.Stats;
import net.gazeplay.components.GamePause;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * The race of the frogs (reviewed on 30/10/2026): the lanes and the frogs, a bug caught makes the frog of the player
 * hop, the ranking at the end, the statistics.
 */
@ExtendWith(ApplicationExtension.class)
class RaceTest {

    /** The games launched by a test, closed after it (18/11/2026). */
    @org.junit.jupiter.api.extension.RegisterExtension
    final net.gazeplay.games.LaunchedGames launchedGames = new net.gazeplay.games.LaunchedGames();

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
    private final GamePause pause = new GamePause();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);
        when(gameContext.getRoot()).thenReturn(gameArea);
        when(gameContext.getChildren()).thenReturn(gameArea.getChildren());
        when(gameContext.getGamePanelDimensionProvider().getDimension2D()).thenReturn(new Dimension2D(1366, 768));
        when(gameContext.getConfiguration()).thenReturn(configuration);
        when(gameContext.getTranslator()).thenReturn(translator);
        when(gameContext.getAnimationSpeedRatioSource().getSpeedRatioProperty()).thenReturn(new SimpleDoubleProperty(1));
        when(translator.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(configuration.isBackgroundEnabled()).thenReturn(true);
        when(gameContext.getPause()).thenReturn(pause);
    }

    /**
     * The race of the test, stopped at its end: its timers (bugs, frogs, ranking) must not run into the next tests.
     */
    private Race launched;

    @AfterEach
    void stopTheRace() throws Exception {
        if (launched != null) {
            WaitForAsyncUtils.asyncFx(launched::dispose).get();
        }
        WaitForAsyncUtils.asyncFx(pause::dispose).get();
    }

    private Race launchedRace(RaceVariant variant) throws Exception {
        launched = WaitForAsyncUtils.asyncFx(() -> {
            Race race = new Race(gameContext, stats, variant, 1234);
            launchedGames.add(race).launch();
            return race;
        }).get();
        return launched;
    }

    /**
     * A new race, without the game area cleared between (the game context of the tests does not clear it), does not
     * add the game twice.
     */
    @Test
    void shouldStartANewRaceInTheSameGameArea() throws Exception {
        Race race = launchedRace(RaceVariant.EASY);

        WaitForAsyncUtils.asyncFx(() -> {
            race.dispose();
            launchedGames.add(race).launch();
        }).get();

        assertEquals(1, gameArea.getChildren().stream().filter(node -> node == race).count());
        assertEquals(Race.BUGS, race.getBugs().size());
    }

    private static MouseEvent mouseEntered() {
        return new MouseEvent(MouseEvent.MOUSE_ENTERED, 1, 1, 1, 1, MouseButton.NONE, 0, false, false, false, false,
            false, false, false, false, false, false, null);
    }

    /**
     * Four frogs on their lanes, the one of the player marked; eight bugs, each a goal to reach.
     */
    @Test
    void shouldStartARaceOfFourFrogsAndEightBugs() throws Exception {
        Race race = launchedRace(RaceVariant.EASY);

        assertEquals(Race.LANES, race.getRacers().size());
        assertEquals(1, race.getRacers().stream().filter(racer -> racer.player).count());
        assertTrue(race.getPlayer().view.getFitHeight() > race.getRacers().get(1).view.getFitHeight(),
            "the frog of the player is the largest");
        assertEquals(Race.BUGS, race.getBugs().size());
        verify(stats, times(Race.BUGS)).incrementNumberOfGoalsToReach();
        verify(stats, never()).incrementNumberOfGoalsReached();
        assertTrue(texts(race).anyMatch(text -> text.equals("RaceYou")));
        assertTrue(texts(race).anyMatch(text -> text.equals("RaceCaught 0")));
    }

    /**
     * A bug entered by the gaze or the mouse is caught once: a goal reached, and the frog of the player hops.
     */
    @Test
    void shouldCatchABugOnceAndMakeThePlayerHop() throws Exception {
        Race race = launchedRace(RaceVariant.EASY);
        Race.Bug bug = race.getBugs().get(0);

        WaitForAsyncUtils.asyncFx(() -> {
            bug.fireEvent(mouseEntered());
            bug.fireEvent(mouseEntered());
        }).get();

        assertEquals(1, race.getCaught());
        assertEquals(1, race.getPlayer().hops);
        verify(stats, times(1)).incrementNumberOfGoalsReached();
        assertTrue(texts(race).anyMatch(text -> text.equals("RaceCaught 1")));
    }

    /**
     * When the frog of the player reaches the finish, it wins: the ranking shows it first.
     */
    @Test
    void shouldShowThePlayerFirstWhenItWins() throws Exception {
        Race race = launchedRace(RaceVariant.EASY);

        WaitForAsyncUtils.asyncFx(() -> {
            for (int i = 0; i < Race.HOPS_TO_FINISH; i++) {
                race.hop(race.getPlayer());
            }
        }).get();

        assertTrue(race.isRaceOver());
        String ranking = texts(race).filter(text -> text.startsWith("RaceWon")).findFirst().orElseThrow();
        assertTrue(ranking.contains("\n1. RaceYou"), ranking);
        assertEquals(5, ranking.split("\n").length, ranking);
    }

    /**
     * When another frog arrives first, the race ends too (it used to start again without a word), and no bug can be
     * caught any more.
     */
    @Test
    void shouldEndTheRaceWhenAnotherFrogArrivesFirst() throws Exception {
        Race race = launchedRace(RaceVariant.HARD);
        Race.Racer blue = race.getRacers().get(1);

        WaitForAsyncUtils.asyncFx(() -> {
            race.hop(race.getPlayer());
            for (int i = 0; i < Race.HOPS_TO_FINISH; i++) {
                race.hop(blue);
            }
            race.getBugs().get(0).fireEvent(mouseEntered());
        }).get();

        assertTrue(race.isRaceOver());
        String ranking = texts(race).filter(text -> text.startsWith("RaceLost")).findFirst().orElseThrow();
        assertTrue(ranking.contains("\n1. RaceFrog_blue\n2. RaceYou"), ranking);
        assertEquals(0, race.getCaught());
        verify(stats, never()).incrementNumberOfGoalsReached();
    }

    /**
     * After the last race of the variant (3/12/2026), the statistics come in place of a new race; before it, a new race
     * starts.
     */
    @Test
    void shouldShowTheStatisticsAfterTheLastRace() throws Exception {
        final Race twoMore = WaitForAsyncUtils.asyncFx(() -> {
            final Race race = new Race(gameContext, stats, RaceVariant.HARD, 1234).withEnd(RaceEnd.RACES_3);
            launchedGames.add(race).launch();
            for (int i = 0; i < Race.HOPS_TO_FINISH; i++) {
                race.hop(race.getRacers().get(1));
            }
            return race;
        }).get();
        WaitForAsyncUtils.sleep(4500, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(1, twoMore.getRacesRun());
        assertFalse(twoMore.isRaceOver(), "a new race");
        verify(gameContext, never()).showRoundStats(any(), any());
        WaitForAsyncUtils.asyncFx(twoMore::dispose).get();

        final Race last = WaitForAsyncUtils.asyncFx(() -> {
            final Race race = new Race(gameContext, stats, RaceVariant.HARD, 1234).withEnd(RaceEnd.RACES_1);
            launchedGames.add(race).launch();
            for (int i = 0; i < Race.HOPS_TO_FINISH; i++) {
                race.hop(race.getRacers().get(1));
            }
            return race;
        }).get();
        WaitForAsyncUtils.sleep(4500, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        verify(gameContext).showRoundStats(stats, last);
    }

    /**
     * The other frogs are slower in the easy variant; a game saved before the variants is played in the easy one.
     */
    @Test
    void shouldMakeTheOtherFrogsSlowerInTheEasyVariant() {
        assertTrue(RaceVariant.EASY.getMinRaceSeconds() > RaceVariant.NORMAL.getMaxRaceSeconds());
        assertTrue(RaceVariant.NORMAL.getMinRaceSeconds() > RaceVariant.HARD.getMaxRaceSeconds());
        assertEquals(RaceVariant.EASY, FrogsRaceGameLauncher.variantOf(null));
        assertEquals(RaceVariant.HARD, FrogsRaceGameLauncher.variantOf(new EnumGameVariant<>(RaceVariant.HARD)));
    }

    private static MouseEvent mouseExited() {
        return new MouseEvent(MouseEvent.MOUSE_EXITED, 1, 1, 1, 1, MouseButton.NONE, 0, false, false, false, false,
            false, false, false, false, false, false, null);
    }

    /**
     * Maintainer's request of 26/11/2026: the bugs caught as soon as looked at, or after a fixation; left, a fixation
     * starts again from zero, or keeps its progress with the setting of the moving targets, offered in the menu.
     */
    @Test
    void shouldCatchABugAfterAFixation() throws Exception {
        when(configuration.getFixationLength()).thenReturn(300);
        launched = WaitForAsyncUtils.asyncFx(() -> {
            final Race race = new Race(gameContext, stats, RaceVariant.EASY, 1234).withCatch(RaceCatch.FIXATION);
            launchedGames.add(race).launch();
            return race;
        }).get();
        final Race race = launched;
        assertTrue(race.menuSettings().contains(net.gazeplay.MenuSetting.MOVING_FIXATION));
        final Race.Bug bug = race.getBugs().get(0);
        WaitForAsyncUtils.asyncFx(() -> bug.fireEvent(mouseEntered())).get();
        assertEquals(0, race.getCaught(), "not at once");
        WaitForAsyncUtils.sleep(150, java.util.concurrent.TimeUnit.MILLISECONDS);
        // Left: from zero again
        WaitForAsyncUtils.asyncFx(() -> bug.fireEvent(mouseExited())).get();
        assertEquals(0, bug.progress.get(), 1e-9);
        // Kept with the setting
        when(configuration.isMovingFixationKept()).thenReturn(true);
        WaitForAsyncUtils.asyncFx(() -> bug.fireEvent(mouseEntered())).get();
        WaitForAsyncUtils.sleep(150, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.asyncFx(() -> bug.fireEvent(mouseExited())).get();
        final double kept = WaitForAsyncUtils.asyncFx(bug.progress::get).get();
        assertTrue(kept > 0.2, "kept " + kept);
        WaitForAsyncUtils.asyncFx(() -> bug.fireEvent(mouseEntered())).get();
        WaitForAsyncUtils.sleep(400, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(1, race.getCaught());
        assertEquals(1, race.getPlayer().hops);

        assertFalse(launchedRace(RaceVariant.EASY).menuSettings().contains(net.gazeplay.MenuSetting.MOVING_FIXATION));
        // The variants: the 3 speeds, caught at once (first) or after a fixation, and the 4 ends (3/12/2026), 1 race
        // first
        final java.util.List<net.gazeplay.commons.gamevariants.IGameVariant> variants =
            new java.util.ArrayList<>(new FrogsRaceGameVariantGenerator().getVariants());
        assertEquals(24, variants.size());
        assertEquals(RaceEnd.RACES_1, FrogsRaceGameLauncher.endOf(variants.getFirst()));
        assertEquals(RaceEnd.ENDLESS, FrogsRaceGameLauncher.endOf(variants.getLast()));
        assertEquals(RaceEnd.ENDLESS, FrogsRaceGameLauncher.endOf(new EnumGameVariant<>(RaceVariant.HARD)));
        assertEquals(RaceCatch.AT_ONCE, FrogsRaceGameLauncher.catchOf(variants.getFirst()));
        assertEquals(RaceVariant.EASY, FrogsRaceGameLauncher.variantOf(variants.getFirst()));
        assertEquals(RaceCatch.FIXATION, FrogsRaceGameLauncher.catchOf(variants.getLast()));
        assertEquals(RaceVariant.HARD, FrogsRaceGameLauncher.variantOf(variants.getLast()));
        assertEquals(RaceCatch.AT_ONCE, FrogsRaceGameLauncher.catchOf(new EnumGameVariant<>(RaceVariant.HARD)));
    }

    /**
     * Tester's feedback of 2/12/2026 (D7): the flying bugs no longer go over each other. During 20 s of flight, their
     * rings never overlap (a frame of bounce allowed: less than a tenth of their radius) and they stay in the sky.
     */
    @Test
    void shouldKeepTheFlyingBugsApart() throws Exception {
        Race race = launchedRace(RaceVariant.NORMAL);
        WaitForAsyncUtils.asyncFx(() -> {
            final double radius = race.bugRadius();
            for (int frame = 0; frame < 20 * 60; frame++) {
                race.stepSky(1.0 / 60);
                for (int i = 0; i < race.getBugs().size(); i++) {
                    final Race.Bug a = race.getBugs().get(i);
                    assertTrue(race.centerY(a) >= 768 * 0.1 + radius - 1e-6
                        && race.centerY(a) <= 768 * 0.46 - radius + 1e-6, "in the sky");
                    for (int j = i + 1; j < race.getBugs().size(); j++) {
                        final Race.Bug b = race.getBugs().get(j);
                        final double distance = Math.hypot(race.centerX(a) - race.centerX(b),
                            race.centerY(a) - race.centerY(b));
                        assertTrue(distance > 2 * radius - radius * 0.1,
                            "frame " + frame + ": bugs " + i + " and " + j + " at " + distance);
                    }
                }
            }
            return null;
        }).get();
    }

    /**
     * Two bugs flying at each other bounce back.
     */
    @Test
    void shouldMakeTwoBugsBounce() throws Exception {
        Race race = launchedRace(RaceVariant.NORMAL);
        WaitForAsyncUtils.asyncFx(() -> {
            final Race.Bug a = race.getBugs().get(0);
            final Race.Bug b = race.getBugs().get(1);
            // The others far away, out of the way
            for (final Race.Bug other : race.getBugs().subList(2, race.getBugs().size())) {
                other.caught = true;
            }
            final double radius = race.bugRadius();
            final double y = 768 * 0.28;
            a.setLayoutX(500 - radius * 1.05 - race.centerX(a) + a.getLayoutX());
            a.setLayoutY(y - race.centerY(a) + a.getLayoutY());
            b.setLayoutX(500 + radius * 1.05 - race.centerX(b) + b.getLayoutX());
            b.setLayoutY(y - race.centerY(b) + b.getLayoutY());
            a.vx = 100;
            a.vy = 0;
            b.vx = -100;
            b.vy = 0;
            a.headingLeft = 10;
            b.headingLeft = 10;
            for (int frame = 0; frame < 30; frame++) {
                race.stepSky(1.0 / 60);
            }
            assertTrue(a.vx < 0 && b.vx > 0, "back the way they came");
            assertTrue(race.centerX(b) - race.centerX(a) >= 2 * radius - 1e-6);
            return null;
        }).get();
    }

    /**
     * Menu Esc open (D8, 3/12/2026): the bugs stop flying, the other frogs wait, and the menu counts as the gaze leaving
     * the bug looked at: its fixation starts again from zero and does not go on by itself when the menu closes.
     */
    @Test
    void shouldStopTheRaceWhileTheMenuIsOpen() throws Exception {
        when(configuration.getFixationLength()).thenReturn(300);
        launched = WaitForAsyncUtils.asyncFx(() -> {
            final Race race = new Race(gameContext, stats, RaceVariant.HARD, 1234).withCatch(RaceCatch.FIXATION);
            launchedGames.add(race).launch();
            return race;
        }).get();
        final Race race = launched;
        final Race.Bug looked = race.getBugs().get(0);
        final Race.Bug flying = race.getBugs().get(1);
        WaitForAsyncUtils.asyncFx(() -> looked.fireEvent(mouseEntered())).get();
        WaitForAsyncUtils.sleep(100, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.asyncFx(() -> pause.setPaused(true)).get();
        final double x = WaitForAsyncUtils.asyncFx(() -> race.centerX(flying)).get();
        final double y = WaitForAsyncUtils.asyncFx(() -> race.centerY(flying)).get();
        final int hops = WaitForAsyncUtils.asyncFx(() -> race.getRacers().get(1).hops).get();

        // Longer than the fixation and than the interval between two hops of the hard variant
        WaitForAsyncUtils.sleep(2000, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(0, race.getCaught(), "the bug looked at is not caught during the pause");
        assertEquals(0, looked.progress.get(), 1e-9, "the fixation is left");
        assertEquals(x, race.centerX(flying), 1e-9, "the bugs stop flying");
        assertEquals(y, race.centerY(flying), 1e-9);
        assertEquals(hops, race.getRacers().get(1).hops, "the other frogs wait");

        WaitForAsyncUtils.asyncFx(() -> pause.setPaused(false)).get();
        WaitForAsyncUtils.sleep(400, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(0, race.getCaught(), "the fixation does not go on by itself");
        assertNull(looked.fixation);
    }

    /**
     * With the setting of the moving targets, the menu Esc keeps the progress of the fixation running, which goes on
     * only when the bug is looked at again (maintainer's decision of 3/12/2026).
     */
    @Test
    void shouldKeepTheProgressOfAFixationLeftByTheMenuWithTheSetting() throws Exception {
        when(configuration.getFixationLength()).thenReturn(300);
        when(configuration.isMovingFixationKept()).thenReturn(true);
        launched = WaitForAsyncUtils.asyncFx(() -> {
            final Race race = new Race(gameContext, stats, RaceVariant.EASY, 1234).withCatch(RaceCatch.FIXATION);
            launchedGames.add(race).launch();
            return race;
        }).get();
        final Race race = launched;
        final Race.Bug looked = race.getBugs().get(0);
        WaitForAsyncUtils.asyncFx(() -> looked.fireEvent(mouseEntered())).get();
        WaitForAsyncUtils.sleep(150, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.asyncFx(() -> pause.setPaused(true)).get();
        final double kept = WaitForAsyncUtils.asyncFx(looked.progress::get).get();
        assertTrue(kept > 0.2, "kept " + kept);

        WaitForAsyncUtils.asyncFx(() -> pause.setPaused(false)).get();
        WaitForAsyncUtils.sleep(400, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(0, race.getCaught(), "not caught without looking at it again");
        assertEquals(kept, looked.progress.get(), 1e-9);

        WaitForAsyncUtils.asyncFx(() -> looked.fireEvent(mouseEntered())).get();
        WaitForAsyncUtils.sleep(400, java.util.concurrent.TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(1, race.getCaught());
    }

    /**
     * At the end of the game, the bugs no longer listen to the gaze and nothing is left.
     */
    @Test
    void shouldReleaseTheBugsWhenDisposed() throws Exception {
        Race race = launchedRace(RaceVariant.NORMAL);

        WaitForAsyncUtils.asyncFx(race::dispose).get();

        verify(gameContext.getGazeDeviceManager(), times(Race.BUGS)).removeEventFilter(any(Node.class));
        assertTrue(race.getBugs().isEmpty());
        assertTrue(race.getChildrenUnmodifiable().isEmpty());
    }

    private static Stream<String> texts(Race race) {
        return race.getChildrenUnmodifiable().stream().filter(Group.class::isInstance)
            .flatMap(group -> ((Group) group).getChildren().stream())
            .filter(Text.class::isInstance).map(node -> ((Text) node).getText());
    }
}
