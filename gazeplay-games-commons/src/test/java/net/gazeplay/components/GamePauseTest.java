package net.gazeplay.components;

import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import net.gazeplay.commons.utils.games.ForegroundSoundsUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The pause of a game while its menu (Esc) is open (D8, 3/12/2026): the declared animations running stop and go on from
 * where they were, those started meanwhile wait, those stopped meanwhile stay stopped; the sounds are paused with it.
 */
@ExtendWith(ApplicationExtension.class)
class GamePauseTest {

    @AfterEach
    void endThePauseOfTheSounds() throws Exception {
        WaitForAsyncUtils.asyncFx(ForegroundSoundsUtils::resumeSounds).get();
    }

    @Test
    void shouldPauseTheRunningAnimationsAndResumeThem() throws Exception {
        WaitForAsyncUtils.asyncFx(() -> {
            final GamePause pause = new GamePause();
            final PauseTransition running = pause.declare(new PauseTransition(Duration.minutes(1)));
            final PauseTransition stopped = pause.declare(new PauseTransition(Duration.minutes(1)));
            running.play();

            pause.setPaused(true);
            assertTrue(pause.isPaused());
            assertTrue(ForegroundSoundsUtils.isPaused(), "the sounds are paused with the game");
            assertEquals(Animation.Status.PAUSED, running.getStatus());
            assertEquals(Animation.Status.STOPPED, stopped.getStatus(), "an animation not running is not started");

            pause.setPaused(false);
            assertFalse(pause.isPaused());
            assertFalse(ForegroundSoundsUtils.isPaused());
            assertEquals(Animation.Status.RUNNING, running.getStatus());
            assertEquals(Animation.Status.STOPPED, stopped.getStatus());
            running.stop();
            return null;
        }).get();
    }

    /**
     * The game is told first, while its animations still run: a fixation it leaves (paused, kept for when its target is
     * looked at again) is not resumed when the menu closes.
     */
    @Test
    void shouldLetTheGameLeaveItsFixationsBeforeThePause() throws Exception {
        WaitForAsyncUtils.asyncFx(() -> {
            final GamePause pause = new GamePause();
            final PauseTransition fixation = new PauseTransition(Duration.minutes(1));
            pause.play(fixation);
            final AtomicBoolean runningWhenTold = new AtomicBoolean();
            pause.pausedProperty().addListener((observable, before, open) -> {
                if (open) {
                    runningWhenTold.set(fixation.getStatus() == Animation.Status.RUNNING);
                    fixation.pause();
                }
            });
            pause.setPaused(true);
            pause.setPaused(false);
            assertTrue(runningWhenTold.get());
            assertEquals(Animation.Status.PAUSED, fixation.getStatus(), "left by the game, not resumed");
            fixation.stop();
            return null;
        }).get();
    }

    @Test
    void shouldStartAtTheEndOfThePauseAnAnimationStartedDuringIt() throws Exception {
        WaitForAsyncUtils.asyncFx(() -> {
            final GamePause pause = new GamePause();
            final PauseTransition later = new PauseTransition(Duration.minutes(1));
            final PauseTransition fromStart = new PauseTransition(Duration.minutes(1));
            pause.setPaused(true);
            pause.play(later);
            pause.playFromStart(fromStart);
            assertEquals(Animation.Status.STOPPED, later.getStatus());
            assertEquals(Animation.Status.STOPPED, fromStart.getStatus());

            pause.setPaused(false);
            assertEquals(Animation.Status.RUNNING, later.getStatus());
            assertEquals(Animation.Status.RUNNING, fromStart.getStatus());

            // Not paused: played at once, and declared
            final PauseTransition now = new PauseTransition(Duration.minutes(1));
            pause.play(now);
            assertEquals(Animation.Status.RUNNING, now.getStatus());
            pause.setPaused(true);
            assertEquals(Animation.Status.PAUSED, now.getStatus());
            pause.setPaused(false);
            later.stop();
            fromStart.stop();
            now.stop();
            return null;
        }).get();
    }

    @Test
    void shouldNotResumeAnAnimationStoppedByTheGameDuringThePause() throws Exception {
        WaitForAsyncUtils.asyncFx(() -> {
            final GamePause pause = new GamePause();
            final AtomicBoolean finished = new AtomicBoolean();
            final PauseTransition animation = new PauseTransition(Duration.minutes(1));
            animation.setOnFinished(e -> finished.set(true));
            pause.play(animation);
            pause.setPaused(true);
            animation.stop();
            pause.setPaused(false);
            assertEquals(Animation.Status.STOPPED, animation.getStatus());
            assertFalse(finished.get());
            return null;
        }).get();
    }

    @Test
    void shouldLeaveEverythingStoppedWhenTheGameEndsDuringThePause() throws Exception {
        WaitForAsyncUtils.asyncFx(() -> {
            final GamePause pause = new GamePause();
            final PauseTransition animation = new PauseTransition(Duration.minutes(1));
            pause.play(animation);
            pause.setPaused(true);

            pause.dispose();
            assertFalse(pause.isPaused());
            assertFalse(ForegroundSoundsUtils.isPaused(), "the sounds of the next game play");
            assertEquals(Animation.Status.PAUSED, animation.getStatus(), "the game left does not go on");
            // A menu closed afterwards changes nothing
            pause.setPaused(false);
            assertEquals(Animation.Status.PAUSED, animation.getStatus());
            animation.stop();
            return null;
        }).get();
    }
}
