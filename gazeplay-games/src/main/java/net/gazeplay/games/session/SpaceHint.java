package net.gazeplay.games.session;

import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.components.GameStyle;

/**
 * The key to go on, at the bottom right of every screen out of the game itself (instructions, "Bravo", end): "Appuyez
 * sur", the Space key drawn, "pour continuer". Removed on 1/12/2026, then asked again by the client, with this sentence
 * (4/12/2026).
 */
public final class SpaceHint {

    private static final double FONT_SIZE = 22;
    private static final double RIGHT = 36;
    private static final double BOTTOM = 28;
    private static final double GAP = 10;
    /**
     * The key drawn: wide like a space bar, its label in the middle, a thicker bottom edge like a key of a keyboard.
     */
    private static final double KEY_WIDTH = 150;
    private static final double KEY_HEIGHT = 34;
    private static final double KEY_EDGE = 4;

    private SpaceHint() {
    }

    /**
     * @return "Appuyez sur [Espace] pour continuer", at the bottom right of a screen of the size given, in the color
     *   given (a soft ink of the theme of the game), the face of the key of the color of the background
     */
    public static Group toContinue(final Translator translator, final double width, final double height,
                                   final Color color, final Color background) {
        final Text before = text(translator.translate("SpacePress"), false, color);
        final Text label = text(translator.translate("SpaceKey"), true, color);
        final Text after = text(translator.translate("SpaceToContinue"), false, color);

        final Rectangle edge = new Rectangle(KEY_WIDTH, KEY_HEIGHT + KEY_EDGE, color);
        edge.setArcWidth(12);
        edge.setArcHeight(12);
        // The face of the key hides the edge but at its bottom
        final Rectangle face = new Rectangle(KEY_WIDTH, KEY_HEIGHT, background);
        face.setStroke(color);
        face.setStrokeWidth(2);
        face.setArcWidth(12);
        face.setArcHeight(12);
        label.setX((KEY_WIDTH - label.getLayoutBounds().getWidth()) / 2);
        label.setY((KEY_HEIGHT - label.getLayoutBounds().getHeight()) / 2);
        final Group key = new Group(edge, face, label);
        key.setId("spaceKey");

        final double keyTotalHeight = KEY_HEIGHT + KEY_EDGE;
        before.setY((keyTotalHeight - before.getLayoutBounds().getHeight()) / 2);
        key.setLayoutX(before.getLayoutBounds().getWidth() + GAP);
        after.setX(key.getLayoutX() + KEY_WIDTH + GAP);
        after.setY(before.getY());

        final Group hint = new Group(before, key, after);
        hint.setId("spaceHint");
        final double hintWidth = after.getX() + after.getLayoutBounds().getWidth();
        hint.setLayoutX(width - RIGHT - hintWidth);
        hint.setLayoutY(height - BOTTOM - keyTotalHeight);
        return hint;
    }

    private static Text text(final String content, final boolean bold, final Color color) {
        final Text text = new Text(content);
        text.setFont(Font.font(GameStyle.TEXT_FONT_FAMILY, bold ? FontWeight.BOLD : FontWeight.NORMAL, FONT_SIZE));
        text.setFill(color);
        text.setTextOrigin(VPos.TOP);
        return text;
    }
}
