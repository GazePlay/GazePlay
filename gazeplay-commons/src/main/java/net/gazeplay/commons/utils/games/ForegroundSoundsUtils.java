package net.gazeplay.commons.utils.games;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;

import java.io.File;
import java.net.URL;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Plays the sound effects of the games, at the volume of the effects set in the settings (and following its changes).
 */
@Slf4j
public class ForegroundSoundsUtils {

    /**
     * Private lock: synchronizing on the class itself exposed the lock to any other code.
     */
    private static final Object LOCK = new Object();

    private static MediaPlayer lastSoundPlayer;

    /**
     * The sounds started and not yet ended, stopped or failed: those that a pause stops (D8, 3/12/2026).
     */
    private static final Set<MediaPlayer> PLAYING = new LinkedHashSet<>();

    /**
     * Whether the sounds are paused (menu Esc of a game open, D8): a sound asked meanwhile waits for the end of the pause.
     */
    private static boolean paused;

    /**
     * Pauses the sounds playing, which go on from where they stopped at {@link #resumeSounds()} (menu Esc of a game, D8,
     * maintainer's decision of 3/12/2026). The background music is not one of them: it never stops.
     */
    public static void pauseSounds() {
        synchronized (LOCK) {
            paused = true;
            PLAYING.forEach(MediaPlayer::pause);
        }
    }

    /**
     * Goes on with the sounds paused by {@link #pauseSounds()}, and starts those asked meanwhile.
     */
    public static void resumeSounds() {
        synchronized (LOCK) {
            paused = false;
            PLAYING.forEach(MediaPlayer::play);
        }
    }

    /**
     * Stops all the sounds started and not yet ended, paused included, and ends the pause: the end of a game left during
     * a pause, whose sounds must not go on.
     */
    public static void stopSounds() {
        synchronized (LOCK) {
            paused = false;
            for (final MediaPlayer player : List.copyOf(PLAYING)) {
                player.stop();
            }
            PLAYING.clear();
        }
    }

    /**
     * @return whether the sounds are paused
     */
    public static boolean isPaused() {
        synchronized (LOCK) {
            return paused;
        }
    }

    /**
     * Plays a sound, without stopping the previous one.
     *
     * @param resource path of the sound: a resource of the classpath, or else a file
     */
    public static void playSound(String resource) {
        synchronized (LOCK) {
            playSoundLocked(resource);
        }
    }

    /**
     * Plays a sound of the resources, or of a file when the resources have none, following the volume of the sounds of
     * the settings; called with the lock of {@link #playSound} held.
     */
    private static void playSoundLocked(String resource) {
        log.debug("Try to play " + resource);
        URL url = ClassLoader.getSystemResource(resource);
        String path;
        if (url == null) {
            final File file = new File(resource);
            log.debug("using file");
            if (!file.exists()) {
                log.warn("file doesn't exist : {}", resource);
            }
            path = file.toURI().toString();
        } else {
            log.debug("using url");
            path = url.toString();
        }
        final Configuration configuration = ActiveConfigurationContext.getInstance();
        Media media = new Media(path);
        MediaPlayer soundPlayer = new MediaPlayer(media);
        soundPlayer.setVolume(configuration.getEffectsVolumeProperty().getValue());
        soundPlayer.volumeProperty().bindBidirectional(configuration.getEffectsVolumeProperty());
        final Runnable ended = () -> forget(soundPlayer);
        soundPlayer.setOnEndOfMedia(ended);
        soundPlayer.setOnStopped(ended);
        soundPlayer.setOnError(ended);
        PLAYING.add(soundPlayer);
        if (!paused) {
            soundPlayer.play();
        }
        lastSoundPlayer = soundPlayer;
    }

    /**
     * Forgets a sound which ended, was stopped or failed: a pause no longer concerns it.
     */
    private static void forget(final MediaPlayer soundPlayer) {
        synchronized (LOCK) {
            PLAYING.remove(soundPlayer);
        }
    }

    /**
     * Stops the last sound played.
     */
    public static void stopSound() {
        synchronized (LOCK) {
            MediaPlayer activeSoundPlayer = lastSoundPlayer;
            if (activeSoundPlayer != null) {
                activeSoundPlayer.stop();
            }
        }
    }

}
