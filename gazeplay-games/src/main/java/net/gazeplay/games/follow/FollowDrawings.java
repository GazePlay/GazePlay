package net.gazeplay.games.follow;

import javafx.geometry.Bounds;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Translate;
import net.gazeplay.components.GameStyle;

/**
 * The drawings of "Suivre le chemin", those of the mockups validated on 2/12/2026: the boy, with natural proportions,
 * nothing childish; the keys of the colors of the game; the door with its keyhole; the ruby; the mark of a level done. In
 * pixels of the screen of 1280 × 720, each centered on its origin unless said otherwise.
 */
final class FollowDrawings {

    static final Color RUBY = Color.web("#C2263A");
    static final Color RUBY_FACETS = Color.web("#E8798A");
    static final Color ERROR = Color.web("#B3261E");
    private static final Color FACE_INK = Color.web("#1B2230");

    private FollowDrawings() {
    }

    /**
     * @return the boy, of the given height, his feet at height / 2 under his origin: version A of the mockups (2/12/2026,
     *   chosen by the maintainer), natural proportions, a green pullover and jeans. Drawn on 100 × 200 units, the same
     *   paths as on the mockup.
     */
    static Group boy(final double height, final Color ink) {
        final Group figure = new Group();
        final String[][] parts = {
            {"M36 22 Q36 6 50 5 Q64 6 64 22 L64 30 L36 30 Z", "#5A3E2B"},
            {"M31 102 L50 102 L49.5 116 L47.5 178 L35 178 L32.5 140 Z", "#41536E"},
            {"M50 102 L69 102 L67.5 140 L65 178 L52.5 178 L50.5 116 Z", "#41536E"},
            {"M34 176 L48 176 L48.5 184 Q48 188 44 188 L30 188 Q27 188 28 184 Q29 179 34 176 Z", "#4A3428"},
            {"M52 176 L66 176 Q71 179 72 184 Q73 188 70 188 L56 188 Q52 188 51.5 184 Z", "#4A3428"},
            {"M21 96 Q20 106 24 107 Q29 107 29.5 97 Z", "#E9C4A0"},
            {"M79 96 Q80 106 76 107 Q71 107 70.5 97 Z", "#E9C4A0"},
            {"M33 50 Q25 52 24 64 L21 96 L29.5 97 L32.5 66 Z", "#2F5646"},
            {"M67 50 Q75 52 76 64 L79 96 L70.5 97 L67.5 66 Z", "#2F5646"},
            {"M45 36 L55 36 L55 47 L45 47 Z", "#D4A880"},
            {"M33 50 Q35 45 44 44 L50 47 L56 44 Q65 45 67 50 L69 104 L31 104 Z", "#3F6E5A"},
            {"M31 101 L69 101 L69 105 L31 105 Z", "#41536E"},
            {"M44 44 L50 51 L56 44 L53 43 L50 46 L47 43 Z", "#3F6E5A"},
            {"M37.5 24 Q34 24 34.5 29 Q35 33 38 32 Z", "#E9C4A0"},
            {"M62.5 24 Q66 24 65.5 29 Q65 33 62 32 Z", "#E9C4A0"},
            {"M50 7 Q63 7 63 24 Q63 36 56 40 Q50 43 44 40 Q37 36 37 24 Q37 7 50 7 Z", "#E9C4A0"},
            {"M36.5 22 Q36 8 50 6.5 Q63 7 63.5 20 Q60 13 52 14 Q46 15 42 13 Q39 16 36.5 22 Z", "#5A3E2B"},
        };
        // Thicker lines when the boy is small, so that his outline stays visible
        final double line = Math.max(1.6, 120 / height);
        for (final String[] part : parts) {
            final SVGPath shape = new SVGPath();
            shape.setContent(part[0]);
            shape.setFill(Color.web(part[1]));
            outline(shape, ink, line);
            shape.setStrokeLineJoin(StrokeLineJoin.ROUND);
            figure.getChildren().add(shape);
        }
        // The face: eyes, eyebrows, nose, mouth
        figure.getChildren().addAll(new Circle(45, 25, 1.5, FACE_INK), new Circle(55, 25, 1.5, FACE_INK),
            faceLine("M42 21.5 Q45 20 47.5 21.3 M52.5 21.3 Q55 20 58 21.5", "#5A3E2B", 1.2),
            faceLine("M50 26 L49 31 L51 31.5", "#D4A880", 1.1),
            faceLine("M46.5 34.5 Q50 36.5 53.5 34.5", "#9A5A48", 1.3));
        final double scale = height / 200;
        figure.getTransforms().addAll(new Scale(scale, scale, 0, 0), new Translate(-50, -100));
        return new Group(figure);
    }

    private static SVGPath faceLine(final String content, final String color, final double width) {
        final SVGPath path = new SVGPath();
        path.setContent(content);
        path.setFill(null);
        path.setStroke(Color.web(color));
        path.setStrokeWidth(width);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return path;
    }

    /**
     * @return a key of the given width (120 × 60 pixels of drawing times width / 120), outlined with the ink (with a
     *   lighter outline for the black key, which the dark ink would hide)
     */
    static Group key(final double width, final Color color, final Color ink, final Color hole) {
        final Color line = color.getBrightness() < 0.3 && ink.getBrightness() < 0.3 ? Color.web("#5A6170") : ink;
        final Circle bow = new Circle(-38, 0, 16, color);
        final Circle eye = new Circle(-38, 0, 6, hole);
        final Rectangle shaft = new Rectangle(-24, -5, 74, 10);
        shaft.setArcWidth(6);
        shaft.setArcHeight(6);
        final Rectangle tooth1 = new Rectangle(28, 3, 8, 14);
        final Rectangle tooth2 = new Rectangle(42, 3, 8, 10);
        for (final Shape shape : new Shape[]{bow, shaft, tooth1, tooth2}) {
            shape.setFill(color);
            outline(shape, line, 4);
        }
        outline(eye, line, 3);
        final Group key = new Group(tooth1, tooth2, shaft, bow, eye);
        key.setScaleX(width / 120);
        key.setScaleY(width / 120);
        return key;
    }

    /**
     * @return the door, in the color of the right key, with a keyhole; its top left corner at its origin
     */
    static Group door(final double width, final double height, final Color color, final Color ink, final Color hole) {
        final Rectangle plate = new Rectangle(0, 0, width, height);
        plate.setArcWidth(10);
        plate.setArcHeight(10);
        plate.setFill(color);
        outline(plate, ink, 4);
        final double size = Math.min(width, height);
        final double x = width / 2;
        final double y = height / 2;
        final Circle top = new Circle(x, y - size * 0.12, size * 0.16, hole);
        final Polygon bottom = new Polygon(x - size * 0.1, y - size * 0.04, x + size * 0.1, y - size * 0.04,
            x + size * 0.15, y + size * 0.3, x - size * 0.15, y + size * 0.3);
        bottom.setFill(hole);
        return new Group(plate, top, bottom);
    }

    /**
     * @return the door once open: its outline only, dashed, in the color of the right key
     */
    static Rectangle openDoor(final double width, final double height, final Color color) {
        final Rectangle outline = new Rectangle(0, 0, width, height);
        outline.setArcWidth(8);
        outline.setArcHeight(8);
        outline.setFill(null);
        outline.setStroke(color);
        outline.setStrokeWidth(4);
        outline.getStrokeDashArray().setAll(8.0, 7.0);
        return outline;
    }

    /**
     * @return the ruby, of the given size (100 × 100 pixels of drawing times size / 100)
     */
    static Group ruby(final double size, final Color ink) {
        final Polygon stone = new Polygon(-42, -14, -22, -40, 22, -40, 42, -14, 0, 42);
        stone.setFill(RUBY);
        outline(stone, ink, 5);
        stone.setStrokeLineJoin(StrokeLineJoin.ROUND);
        final Polyline facets = new Polyline(-42, -14, 42, -14);
        final Polyline left = new Polyline(-22, -40, -10, -14, 0, 42);
        final Polyline right = new Polyline(22, -40, 10, -14, 0, 42);
        for (final Polyline facet : new Polyline[]{facets, left, right}) {
            facet.setStroke(RUBY_FACETS);
            facet.setStrokeWidth(3);
            facet.setFill(null);
        }
        final Group ruby = new Group(stone, facets, left, right);
        ruby.setScaleX(size / 100);
        ruby.setScaleY(size / 100);
        return ruby;
    }

    /**
     * @return the mark of a wrong key at the door: a red disc with a white cross, of the given radius
     */
    static Group wrongKeyMark(final double radius) {
        final Circle disc = new Circle(0, 0, radius, ERROR);
        disc.setStroke(Color.WHITE);
        disc.setStrokeWidth(5);
        final double arm = radius * 0.4;
        final Line first = new Line(-arm, -arm, arm, arm);
        final Line second = new Line(arm, -arm, -arm, arm);
        for (final Line line : new Line[]{first, second}) {
            line.setStroke(Color.WHITE);
            line.setStrokeWidth(radius * 0.22);
            line.setStrokeLineCap(StrokeLineCap.ROUND);
        }
        final Group mark = new Group(disc, first, second);
        mark.setMouseTransparent(true);
        return mark;
    }

    /**
     * @return an arrow pointing right, between the pictures of an instruction
     */
    static Polyline arrow(final Color color) {
        final Polyline arrow = new Polyline(-28, 0, 28, 0, 16, -12, 28, 0, 16, 12);
        arrow.setStroke(color);
        arrow.setStrokeWidth(6);
        arrow.setStrokeLineCap(StrokeLineCap.ROUND);
        arrow.setStrokeLineJoin(StrokeLineJoin.ROUND);
        arrow.setFill(null);
        return arrow;
    }

    /**
     * @return a disc of the accent with a white check mark, of the given diameter, its top left corner at its origin
     */
    static Group check(final double size, final Color accent) {
        final Circle disc = new Circle(size / 2, size / 2, size * 0.453, accent);
        final Polyline mark = new Polyline(size * 0.293, size * 0.52, size * 0.44, size * 0.667, size * 0.72,
            size * 0.36);
        mark.setStroke(Color.WHITE);
        mark.setStrokeWidth(size * 0.093);
        mark.setStrokeLineCap(StrokeLineCap.ROUND);
        mark.setStrokeLineJoin(StrokeLineJoin.ROUND);
        mark.setFill(null);
        return new Group(disc, mark);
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
     * Lays nodes out side by side, centered on a vertical position, from the left given, with a gap between them.
     */
    static Group row(final double gap, final Node... nodes) {
        double x = 0;
        for (final Node node : nodes) {
            final Bounds bounds = node.getBoundsInParent();
            node.setLayoutX(node.getLayoutX() + x - bounds.getMinX());
            node.setLayoutY(node.getLayoutY() - (bounds.getMinY() + bounds.getHeight() / 2));
            x += bounds.getWidth() + gap;
        }
        return new Group(nodes);
    }

    /**
     * Lays nodes out one under the other, centered on the screen of 1280 × 720, from the top given.
     */
    static void stack(final double width, final double height, final double top, final double gap,
                      final Node... nodes) {
        stack(width, height, top, height, gap, nodes);
    }

    /**
     * Lays nodes out one under the other, centered on the screen if they can, else between the top and the bottom
     * given (above "Appuyez sur Espace pour continuer").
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

    private static void outline(final Shape shape, final Color color, final double width) {
        shape.setStroke(color);
        shape.setStrokeWidth(width);
    }
}
