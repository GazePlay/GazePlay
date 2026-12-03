package net.gazeplay.games.colors;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.event.Event;
import javafx.scene.Group;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;
import lombok.Getter;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.gaze.devicemanager.GazeEvent;
import net.gazeplay.components.RingThickness;

import java.util.function.Consumer;

/**
 * A color of the tool box of the "Coloring" game: a round swatch, chosen by a fixation (a ring of the main color goes
 * round it meanwhile) or a click. The chosen color is circled in the main color. Its top left corner is at (0, 0).
 */
public class ColorBox extends Group {

    private final IGameContext gameContext;

    private final Circle swatch;

    private final Circle selectionRing;

    private final Arc progressArc;

    private final Consumer<ColorBox> onChosen;

    @Getter
    private Color color;

    @Getter
    private boolean selected;

    private Timeline fixationTimeline;

    /**
     * The menu Esc opening counts as the gaze leaving the color (D8, maintainer's decision of 3/12/2026): its fixation
     * stops, and starts again from zero once it is looked at again. Kept by a weak listener, as long as the color lives.
     */
    private final javafx.beans.value.ChangeListener<Boolean> menuListener = (observable, before, open) -> {
        if (open) {
            stopFixation();
        }
    };

    /**
     * @param size     diameter of the swatch and its ring
     * @param onChosen what choosing this color does (e.g. making it the color of the coloring)
     */
    public ColorBox(final IGameContext gameContext, final Color color, final double size,
                    final Consumer<ColorBox> onChosen) {
        this.gameContext = gameContext;
        this.color = color;
        this.onChosen = onChosen;

        final double ringWidth = Math.max(4, size * 0.08);
        selectionRing = new Circle(size / 2, size / 2, size / 2 - ringWidth / 2);
        selectionRing.setFill(null);
        selectionRing.setStrokeWidth(ringWidth);
        selectionRing.setStyle("-fx-stroke: -gp-accent;");
        selectionRing.setVisible(false);
        selectionRing.setMouseTransparent(true);

        swatch = new Circle(size / 2, size / 2, size / 2 - ringWidth * 1.6);
        swatch.setFill(color);
        // An outline, so that white and the light colors stay visible on a light background
        swatch.setStyle("-fx-stroke: -gp-text-muted; -fx-stroke-width: 1.5;");

        progressArc = new Arc(size / 2, size / 2, size / 2, size / 2, 90, 0);
        progressArc.setType(ArcType.OPEN);
        progressArc.setFill(null);
        // The thickness of the settings, the line staying inside the box
        RingThickness.applyInside(progressArc, size / 2, ringWidth);
        progressArc.setStrokeLineCap(StrokeLineCap.BUTT);
        progressArc.setStyle("-fx-stroke: -gp-ring;");
        progressArc.setMouseTransparent(true);

        getChildren().addAll(swatch, selectionRing, progressArc);

        gameContext.getGazeDeviceManager().addEventFilter(swatch);
        gameContext.getPause().pausedProperty().addListener(new javafx.beans.value.WeakChangeListener<>(menuListener));
        addEventFilter(MouseEvent.ANY, this::handle);
        addEventFilter(GazeEvent.ANY, this::handle);
    }

    /**
     * A click chooses the color at once; a gaze or the mouse entering starts its fixation, which chooses it at its end;
     * leaving stops it.
     */
    private void handle(final Event e) {
        if (selected) {
            return;
        }
        if (e.getEventType() == MouseEvent.MOUSE_CLICKED) {
            stopFixation();
            onChosen.accept(this);
        } else if (e.getEventType() == MouseEvent.MOUSE_ENTERED || e.getEventType() == GazeEvent.GAZE_ENTERED) {
            stopFixation();
            fixationTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progressArc.lengthProperty(), 0)),
                new KeyFrame(new Duration(gameContext.getConfiguration().getFixationLength()),
                    new KeyValue(progressArc.lengthProperty(), -360)));
            fixationTimeline.setOnFinished(actionEvent -> {
                progressArc.setLength(0);
                onChosen.accept(this);
            });
            // Paused with the menu Esc (D8)
            gameContext.getPause().playFromStart(fixationTimeline);
        } else if (e.getEventType() == MouseEvent.MOUSE_EXITED || e.getEventType() == GazeEvent.GAZE_EXITED) {
            stopFixation();
        }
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
     * Marks the swatch as the chosen color, or not.
     */
    public void setSelected(final boolean selected) {
        this.selected = selected;
        selectionRing.setVisible(selected);
        stopFixation();
    }

    /**
     * Changes the color of the swatch.
     */
    public void setColor(final Color color) {
        this.color = color;
        swatch.setFill(color);
    }

    /**
     * Stops the swatch following the gaze, at the end of the game.
     */
    public void dispose() {
        stopFixation();
        gameContext.getGazeDeviceManager().removeEventFilter(swatch);
    }
}
