package net.gazeplay.games.session;

import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import net.gazeplay.IGameContext;

/**
 * The small round buttons of the games of GazePlayEmmanuel, for a tablet without keyboard (client's request of
 * 7/12/2026; they replace "Appuyez sur [Espace] pour continuer"), on the screen of 1280 × 720 pixels the games are drawn
 * in:
 * <ul>
 * <li>a gear at the bottom left, on every screen, the level or the step included: it opens the menu of the game, as
 * Esc;</li>
 * <li>an arrow to the right at the bottom right, on the screens out of the game itself: the next screen, as Space;</li>
 * <li>a house next to the arrow, on "Bravo" when the levels follow each other: back to the menu, as Enter.</li>
 * </ul>
 * They answer the finger (Windows gives it as the mouse) and the mouse, never the gaze: they are not given to the gaze
 * manager, and they are marked {@link IGameContext#MOUSE_ALLOWED_PROPERTY}, the game area stopping the mouse with the
 * eye tracker.
 */
public final class TouchButtons {

    /**
     * In pixels of the screen of 1280 × 720: the radius of a button, and the place of their centers, at 20 pixels from
     * the edges.
     */
    public static final double RADIUS = 28;
    public static final double MARGIN = 20;
    public static final double CENTER_Y = 720 - MARGIN - RADIUS;
    public static final double GEAR_X = MARGIN + RADIUS;
    public static final double NEXT_X = 1280 - MARGIN - RADIUS;
    public static final double HOME_X = NEXT_X - 2 * RADIUS - 24;
    /**
     * In pixels of the screen of 1280 × 720: the top of the band at the bottom the buttons keep (no maze in it).
     */
    public static final double BAND_TOP = CENTER_Y - RADIUS - 12;

    private static final Color ICON = Color.WHITE;

    private TouchButtons() {
    }

    /**
     * @return the gear opening the menu of the game, at the bottom left
     */
    public static Group gear(final Color color, final Runnable action) {
        final int teeth = 8;
        final double outer = RADIUS * 0.62;
        final double inner = RADIUS * 0.46;
        final double[] points = new double[teeth * 4 * 2];
        int index = 0;
        for (int tooth = 0; tooth < teeth; tooth++) {
            final double angle = tooth * 2 * Math.PI / teeth;
            final double half = Math.PI / teeth * 0.5;
            // Each tooth: up on the outer circle, then down to the inner one
            for (final double[] corner : new double[][]{{angle - half * 1.4, inner}, {angle - half * 0.8, outer},
                {angle + half * 0.8, outer}, {angle + half * 1.4, inner}}) {
                points[index++] = Math.cos(corner[0]) * corner[1];
                points[index++] = Math.sin(corner[0]) * corner[1];
            }
        }
        final Polygon wheel = new Polygon(points);
        wheel.setFill(ICON);
        wheel.setStrokeLineJoin(StrokeLineJoin.ROUND);
        final Circle hole = new Circle(0, 0, RADIUS * 0.2, color);
        return button("touchGear", color, GEAR_X, action, wheel, hole);
    }

    /**
     * @return the arrow to the right going to the next screen, at the bottom right
     */
    public static Group next(final Color color, final Runnable action) {
        final double size = RADIUS * 0.42;
        final Polyline arrow = new Polyline(-size, 0, size, 0, size * 0.1, -size * 0.85, size, 0, size * 0.1,
            size * 0.85);
        arrow.setStroke(ICON);
        arrow.setStrokeWidth(RADIUS * 0.16);
        arrow.setStrokeLineCap(StrokeLineCap.ROUND);
        arrow.setStrokeLineJoin(StrokeLineJoin.ROUND);
        arrow.setFill(null);
        return button("touchNext", color, NEXT_X, action, arrow);
    }

    /**
     * @return the house going back to the menu, left of the arrow
     */
    public static Group home(final Color color, final Runnable action) {
        final double size = RADIUS * 0.5;
        final Polygon roof = new Polygon(-size * 1.05, -size * 0.05, 0, -size * 0.95, size * 1.05, -size * 0.05);
        roof.setFill(ICON);
        final Rectangle walls = new Rectangle(-size * 0.7, -size * 0.15, size * 1.4, size * 0.95);
        walls.setFill(ICON);
        final Rectangle door = new Rectangle(-size * 0.2, size * 0.3, size * 0.4, size * 0.5);
        door.setFill(color);
        return button("touchHome", color, HOME_X, action, roof, walls, door);
    }

    /**
     * @return a round button of the color given, its icon in the middle, centered at the bottom of the screen
     */
    private static Group button(final String id, final Color color, final double x, final Runnable action,
                                final javafx.scene.Node... icon) {
        final Circle disc = new Circle(0, 0, RADIUS, color);
        final Group button = new Group(disc);
        button.getChildren().addAll(icon);
        // The icon does not take the clicks: the whole disc does
        for (final javafx.scene.Node node : icon) {
            node.setMouseTransparent(true);
        }
        button.setId(id);
        button.setLayoutX(x);
        button.setLayoutY(CENTER_Y);
        button.setCursor(Cursor.HAND);
        button.getProperties().put(IGameContext.MOUSE_ALLOWED_PROPERTY, true);
        // The press and the release stay on the button: the game under it does not see them
        button.addEventHandler(MouseEvent.MOUSE_PRESSED, MouseEvent::consume);
        button.addEventHandler(MouseEvent.MOUSE_RELEASED, MouseEvent::consume);
        button.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            event.consume();
            action.run();
        });
        return button;
    }
}
