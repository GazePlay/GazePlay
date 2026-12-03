package net.gazeplay.commons.utils;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Dimension2D;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.utils.games.ForegroundSoundsUtils;
import net.gazeplay.components.GamePause;
import net.gazeplay.ui.scenes.ingame.GameContext;

import java.util.List;

/**
 * The win animation ("bravo"): an image that grows and shrinks three times over the game, with a reward sound when it
 * is enabled in the settings.
 * <p>
 * Since 27/11/2026 (maintainer's request, point 88): the Biboule is two pictures shown in turn, 2 seconds each (a wink
 * with the mouth open, then both eyes open), drawn smooth and twice as large by outils/ressources/make_bravo_images.py,
 * instead of the GIF of 891 x 627 whose edges were jagged and shades grainy.
 * <p>
 * Created by schwab on 30/10/2016.
 */
@Slf4j
public class Bravo extends Rectangle {

    private static final int soundClipDuration = 6000;

    private static final int zoomInAndOutCyclesCount = 3;

    private static final int animationDelayDuration = 500;

    private static final int zoomInDuration = (soundClipDuration - animationDelayDuration) / (zoomInAndOutCyclesCount);

    private static final int fadeInDuration = zoomInDuration / 2;

    private static final int delayBeforeNextRoundDuration = 1000;

    /**
     * initially, the image will take this ratio of the scene height double between 0 and 1
     */
    private static final double pictureInitialHeightToSceneHeightRatio = 1d / 3d;

    /**
     * when fully scaled, the image will take this ratio of the scene height double between 0 and 1
     */
    private static final double pictureFinalHeightToSceneHeightRatio = 0.95d;

    private static final List<String> defaultPictureResourceLocations = List.of("data/common/images/bravo-1.png",
        "data/common/images/bravo-2.png");

    /**
     * How long each picture is shown, when there are several.
     */
    static final Duration FRAME_DURATION = Duration.seconds(2);

    private static final String defaultSoundResourceLocation = "data/common/sounds/applause.mp3";

    private final List<String> pictureResourceLocations;

    /**
     * The pictures of the animation, loaded at its start, and the one shown.
     */
    private List<Image> pictures = List.of();
    private int shownPicture;
    private final Timeline pictureSwitcher = new Timeline();

    private final String soundResource;

    private final boolean enableRewardSound;

    private final SequentialTransition fullTransition;

    /**
     * The pause of the game screen (menu Esc, D8): the animation and its confetti stop with it. Never paused by default.
     */
    @lombok.Setter
    private GamePause pause = new GamePause();

    /**
     * A failure while showing the "Bravo" screen (its image or its sound cannot be loaded).
     */
    static class BravoException extends RuntimeException {
        BravoException(final Throwable cause) {
            super(cause);
        }
    }

    /**
     * The default "bravo" image and sound, the sound only if the reward sound is enabled in the settings.
     */
    public Bravo() {
        this(defaultPictureResourceLocations, defaultSoundResourceLocation,
            ActiveConfigurationContext.getInstance().isRewardSoundEnabled());
    }

    /**
     * @param pictureResourceLocation the picture shown, {@code soundResourceLocation} the sound played, only when
     *   {@code enableRewardSound}
     */
    public Bravo(final String pictureResourceLocation, final String soundResourceLocation, final boolean enableRewardSound) {
        this(List.of(pictureResourceLocation), soundResourceLocation, enableRewardSound);
    }

    /**
     * @param pictureResourceLocations the pictures, shown in turn for {@link #FRAME_DURATION} each
     */
    public Bravo(final List<String> pictureResourceLocations, final String soundResourceLocation,
                 final boolean enableRewardSound) {
        super(0, 0, 0, 0);
        this.pictureResourceLocations = List.copyOf(pictureResourceLocations);
        pictureSwitcher.getKeyFrames().add(new KeyFrame(FRAME_DURATION, event -> showNextPicture()));
        pictureSwitcher.setCycleCount(Animation.INDEFINITE);

        soundResource = soundResourceLocation;

        fullTransition = createFullTransition();

        this.enableRewardSound = enableRewardSound;
    }

    /**
     * Plays the win animation over {@code root}, then calls {@code onFinishedEventHandler}.
     */
    public void playWinTransition(final Region root, final EventHandler<ActionEvent> onFinishedEventHandler) {
        playWinTransition(root, 0, onFinishedEventHandler);
    }

    /**
     * Plays the win animation over {@code root} after {@code initialDelay} ms, then calls
     * {@code onFinishedEventHandler}.
     */
    public void playWinTransition(
        final Region root,
        final long initialDelay,
        final EventHandler<ActionEvent> onFinishedEventHandler
    ) {
        resetState(root);

        fullTransition.setOnFinished(actionEvent -> {
            log.debug("finished fullTransition");
            pictureSwitcher.stop();
            onFinishedEventHandler.handle(actionEvent);
            log.debug("finished onFinishedEventHandler");
        });

        delayedStart(initialDelay);
    }

    /**
     * Adds 100 colored confetti falling over the game area.
     */
    public void setConfettiOnStart(final GameContext gc) {
        final Dimension2D dim = gc.getGamePanelDimensionProvider().getDimension2D();
        final RandomColorGenerator randomColorGenerator = RandomColorGenerator.getInstance();
        for (int i = 0; i <= 100; i++) {
            final Rectangle r = new Rectangle(-100, -100, dim.getHeight() / 30, dim.getHeight() / 15);
            r.setFill(randomColorGenerator.randomColor());
            gc.getChildren().add(r);

            final Duration duration = Duration.millis(1500 + (Math.random() * 5000));

            final TranslateTransition tt = new TranslateTransition(duration, r);
            tt.setInterpolator(Interpolator.LINEAR);
            tt.setFromX(Math.random() * (110 * dim.getWidth() / 100));
            tt.setFromY(0);
            tt.setToY(dim.getHeight());

            final RotateTransition rt = new RotateTransition(duration, r);
            rt.setInterpolator(Interpolator.LINEAR);
            rt.setByAngle(-360 + Math.random() * 2 * 720);

            final FadeTransition ft = new FadeTransition(duration, r);
            ft.setInterpolator(Interpolator.LINEAR);
            ft.setFromValue(0);
            ft.setToValue(0.8);

            final ParallelTransition pt = new ParallelTransition();

            pt.getChildren().addAll(tt, rt, ft);

            pt.setOnFinished(actionEvent -> gc.getChildren().remove(r));
            pause.play(pt);
        }
    }

    /**
     * Starts the animation (and the sound) after a delay.
     */
    private void delayedStart(final long initialDelay) {
        final Runnable uiRunnable = () -> {
            // set visible only after all other properties have been set
            // and just before the animation starts
            setVisible(true);

            log.debug("Playing graphic animation ...");
            pause.play(fullTransition);
            if (pictures.size() > 1) {
                pause.playFromStart(pictureSwitcher);
            }

            if (this.enableRewardSound) {
                log.debug("Playing sound animation ...");
                try {
                    ForegroundSoundsUtils.playSound(soundResource);
                } catch (final Exception e) {

                    log.warn("file doesn't exist : {}", soundResource);
                    log.warn(e.getMessage());
                }
            }

            log.debug("Finished JavaFX task");
        };

        final Runnable deferredAnimationRunnable = () -> {
            try {
                Thread.sleep(initialDelay);
            } catch (final InterruptedException e) {
                throw new BravoException(e);
            }
            log.debug("Adding task to JavaFX thread queue ...");
            Platform.runLater(uiRunnable);
            log.debug("Task added");
        };

        AsyncUiTaskExecutor.getInstance().getExecutorService().submit(deferredAnimationRunnable);
    }

    /**
     * @return the whole animation: a pause after the start of the sound, then the image grows and appears, then
     *   disappears
     */
    private SequentialTransition createFullTransition() {
        final PauseTransition delayBetweenSoundStartAndAnimationStartTransition = new PauseTransition(
            Duration.millis(animationDelayDuration));
        delayBetweenSoundStartAndAnimationStartTransition
            .setOnFinished(actionEvent -> log.debug("finished delayBetweenSoundStartAndAnimationStartTransition"));

        final PauseTransition delayAfterAnimationEndsBeforeStartingNextRoundTransition = new PauseTransition(
            Duration.millis(delayBeforeNextRoundDuration));
        delayAfterAnimationEndsBeforeStartingNextRoundTransition.setOnFinished(
            actionEvent -> log.debug("finished delayAfterAnimationEndsBeforeStartingNextRoundTransition"));

        final FadeTransition fadeInTransition = createFadeInTransition();

        final Transition scaleTransition = createScaleTransition();

        final ParallelTransition animationTransition = new ParallelTransition();
        animationTransition.getChildren().add(fadeInTransition);
        animationTransition.getChildren().add(scaleTransition);
        animationTransition.setOnFinished(actionEvent -> log.debug("finished animationTransition"));

        final SequentialTransition fullTransition = new SequentialTransition();
        fullTransition.getChildren().add(delayBetweenSoundStartAndAnimationStartTransition);
        fullTransition.getChildren().add(animationTransition);
        fullTransition.getChildren().add(delayAfterAnimationEndsBeforeStartingNextRoundTransition);
        return fullTransition;
    }

    /**
     * Puts the image back at its initial size, centered in {@code root}, hidden.
     */
    private void resetState(final Region root) {
        pictureSwitcher.stop();
        pictures = pictureResourceLocations.stream().map(Image::new).toList();
        shownPicture = 0;
        final Image image = pictures.get(0);

        final double imageWidth = image.getWidth();
        final double imageHeight = image.getHeight();
        final double imageHeightToWidthRatio = imageHeight / imageWidth;

        final double initialHeight = root.getHeight() * pictureInitialHeightToSceneHeightRatio;
        final double initialWidth = initialHeight / imageHeightToWidthRatio;

        final double positionX = (root.getWidth() - initialWidth) / 2;
        final double positionY = (root.getHeight() - initialHeight) / 2;

        setFill(new ImagePattern(image));

        setX(positionX);
        setY(positionY);
        setWidth(initialWidth);
        setHeight(initialHeight);

        setTranslateX(0);
        setScaleX(1);
        setScaleY(1);
        setScaleZ(1);

        setOpacity(0);

        toFront(); // bug when it is uncommented (with bloc at least).
    }

    /**
     * Shows the next picture, the first one after the last.
     */
    private void showNextPicture() {
        if (pictures.size() > 1) {
            shownPicture = (shownPicture + 1) % pictures.size();
            setFill(new ImagePattern(pictures.get(shownPicture)));
        }
    }

    /**
     * Stops the change of the pictures (the animation removed before its end).
     */
    public void stopPictures() {
        pictureSwitcher.stop();
    }

    /**
     * @return the picture shown, for the tests
     */
    int getShownPicture() {
        return shownPicture;
    }

    /**
     * @return the animation growing the image to the height of the scene
     */
    private ScaleTransition createScaleTransition() {
        final ScaleTransition scaleTransition = new ScaleTransition(Duration.millis(zoomInDuration), this);
        scaleTransition.setInterpolator(Interpolator.LINEAR);

        // scale to the actual height of the scene
        // so that the image takes the full height of the scene when it is fully scaled
        final double scaleRatio = (1 / pictureInitialHeightToSceneHeightRatio) / (1 / pictureFinalHeightToSceneHeightRatio)
            - 1d;
        scaleTransition.setByX(scaleRatio);
        scaleTransition.setByY(scaleRatio);

        scaleTransition.setCycleCount(zoomInAndOutCyclesCount);
        scaleTransition.setAutoReverse(true);
        scaleTransition.setOnFinished(actionEvent -> log.debug("finished scaleTransition"));
        return scaleTransition;
    }

    /**
     * @return the animation making the image appear
     */
    private FadeTransition createFadeInTransition() {
        final FadeTransition fadeInTransition = new FadeTransition(new Duration(fadeInDuration), this);
        fadeInTransition.setFromValue(0.0);
        fadeInTransition.setToValue(1.0);
        fadeInTransition.setCycleCount(1);
        fadeInTransition.setAutoReverse(false);
        fadeInTransition.setOnFinished(actionEvent -> log.debug("finished fadeInTransition"));
        return fadeInTransition;
    }

}
