package net.gazeplay.ui.menus;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

/**
 * The shared look of the menus (docs/suivi/REFONTE_GRAPHIQUE.md): their styles are in data/stylesheets/menus.css, under the
 * style class {@code gp-menu} put on the root of each menu screen and dialog. The games never carry this class: the
 * styles of the menus do not change them.
 */
public final class MenuStyle {

    /**
     * Style class of the root of a menu screen or dialog.
     */
    public static final String MENU = "gp-menu";

    /**
     * Delay before a tooltip is shown (JavaFX: 1 second).
     */
    private static final Duration TOOLTIP_DELAY = Duration.millis(300);

    private static final double SMALL_ROUND_BUTTON_SIZE = 30;

    private MenuStyle() {
    }

    /**
     * Gives a screen or a dialog the look of the menus (background, fonts, controls), and loads the fonts if needed.
     */
    public static void applyTo(final Parent root) {
        MenuFonts.load();
        if (!root.getStyleClass().contains(MENU)) {
            root.getStyleClass().add(MENU);
        }
    }

    /**
     * @return the large title of a screen
     */
    public static Label title(final String text) {
        final Label title = new Label(text);
        title.getStyleClass().add("gp-title");
        return title;
    }

    /**
     * @param tooltip the text shown on hover, which also names the button for the screen readers
     * @return a round button showing only an icon
     */
    public static Button iconButton(final MenuIcon icon, final String tooltip, final Runnable action) {
        return iconButton(icon, 32, tooltip, action);
    }

    /**
     * @return the button quitting GazePlay: larger than the other icon buttons, red and filled, so that it is seen at
     * once (maintainer's feedback of 28/10/2026)
     */
    public static Button quitButton(final String tooltip, final Runnable action) {
        final Button button = iconButton(MenuIcon.POWER, 40, tooltip, action);
        button.getStyleClass().add("gp-quit");
        return button;
    }

    /**
     * A filled round button of the size of the quit button, in a color of the menus, so that it is seen at once
     * (maintainer's feedback of 28/10/2026: the buttons next to quit).
     *
     * @param color the color: {@code teal}, {@code sky}, {@code violet}, {@code accent} or {@code gold} (style class
     *              {@code gp-round-<color>}, menus.css)
     */
    public static Button roundButton(final MenuIcon icon, final String color, final String tooltip,
                                     final Runnable action) {
        final Button button = iconButton(icon, 40, tooltip, action);
        button.getStyleClass().addAll("gp-round", "gp-round-" + color);
        return button;
    }

    /**
     * @return the same round button, small, next to a title where the room is short
     */
    public static Button smallRoundButton(final MenuIcon icon, final String color, final String tooltip,
                                          final Runnable action) {
        final Button button = iconButton(icon, 22, tooltip, action);
        button.getStyleClass().addAll("gp-round", "gp-round-" + color);
        button.setStyle("-fx-padding: 3;");
        // Round: the height of the line of its hidden text must not stretch it
        button.setMinSize(SMALL_ROUND_BUTTON_SIZE, SMALL_ROUND_BUTTON_SIZE);
        button.setPrefSize(SMALL_ROUND_BUTTON_SIZE, SMALL_ROUND_BUTTON_SIZE);
        button.setMaxSize(SMALL_ROUND_BUTTON_SIZE, SMALL_ROUND_BUTTON_SIZE);
        return button;
    }

    /**
     * @return the information shown when the pointer stays on a control: quickly, in the look of the menus
     */
    public static Tooltip tooltip(final String text) {
        final Tooltip tooltip = new Tooltip(text);
        tooltip.setShowDelay(TOOLTIP_DELAY);
        return tooltip;
    }

    /**
     * @return a button showing an icon of a size only, its text as tooltip, running an action
     */
    private static Button iconButton(final MenuIcon icon, final double size, final String tooltip,
                                     final Runnable action) {
        final Button button = new Button(tooltip, icon.create(size));
        button.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        button.setTooltip(tooltip(tooltip));
        button.getStyleClass().add("gp-icon-button");
        button.setOnAction(e -> action.run());
        return button;
    }
}
