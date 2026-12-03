package net.gazeplay.games.flowerOfNumbers;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.event.Event;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeType;
import javafx.util.Duration;
import lombok.Getter;
import lombok.Setter;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.gaze.devicemanager.GazeEvent;
import net.gazeplay.components.GameStyle;
import net.gazeplay.components.RingThickness;

/**
 * A value of Flower Of Numbers to look at (reviewed on 2/11/2026): its picture or text on a rounded card; a fixation
 * (the fixation length of the settings) runs its action, a ring of the main color going round the card meanwhile.
 * After that, it must be left and looked at again to run once more. Its top left corner is at (0, 0).
 */
class ValueTarget extends Group {

    private final IGameContext gameContext;

    private final Rectangle background;

    private final Rectangle ring;

    private final double ringPerimeter;

    private final DoubleProperty progress = new SimpleDoubleProperty(0);

    /**
     * What a fixation does (set after the creation when it needs the target itself).
     */
    @Setter
    private Runnable action;

    @Getter
    private final int value;

    @Getter
    private final double width;

    @Getter
    private final double height;

    private Timeline fixation;

    private boolean armed = true;

    /**
     * The menu Esc opening counts as the gaze leaving the card (D8, maintainer's decision of 3/12/2026): its fixation
     * stops, and starts again from zero once it is looked at again. Kept by a weak listener, as long as the card lives.
     */
    private final javafx.beans.value.ChangeListener<Boolean> menuListener = (observable, before, open) -> {
        if (open) {
            stopFixation();
            armed = true;
        }
    };

    @Getter
    private boolean enabled = true;

    /**
     * The card is white in both themes, as every card to choose (tester's feedback of 20/11/2026, point 29): a picture
     * with a transparent background (fingers, dice, money) no longer shows the dark background through it.
     *
     * @param content the picture or the text, its top left corner at (0, 0), centered on the card
     */
    ValueTarget(final IGameContext gameContext, final int value, final Node content, final double width,
                final double height, final Runnable action) {
        this.gameContext = gameContext;
        this.value = value;
        this.width = width;
        this.height = height;
        this.action = action;

        final double radius = GameStyle.cardRadius(width, height);
        background = new Rectangle(width, height);
        background.setArcWidth(2 * radius);
        background.setArcHeight(2 * radius);
        background.setStrokeType(StrokeType.INSIDE);
        background.setStyle("-fx-fill: " + GameStyle.PICTURE_BACKGROUND + "; -fx-stroke: -gp-border; -fx-stroke-width: 2;");

        content.setLayoutX((width - content.getLayoutBounds().getWidth()) / 2 - content.getLayoutBounds().getMinX());
        content.setLayoutY((height - content.getLayoutBounds().getHeight()) / 2 - content.getLayoutBounds().getMinY());
        content.setMouseTransparent(true);

        ring = new Rectangle(width, height);
        ring.setArcWidth(2 * radius);
        ring.setArcHeight(2 * radius);
        ring.setFill(null);
        ring.setStrokeType(StrokeType.INSIDE);
        ring.setStrokeLineCap(StrokeLineCap.BUTT);
        RingThickness.apply(ring, Math.max(4, Math.min(width, height) * 0.08));
        ring.setStyle("-fx-stroke: -gp-ring;");
        ring.setMouseTransparent(true);
        ring.setVisible(false);
        ringPerimeter = GameStyle.clockwiseRing(ring);
        progress.addListener((observable, oldValue, newValue) ->
            GameStyle.fillRing(ring, ringPerimeter, newValue.doubleValue()));

        getChildren().addAll(background, content, ring);

        gameContext.getGazeDeviceManager().addEventFilter(background);
        gameContext.getPause().pausedProperty().addListener(new javafx.beans.value.WeakChangeListener<>(menuListener));
        addEventFilter(MouseEvent.ANY, this::handle);
        addEventFilter(GazeEvent.ANY, this::handle);
    }

    /**
     * The gaze or the mouse entering starts the fixation (once until it leaves); leaving stops it.
     */
    private void handle(final Event e) {
        if (e.getEventType() == MouseEvent.MOUSE_ENTERED || e.getEventType() == GazeEvent.GAZE_ENTERED) {
            if (enabled && armed) {
                startFixation();
            }
        } else if (e.getEventType() == MouseEvent.MOUSE_EXITED || e.getEventType() == GazeEvent.GAZE_EXITED) {
            stopFixation();
            armed = true;
        }
    }

    /**
     * Starts the fixation, with its ring; at its end, the value is chosen.
     */
    private void startFixation() {
        stopFixation();
        ring.setVisible(true);
        fixation = new Timeline(new KeyFrame(Duration.ZERO, new KeyValue(progress, 0)),
            new KeyFrame(Duration.millis(gameContext.getConfiguration().getFixationLength()), new KeyValue(progress, 1)));
        fixation.setOnFinished(event -> {
            armed = false;
            stopFixation();
            if (action != null) {
                action.run();
            }
        });
        gameContext.getPause().playFromStart(fixation);
    }

    /**
     * Stops the fixation and hides its ring.
     */
    private void stopFixation() {
        if (fixation != null) {
            fixation.stop();
            fixation = null;
        }
        progress.set(0);
        ring.setVisible(false);
    }

    /**
     * Runs the action as at the end of a fixation (for the tests).
     */
    void select() {
        if (enabled && action != null) {
            armed = false;
            stopFixation();
            action.run();
        }
    }

    /**
     * Enables or disables the value (dimmed when disabled).
     */
    void setEnabled(final boolean enabled) {
        this.enabled = enabled;
        setOpacity(enabled ? 1 : 0.35);
        if (!enabled) {
            stopFixation();
        }
    }

    /**
     * Stops following the gaze.
     */
    void dispose() {
        stopFixation();
        gameContext.getGazeDeviceManager().removeEventFilter(background);
    }
}
