package net.gazeplay.games.searchflag;

import javafx.geometry.Bounds;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcTo;
import javafx.scene.shape.Circle;
import javafx.scene.shape.HLineTo;
import javafx.scene.shape.Line;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.shape.VLineTo;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import net.gazeplay.components.GameStyle;

/**
 * The drawings of "Chercher le drapeau", those of "Trouvez l'intrus" (7/12/2026): the texts, the red cross of a wrong
 * flag, the green check of the flag asked, and the outline of a card (wider than high) along which the orange ring of
 * the fixation goes round.
 */
final class SearchFlagDrawings {

    static final Color WRONG = Color.web("#B3261E");
    static final Color RIGHT = Color.web("#2E8B45");

    private SearchFlagDrawings() {
    }

    /**
     * @return a centered text of the fonts of the games (Andika, made to be read easily)
     */
    static Text text(final String content, final double size, final boolean bold, final Color color) {
        final Text text = new Text(content);
        text.setFont(Font.font(GameStyle.TEXT_FONT_FAMILY, bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        text.setFill(color);
        text.setTextAlignment(TextAlignment.CENTER);
        text.setTextOrigin(VPos.TOP);
        return text;
    }

    /**
     * Lays nodes out one under the other, centered on the screen if they can, else between the top and the bottom
     * given (above the touch buttons).
     */
    static void stack(final double width, final double height, final double top, final double bottom,
                      final double gap, final Node... nodes) {
        double totalHeight = -gap;
        for (final Node node : nodes) {
            totalHeight += node.getBoundsInParent().getHeight() + gap;
        }
        double y = Math.max(top, Math.min((height - totalHeight) / 2, bottom - totalHeight));
        for (final Node node : nodes) {
            final Bounds bounds = node.getBoundsInParent();
            node.setLayoutX(node.getLayoutX() + width / 2 - (bounds.getMinX() + bounds.getWidth() / 2));
            node.setLayoutY(node.getLayoutY() + y - bounds.getMinY());
            y += bounds.getHeight() + gap;
        }
    }

    /**
     * @return a disc with a white mark, centered on its origin: the red cross of a wrong image
     */
    static Group cross(final double radius) {
        final Circle disc = new Circle(0, 0, radius, WRONG);
        disc.setStroke(Color.WHITE);
        disc.setStrokeWidth(Math.max(3, radius * 0.1));
        final double arm = radius * 0.4;
        final Line first = new Line(-arm, -arm, arm, arm);
        final Line second = new Line(arm, -arm, -arm, arm);
        for (final Line line : new Line[]{first, second}) {
            line.setStroke(Color.WHITE);
            line.setStrokeWidth(radius * 0.24);
            line.setStrokeLineCap(StrokeLineCap.ROUND);
        }
        final Group mark = new Group(disc, first, second);
        mark.setMouseTransparent(true);
        return mark;
    }

    /**
     * @return a disc with a white check mark, centered on its origin: the odd one out found (green), or the end of a
     *   level (in the color given)
     */
    static Group check(final double radius, final Color color) {
        final Circle disc = new Circle(0, 0, radius, color);
        disc.setStroke(Color.WHITE);
        disc.setStrokeWidth(Math.max(3, radius * 0.1));
        final Polyline mark = new Polyline(-radius * 0.44, radius * 0.04, -radius * 0.13, radius * 0.36,
            radius * 0.48, -radius * 0.3);
        mark.setStroke(Color.WHITE);
        mark.setStrokeWidth(radius * 0.24);
        mark.setStrokeLineCap(StrokeLineCap.ROUND);
        mark.setStrokeLineJoin(StrokeLineJoin.ROUND);
        mark.setFill(null);
        final Group group = new Group(disc, mark);
        group.setMouseTransparent(true);
        return group;
    }

    /**
     * @return the outline of a card of the given size, with rounded corners, from the middle of its top and clockwise:
     *   the ring of the fixation goes along it (as in "Trouvez l'intrus")
     */
    static Path outline(final double width, final double height, final double radius) {
        final double r = radius;
        final Path path = new Path(new MoveTo(width / 2, 0), new HLineTo(width - r),
            new ArcTo(r, r, 0, width, r, false, true), new VLineTo(height - r),
            new ArcTo(r, r, 0, width - r, height, false, true), new HLineTo(r),
            new ArcTo(r, r, 0, 0, height - r, false, true), new VLineTo(r),
            new ArcTo(r, r, 0, r, 0, false, true), new HLineTo(width / 2));
        path.setFill(null);
        path.setStrokeLineCap(StrokeLineCap.BUTT);
        path.setMouseTransparent(true);
        return path;
    }

    /**
     * @return the length of the outline of a card ({@link #outline})
     */
    static double outlineLength(final double width, final double height, final double radius) {
        return 2 * (width - 2 * radius) + 2 * (height - 2 * radius) + 2 * Math.PI * radius;
    }
}
