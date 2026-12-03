package net.gazeplay.components;

import javafx.animation.Animation;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import net.gazeplay.commons.utils.games.ForegroundSoundsUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The pause of a game while its menu (Esc) is open (D8, tester's feedback of 2/12/2026; maintainer's decisions of
 * 3/12/2026): the same principle as GazePlay Eval, whose screens, sounds and videos stop and go on from where they were.
 * <p>
 * The gaze, the mouse and the keyboard are already stopped by the game screen, and the loops of the games
 * ({@code AnimationTimer}) skip their frames ({@code Stats.isConfigMenuOpen()}). This pauses the rest:
 * <ul>
 *     <li>the JavaFX animations the game declares ({@link #declare}, or started by {@link #play} and
 *     {@link #playFromStart}): those running are paused, then go on when the menu closes; one started during the pause
 *     waits for its end;</li>
 *     <li>the sounds of the game (its queue and the sounds playing), which go on from where they stopped; the background
 *     music never stops.</li>
 * </ul>
 * The animations are held weakly: a game does not have to forget them. All the methods are called on the JavaFX thread.
 */
public final class GamePause {

    private final ReadOnlyBooleanWrapper paused = new ReadOnlyBooleanWrapper(this, "paused", false);

    /**
     * The animations declared by the game, held weakly.
     */
    private final Set<Animation> declared = Collections.newSetFromMap(new WeakHashMap<>());

    /**
     * The animations paused by the pause, resumed at its end if nothing stopped them meanwhile.
     */
    private final List<Animation> pausedAnimations = new ArrayList<>();

    /**
     * The animations started during the pause, started at its end.
     */
    private final Set<Animation> waiting = new LinkedHashSet<>();

    /**
     * Declares an animation of the game: the pause stops it if it is running.
     *
     * @return the animation, e.g. to declare it where it is created
     */
    public <A extends Animation> A declare(final A animation) {
        declared.add(animation);
        return animation;
    }

    /**
     * Declares an animation and plays it ({@link Animation#play()}), or at the end of the pause if the game is paused.
     */
    public void play(final Animation animation) {
        declare(animation);
        if (isPaused()) {
            waiting.add(animation);
        } else {
            animation.play();
        }
    }

    /**
     * Declares an animation and plays it from its start ({@link Animation#playFromStart()}), or at the end of the pause if
     * the game is paused.
     */
    public void playFromStart(final Animation animation) {
        declare(animation);
        if (isPaused()) {
            animation.stop();
            waiting.add(animation);
        } else {
            animation.playFromStart();
        }
    }

    /**
     * @return whether the game is paused (its menu is open)
     */
    public boolean isPaused() {
        return paused.get();
    }

    /**
     * @return whether the game is paused, for a game which has more to stop. When it becomes true, the declared
     *   animations are still running: a game leaves there its fixations running, as if the gaze left their target
     */
    public ReadOnlyBooleanProperty pausedProperty() {
        return paused.getReadOnlyProperty();
    }

    /**
     * Pauses the game, or ends the pause (the game screen, when its menu opens or closes).
     */
    public void setPaused(final boolean pause) {
        if (pause == isPaused()) {
            return;
        }
        if (pause) {
            // The game first, through pausedProperty: the menu open counts as the gaze leaving its target (maintainer's
            // decision of 3/12/2026), so a fixation running is left by the game (from zero again, or kept until the
            // target is looked at again) and must not go on by itself when the menu closes
            paused.set(true);
            for (final Animation animation : declared) {
                if (animation.getStatus() == Animation.Status.RUNNING) {
                    animation.pause();
                    pausedAnimations.add(animation);
                }
            }
            ForegroundSoundsUtils.pauseSounds();
        } else {
            paused.set(false);
            ForegroundSoundsUtils.resumeSounds();
            for (final Animation animation : pausedAnimations) {
                // Not if the game stopped it during the pause
                if (animation.getStatus() == Animation.Status.PAUSED) {
                    animation.play();
                }
            }
            pausedAnimations.clear();
            final List<Animation> started = new ArrayList<>(waiting);
            waiting.clear();
            started.forEach(Animation::play);
        }
    }

    /**
     * Forgets everything at the end of the game (quit or restart). Left during a pause, the game does not go on: its
     * animations stay stopped and its sounds are stopped.
     */
    public void dispose() {
        pausedAnimations.clear();
        waiting.clear();
        declared.clear();
        if (isPaused()) {
            paused.set(false);
            ForegroundSoundsUtils.stopSounds();
        }
    }
}
