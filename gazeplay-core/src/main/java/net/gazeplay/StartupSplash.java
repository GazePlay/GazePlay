package net.gazeplay;

import javafx.animation.PauseTransition;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.ui.scenes.loading.SplashView;

import java.awt.Rectangle;
import java.awt.SplashScreen;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * The loading screen shown while GazePlay Learning starts (point A11 of the review of 30/11/2026: the application took
 * time to show and nothing said that it was starting). Java shows it first, before any code of GazePlay, from the option
 * {@code -splash:} of the shortcuts of the installer, of the launch scripts and of the shortcuts of the games (image made
 * by {@code outils/ressources/make_splash.py}); the JVM of a game started from the menu has none (the menu shows its own
 * loading screen, {@code LoadingContext}).
 * <p>
 * The image of Java is still: an animated one was jerky while the application loads (maintainer's feedback of
 * 30/11/2026). As soon as JavaFX runs, the same screen drawn by JavaFX ({@link SplashView}) takes its place, at the same
 * place, and animates it from that moment: the Biboule starts jumping from dot to dot. It stays until {@link #MINIMUM}
 * after the start of the JVM (maintainer's decision), then the first window is shown and it is closed.
 */
@Slf4j
public final class StartupSplash {

    /**
     * The shortest time the loading screen is shown, from the start of the JVM.
     */
    static final java.time.Duration MINIMUM = java.time.Duration.ofSeconds(5);

    /**
     * The windows to show at the end of the loading screen (several pages may ask, e.g. the choice of the mode).
     */
    private static final List<Runnable> PENDING = new ArrayList<>();

    private static Stage window;

    /**
     * Time left to JavaFX to draw its window before the image of Java under it is closed.
     */
    private static final long CLOSE_DELAY_MILLIS = 250;

    private StartupSplash() {
    }

    /**
     * Shows the first window: at once without loading screen (or once it is over), else when the loading screen has
     * been shown {@link #MINIMUM}, closing it just after. To be called on the JavaFX thread.
     */
    public static void whenReady(final Runnable showWindow) {
        if (window != null) {
            PENDING.add(showWindow);
            return;
        }
        final SplashScreen splash = splash();
        if (splash == null) {
            showWindow.run();
            return;
        }
        final Instant start = processStart();
        final long remaining = remainingMillis(start, Instant.now());
        if (remaining <= 0) {
            showWindow.run();
            close(splash);
            return;
        }
        log.info("Loading screen kept {} ms more", remaining);
        PENDING.add(showWindow);
        window = openWindow(splash);
        final PauseTransition wait = new PauseTransition(Duration.millis(remaining));
        wait.setOnFinished(event -> finish(splash));
        wait.play();
    }

    /**
     * Shows the waiting windows, then closes the loading screen.
     */
    private static void finish(final SplashScreen splash) {
        final List<Runnable> windows = new ArrayList<>(PENDING);
        PENDING.clear();
        windows.forEach(Runnable::run);
        close(splash);
        if (window != null) {
            if (window.getScene().getRoot() instanceof SplashView view) {
                view.stop();
            }
            window.hide();
            window = null;
        }
    }

    /**
     * @return the loading screen drawn by JavaFX over the image of Java, which is closed once it is drawn; null if it
     *   cannot be shown (the image of Java then stays until the end)
     */
    private static Stage openWindow(final SplashScreen splash) {
        try {
            final Rectangle bounds = splash.getBounds();
            final SplashView view = new SplashView();
            final Stage stage = new Stage(StageStyle.UNDECORATED);
            stage.setTitle("GazePlay Learning");
            stage.getIcons().add(new Image("data/common/images/gazeplayicon.png"));
            // The background of the image from the first frame: no white flash before the screen is drawn
            stage.setScene(new Scene(view, SplashView.WIDTH, SplashView.HEIGHT, SplashView.BACKGROUND));
            stage.setX(bounds.getX() + (bounds.getWidth() - SplashView.WIDTH) / 2);
            stage.setY(bounds.getY() + (bounds.getHeight() - SplashView.HEIGHT) / 2);
            stage.setAlwaysOnTop(true);
            // The image of Java is the first moment of the animation (still): the Biboule starts jumping now
            final long shown = System.nanoTime();
            view.start(() -> (System.nanoTime() - shown) / 1e9);
            // The image of Java is closed once the window is drawn (a few frames), not before: no flash between them
            stage.setOnShown(event -> {
                final PauseTransition drawn = new PauseTransition(Duration.millis(CLOSE_DELAY_MILLIS));
                drawn.setOnFinished(done -> close(splash));
                drawn.play();
            });
            stage.show();
            return stage;
        } catch (RuntimeException e) {
            log.warn("Cannot show the loading screen with JavaFX: the one of Java stays", e);
            return null;
        }
    }

    private static void close(final SplashScreen splash) {
        try {
            if (splash.isVisible()) {
                splash.close();
            }
        } catch (IllegalStateException e) {
            // Already closed
        }
    }

    /**
     * @return the time the loading screen must still be shown, at least 0
     */
    static long remainingMillis(final Instant start, final Instant now) {
        if (start == null) {
            return 0;
        }
        return Math.max(0, MINIMUM.toMillis() - java.time.Duration.between(start, now).toMillis());
    }

    /**
     * @return the start of this JVM, null if the system does not give it
     */
    private static Instant processStart() {
        return ProcessHandle.current().info().startInstant().orElse(null);
    }

    /**
     * @return the loading screen of Java, null when there is none (no option -splash, or no display: the tests)
     */
    private static SplashScreen splash() {
        try {
            final SplashScreen splash = SplashScreen.getSplashScreen();
            return splash != null && splash.isVisible() ? splash : null;
        } catch (UnsupportedOperationException | IllegalStateException e) {
            // HeadlessException (no display) is an UnsupportedOperationException
            return null;
        }
    }
}
