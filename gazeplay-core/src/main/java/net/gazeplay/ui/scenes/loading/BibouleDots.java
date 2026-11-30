package net.gazeplay.ui.scenes.loading;

import javafx.animation.AnimationTimer;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.function.DoubleSupplier;

/**
 * The animation of the loading screens (point A11 of the review of 30/11/2026): the Biboule of the "Bravo" screen
 * jumping from one dot to the next, each dot lighting up when it lands on it, 2.4 s per cycle. The same keyframes as the
 * loading screen of Java ({@code outils/ressources/make_splash.py}): eased moves, eased-out lights. Shown on the loading
 * screen of a game ({@link LoadingContext}) and on the one of the start ({@code StartupSplash}), at their own scale.
 */
public class BibouleDots extends Pane {

    static final String BIBOULE = "data/common/images/bravo-1.png";

    /**
     * Red, yellow and green of the logo.
     */
    static final Color[] DOT_COLORS = {Color.web("#E8364F"), Color.web("#F2B705"), Color.web("#1E9E4A")};

    /**
     * Seconds of a cycle: three jumps, one per dot.
     */
    public static final double CYCLE = 2.4;

    private final double dotStep;

    private final double dotRadius;

    private final double jump;

    private final double bibouleWidth;

    private final double width;

    private final double height;

    private final Circle[] dots = new Circle[DOT_COLORS.length];

    private final ImageView biboule;

    private AnimationTimer timer;

    /**
     * @param scale 1 for the size of the loading screen of Java (640 x 400)
     */
    public BibouleDots(final double scale) {
        dotStep = 64 * scale;
        dotRadius = 10 * scale;
        jump = 44 * scale;
        bibouleWidth = 70 * scale;
        width = 2 * dotStep + bibouleWidth + 30 * scale;
        height = 130 * scale;
        setMinSize(width, height);
        setPrefSize(width, height);
        setMaxSize(width, height);
        for (int i = 0; i < dots.length; i++) {
            dots[i] = new Circle(dotRadius, DOT_COLORS[i]);
            dots[i].setCenterX(width / 2 + (i - 1) * dotStep);
            dots[i].setCenterY(height - dotRadius * 1.2);
            getChildren().add(dots[i]);
        }
        biboule = new ImageView(new Image(BIBOULE));
        biboule.setPreserveRatio(true);
        biboule.setFitWidth(bibouleWidth);
        getChildren().add(biboule);
        animate(0);
    }

    /**
     * Starts the animation.
     *
     * @param clock the time of the animation, in seconds (e.g. since the start of the JVM, to follow the image of Java)
     */
    public void start(final DoubleSupplier clock) {
        stop();
        timer = new AnimationTimer() {
            @Override
            public void handle(final long now) {
                animate(clock.getAsDouble());
            }
        };
        timer.start();
    }

    /**
     * Starts the animation from its beginning.
     */
    public void start() {
        final long start = System.nanoTime();
        start(() -> (System.nanoTime() - start) / 1e9);
    }

    /**
     * Stops the animation.
     */
    public void stop() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
    }

    /**
     * Places the Biboule and lights the dots at a time of the animation, in seconds.
     */
    void animate(final double time) {
        for (int i = 0; i < dots.length; i++) {
            final double phase = (((time - i * CYCLE / 3) % CYCLE) + CYCLE) % CYCLE / CYCLE;
            dots[i].setScaleX(glow(phase, 1.15, 0.75));
            dots[i].setScaleY(glow(phase, 1.15, 0.75));
            dots[i].setOpacity(glow(phase, 1.0, 0.4));
        }
        final double t = (time % CYCLE) / CYCLE;
        final double x = between(t, new double[]{0, 1.0 / 3, 2.0 / 3, 1}, new double[]{-1, 0, 1, -1}) * dotStep;
        final double hop = (time % (CYCLE / 3)) / (CYCLE / 3);
        final double[] hopTimes = {0, 0.1, 0.5, 0.9, 1};
        final double y = between(hop, hopTimes, new double[]{0, 0, -jump, 0, 0});
        final double squash = between(hop, hopTimes, new double[]{0.9, 1, 1.04, 1, 0.9});
        final double bibouleHeight = biboule.getBoundsInLocal().getHeight();
        final double feet = height - dotRadius * 2.4 - 0.4 * dotRadius;
        biboule.setLayoutX(width / 2 + x - bibouleWidth / 2);
        biboule.setLayoutY(feet - bibouleHeight + y);
        biboule.setScaleY(squash);
        // The scale is around the center: the feet stay on the dot
        biboule.setTranslateY(bibouleHeight * (1 - squash) / 2);
    }

    /**
     * @return a value going from {@code on} to {@code off} in the first quarter of the phase (ease out), then staying
     */
    private static double glow(final double phase, final double on, final double off) {
        if (phase >= 0.25) {
            return off;
        }
        final double k = 1 - Math.pow(1 - phase / 0.25, 2);
        return on + (off - on) * k;
    }

    /**
     * @return the value at a time between keyframes, eased in and out between two of them
     */
    static double between(final double time, final double[] times, final double[] values) {
        for (int i = 0; i < times.length - 1; i++) {
            if (time >= times[i] && time <= times[i + 1]) {
                final double span = times[i + 1] - times[i];
                final double k = span == 0 ? 0 : 0.5 - 0.5 * Math.cos(Math.PI * (time - times[i]) / span);
                return values[i] + (values[i + 1] - values[i]) * k;
            }
        }
        return values[values.length - 1];
    }
}
