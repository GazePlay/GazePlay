package net.gazeplay.commons.soundsmanager;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.utils.games.ForegroundSoundsUtils;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Plays the sounds requested by a game one after the other: a background thread asks every 10 ms to play the next sound
 * of the queue on the JavaFX thread.
 */
@Slf4j
public class SoundManager {
    @Getter
    private ExecutorService executorService;

    @Getter
    private SoundPlayerRunnable soundPlayerRunnable;

    @Getter
    private Queue<String> listOfMusicToPlay = new LinkedList<>();

    /**
     * Starts the background thread.
     */
    public void init() {
        soundPlayerRunnable = new SoundPlayerRunnable(this);
        executorService = Executors.newSingleThreadExecutor();
        executorService.submit(soundPlayerRunnable);
    }

    /**
     * Stops the background thread.
     */
    public void destroy() {
        soundPlayerRunnable.setStopRequested(true);
        if (executorService != null) {
            executorService.shutdown();
        }
    }

    /**
     * Plays the next sound of the queue, if any; nothing while the sounds are paused (menu Esc of a game, D8): the queue
     * waits. On the JavaFX thread.
     */
    public void playRequestedSounds() {
        if (!listOfMusicToPlay.isEmpty() && !ForegroundSoundsUtils.isPaused()) {
            String nextToPlay = listOfMusicToPlay.poll();
            try {
                ForegroundSoundsUtils.playSound(nextToPlay);
            } catch (Exception e) {
                log.info("Sound {} can't be played", listOfMusicToPlay);
            }
        }
    }

    /**
     * Empties the queue.
     */
    public void clear() {
        listOfMusicToPlay.clear();
    }

    /**
     * Adds a sound to the queue.
     *
     * @param resource path of the sound (resource of the classpath or file)
     */
    public void add(String resource) {
        listOfMusicToPlay.add(resource);
    }

    /**
     * Plays a sound instead of the one playing (stopped) and of those waiting (forgotten), so that two sounds never
     * play together (2/11/2026, first for SoundsOfLife). On the JavaFX thread.
     *
     * @param resource path of the sound (resource of the classpath or file)
     */
    public void replace(String resource) {
        listOfMusicToPlay.clear();
        ForegroundSoundsUtils.stopSound();
        listOfMusicToPlay.add(resource);
    }
}
