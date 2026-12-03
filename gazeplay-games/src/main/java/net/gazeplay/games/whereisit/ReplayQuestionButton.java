package net.gazeplay.games.whereisit;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.gaze.devicemanager.GazeEvent;
import net.gazeplay.components.GameStyle;
import net.gazeplay.components.RingThickness;

/**
 * Round button with a loudspeaker, at the right of the band of the question: a fixation on it says the question
 * again. A ring of the main color goes round it during the fixation; it must be left and looked at again to say the
 * question once more.
 */
class ReplayQuestionButton extends Group {

    private final IGameContext gameContext;
    private final Circle disc;
    private final Arc progressArc;
    private final Group speaker;
    private final Runnable onActivated;

    private Timeline fixationTimeline;

    /**
     * Whether a fixation can say the question: false after it has been said, until the gaze leaves the button.
     */
    private boolean armed = true;

    /**
     * The menu Esc opening counts as the gaze leaving the button (D8, maintainer's decision of 3/12/2026): its fixation
     * stops, and starts again from zero once it is looked at again. Kept by a weak listener, as long as the button lives.
     */
    private final javafx.beans.value.ChangeListener<Boolean> menuListener = (observable, before, open) -> {
        if (open) {
            stopFixation();
            armed = true;
        }
    };

    /**
     * @param centerX     horizontal center of the button
     * @param centerY     vertical center of the button
     * @param size        diameter of the button
     * @param onActivated what a fixation on the button does (saying the question again)
     */
    ReplayQuestionButton(final IGameContext gameContext, final double centerX, final double centerY, final double size,
                         final Runnable onActivated) {
        this.gameContext = gameContext;
        this.onActivated = onActivated;

        disc = new Circle(centerX, centerY, size / 2);
        // Light or dark as chosen in the settings, whatever the theme (24/11/2026)
        disc.setStyle(GameStyle.BUTTON_STYLE);

        final double iconSize = size * 0.55;
        final SVGPath icon = GameStyle.icon("volume_up_fill1", iconSize);
        icon.setStyle("-fx-fill: -gp-accent;");
        // In a group, so that the pulse is centered on the drawn icon
        speaker = new Group(icon);
        speaker.setLayoutX(centerX - iconSize / 2);
        speaker.setLayoutY(centerY - iconSize / 2);
        speaker.setMouseTransparent(true);

        progressArc = new Arc(centerX, centerY, size / 2, size / 2, 90, 0);
        progressArc.setType(ArcType.OPEN);
        progressArc.setFill(null);
        // The thickness of the settings, the line staying inside the disc
        RingThickness.applyInside(progressArc, size / 2, Math.max(4, size * 0.07));
        progressArc.setStrokeLineCap(StrokeLineCap.BUTT);
        progressArc.setStyle("-fx-stroke: -gp-ring;");
        progressArc.setMouseTransparent(true);

        getChildren().addAll(disc, speaker, progressArc);

        gameContext.getGazeDeviceManager().addEventFilter(disc);
        gameContext.getPause().pausedProperty().addListener(new javafx.beans.value.WeakChangeListener<>(menuListener));
        final EventHandler<Event> handler = this::handle;
        addEventFilter(MouseEvent.ANY, handler);
        addEventFilter(GazeEvent.ANY, handler);
    }

    /**
     * The gaze or the mouse entering starts the fixation (once until it leaves); leaving stops it.
     */
    private void handle(final Event e) {
        if (e.getEventType() == MouseEvent.MOUSE_ENTERED || e.getEventType() == GazeEvent.GAZE_ENTERED) {
            if (armed) {
                startFixation();
            }
        } else if (e.getEventType() == MouseEvent.MOUSE_EXITED || e.getEventType() == GazeEvent.GAZE_EXITED) {
            stopFixation();
            armed = true;
        }
    }

    /**
     * Starts the fixation, with its arc; at its end, the question is said again.
     */
    private void startFixation() {
        stopFixation();
        fixationTimeline = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(progressArc.lengthProperty(), 0)),
            new KeyFrame(new Duration(gameContext.getConfiguration().getFixationLength()),
                new KeyValue(progressArc.lengthProperty(), -360)));
        fixationTimeline.setOnFinished(actionEvent -> {
            armed = false;
            progressArc.setLength(0);
            final ScaleTransition pulse = new ScaleTransition(new Duration(180), speaker);
            pulse.setToX(1.25);
            pulse.setToY(1.25);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(2);
            gameContext.getPause().play(pulse);
            onActivated.run();
        });
        // Paused with the menu Esc (D8)
        gameContext.getPause().playFromStart(fixationTimeline);
    }

    /**
     * Stops the fixation and empties its arc.
     */
    private void stopFixation() {
        if (fixationTimeline != null) {
            fixationTimeline.stop();
        }
        progressArc.setLength(0);
    }

    /**
     * Stops the button following the gaze, at the end of the round.
     */
    void dispose() {
        stopFixation();
        gameContext.getGazeDeviceManager().removeEventFilter(disc);
    }
}
