package net.gazeplay.commons.soundsmanager;

import javafx.application.Platform;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * Background thread of a {@link SoundManager}: until it is asked to stop, it asks the JavaFX thread every 10 ms to play
 * the next sound of the queue.
 */
@Slf4j
public class SoundPlayerRunnable implements Runnable {

    private final SoundManager soundManager;

    @Setter
    private transient boolean stopRequested = false;

    /**
     * @param soundManager the manager whose queue of sounds is played, one after another
     */
    public SoundPlayerRunnable(final SoundManager soundManager) {
        this.soundManager = soundManager;
    }

    @Override
    public void run() {
        while (!stopRequested) {
            try {
                poll();
            } catch (final RuntimeException e) {
                log.warn("Exception while polling a sound request", e);
            }

            try {
                Thread.sleep(10);
            } catch (InterruptedException | RuntimeException e) {
                log.warn("Exception while sleeping until next poll", e);
            }
        }
    }

    /**
     * Plays the sounds requested since the last poll, on the JavaFX thread.
     */
    private void poll() {
        Platform.runLater(soundManager::playRequestedSounds);
    }

}
