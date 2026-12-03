package net.gazeplay.components;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.event.Event;
import javafx.scene.Group;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;
import lombok.Getter;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.gaze.devicemanager.GazeEvent;

/**
 * Round button of the games in the look of the menus (docs/suivi/REFONTE_GRAPHIQUE.md): an icon of data/icons on a disc of the
 * surface color. A fixation on it (the fixation length of the settings) runs its action, a ring of the main color going
 * round it meanwhile; a click runs it at once. After a fixation, it must be left and looked at again to run once more.
 * Its top left corner is at (0, 0): place it with {@code setLayoutX}, {@code setLayoutY}.
 */
public class GazeRoundButton extends Group {

    private final IGameContext gameContext;

    private final Circle disc;

    private final Arc progressArc;

    private final Group icon;

    @Getter
    private final double size;

    private final Runnable action;

    private Timeline fixationTimeline;

    /**
     * Whether a fixation can run the action: false after it ran, until the gaze leaves the button.
     */
    private boolean armed = true;

    /**
     * The menu Esc opening counts as the gaze leaving the button (D8, maintainer's decision of 3/12/2026): its fixation
     * stops and starts again from zero once it is looked at again. Held here, listened to weakly: a game that forgets to
     * dispose of the button does not keep it alive.
     */
    private final ChangeListener<Boolean> menuListener = (observable, before, open) -> {
        if (open) {
            stopFixation();
            armed = true;
        }
    };

    /**
     * @param size     diameter of the button
     * @param iconName name of an icon of data/icons (Material Symbols, without ".svg")
     * @param tooltip  text shown when the mouse stays on the button; none if null
     * @param action   what the button does
     */
    public GazeRoundButton(final IGameContext gameContext, final double size, final String iconName, final String tooltip,
                           final Runnable action) {
        this.gameContext = gameContext;
        this.size = size;
        this.action = action;

        disc = new Circle(size / 2, size / 2, size / 2);
        // Light or dark as chosen in the settings, whatever the theme (24/11/2026)
        disc.setStyle(GameStyle.BUTTON_STYLE);

        final double iconSize = size * 0.55;
        final SVGPath shape = GameStyle.icon(iconName, iconSize);
        shape.setStyle("-fx-fill: -gp-accent;");
        // In a group, so that the pulse is centered on the drawn icon
        icon = new Group(shape);
        icon.setLayoutX((size - iconSize) / 2);
        icon.setLayoutY((size - iconSize) / 2);
        icon.setMouseTransparent(true);

        progressArc = new Arc(size / 2, size / 2, size / 2, size / 2, 90, 0);
        progressArc.setType(ArcType.OPEN);
        progressArc.setFill(null);
        // The thickness of the settings, the line staying inside the disc
        RingThickness.applyInside(progressArc, size / 2, Math.max(4, size * 0.07));
        progressArc.setStrokeLineCap(StrokeLineCap.BUTT);
        progressArc.setStyle("-fx-stroke: -gp-ring;");
        progressArc.setMouseTransparent(true);

        getChildren().addAll(disc, icon, progressArc);
        if (tooltip != null) {
            Tooltip.install(disc, new Tooltip(tooltip));
        }

        gameContext.getGazeDeviceManager().addEventFilter(disc);
        gameContext.getPause().pausedProperty().addListener(new WeakChangeListener<>(menuListener));
        addEventFilter(MouseEvent.ANY, this::handle);
        addEventFilter(GazeEvent.ANY, this::handle);
    }

    /**
     * Handles the mouse and the gaze: a click runs the action at once, an entry starts the fixation, an exit stops it;
     * after a completed fixation, the gaze has to leave the button before the next one.
     */
    private void handle(final Event e) {
        if (isDisabled()) {
            return;
        }
        if (e.getEventType() == MouseEvent.MOUSE_CLICKED) {
            stopFixation();
            run();
        } else if (e.getEventType() == MouseEvent.MOUSE_ENTERED || e.getEventType() == GazeEvent.GAZE_ENTERED) {
            if (armed) {
                startFixation();
            }
        } else if (e.getEventType() == MouseEvent.MOUSE_EXITED || e.getEventType() == GazeEvent.GAZE_EXITED) {
            stopFixation();
            armed = true;
        }
    }

    private void startFixation() {
        stopFixation();
        fixationTimeline = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(progressArc.lengthProperty(), 0)),
            new KeyFrame(new Duration(gameContext.getConfiguration().getFixationLength()),
                new KeyValue(progressArc.lengthProperty(), -360)));
        fixationTimeline.setOnFinished(actionEvent -> {
            armed = false;
            progressArc.setLength(0);
            run();
        });
        fixationTimeline.playFromStart();
    }

    private void stopFixation() {
        if (fixationTimeline != null) {
            fixationTimeline.stop();
        }
        progressArc.setLength(0);
    }

    /**
     * Runs the action, with a short pulse of the icon.
     */
    private void run() {
        final ScaleTransition pulse = new ScaleTransition(new Duration(180), icon);
        pulse.setToX(1.25);
        pulse.setToY(1.25);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(2);
        gameContext.getPause().play(pulse);
        action.run();
    }

    /**
     * Shows the button as active (a ring of the main color, e.g. a tool that is on) or not.
     */
    public void setActive(final boolean active) {
        disc.setStyle(active
            ? "-fx-fill: -gp-button; -fx-stroke: -gp-accent; -fx-stroke-width: " + Math.max(3, size * 0.06) + ";"
            : GameStyle.BUTTON_STYLE);
    }

    /**
     * Enables or disables the button (dimmed when disabled).
     */
    public void setEnabled(final boolean enabled) {
        setDisable(!enabled);
        setOpacity(enabled ? 1 : 0.4);
        if (!enabled) {
            stopFixation();
        }
    }

    /**
     * Stops the button following the gaze, at the end of the game.
     */
    public void dispose() {
        stopFixation();
        gameContext.getGazeDeviceManager().removeEventFilter(disc);
    }
}
