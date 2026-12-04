package net.gazeplay.ui.menus;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import net.gazeplay.GazePlay;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.games.MenuUtils;
import net.gazeplay.components.CssUtil;

/**
 * Buttons shared by the menus of the games and of the evaluations.
 */
public final class MenuButtons {

    private MenuButtons() {
    }

    /**
     * @return the button quitting GazePlay Learning from a menu page, after a question (user's feedback of 6/11/2026:
     * everything must be launched again after it), which only a click accepts (maintainer's decision)
     */
    public static Button confirmedQuitButton(final GazePlay gazePlay, final Translator translator) {
        return MenuStyle.quitButton(translator.translate("Exit"), () -> {
            if (MenuMessageDialog.confirmByClick(gazePlay.getPrimaryStage(), translator.translate("QuitConfirmTitle"),
                translator.translate("QuitConfirmMessage"), translator.translate("Exit"),
                translator.translate("Cancel"), translator.translate("Close"))) {
                gazePlay.quit();
            }
        });
    }

    /**
     * @return the round button switching the full screen (violet), its icon and tooltip following the state of the
     * window
     */
    public static Button fullScreenButton(final GazePlay gazePlay, final Translator translator) {
        final Button button = MenuStyle.roundButton(MenuIcon.FULLSCREEN, "violet", "", gazePlay::toggleFullScreen);
        final Runnable update = () -> {
            final boolean fullScreen = gazePlay.isFullScreen();
            button.setGraphic((fullScreen ? MenuIcon.FULLSCREEN_EXIT : MenuIcon.FULLSCREEN).create(40));
            final String text = translator.translate(fullScreen ? "Exit FullScreen" : "Enter FullScreen");
            button.setText(text);
            button.getTooltip().setText(text);
        };
        update.run();
        // The window lives as long as the application, the menu is built again after each game: held weakly by the
        // window and strongly by the button, the listener goes with the former menu (report of 2/12/2026)
        final ChangeListener<Boolean> fullScreenListener = (observable, oldValue, newValue) -> update.run();
        button.getProperties().put(ChangeListener.class, fullScreenListener);
        gazePlay.getFullScreenProperty().addListener(new WeakChangeListener<>(fullScreenListener));
        return button;
    }

    /**
     * @return the round button switching between the light and the dark theme (gold), on every page out of the games
     * (maintainer's request of 28/10/2026: no longer in the settings). It shows the active theme (a sun on the light
     * theme, a moon on the dark one, maintainer's choice), its tooltip the theme it switches to; the DARK_THEME_ENABLED
     * setting of the current profile is saved, and the stylesheets of the page are applied again at once
     */
    public static Button themeButton(final GazePlay gazePlay, final Translator translator) {
        return themeButton(translator, ActiveConfigurationContext.getInstance().getDarkThemeEnabledProperty(),
            gazePlay::getPrimaryScene);
    }

    /**
     * @return the same round button for the theme of this JVM (24/11/2026), on the statistics screen at the end of a
     *   game or of an evaluation: it changes the theme of the games or of the evaluations, kept for the next ones and
     *   read again by the menu
     */
    public static Button gameThemeButton(final Translator translator,
                                         final java.util.function.Supplier<javafx.scene.Scene> scene) {
        return themeButton(translator, CssUtil.darkThemeProperty(ActiveConfigurationContext.getInstance()), scene);
    }

    /**
     * @return the round button switching a theme between light and dark: a sun or a moon, and the name of the other
     *   theme as tooltip, updated when the theme changes
     */
    private static Button themeButton(final Translator translator,
                                      final javafx.beans.property.BooleanProperty darkTheme,
                                      final java.util.function.Supplier<javafx.scene.Scene> scene) {
        final Button button = MenuStyle.roundButton(MenuIcon.LIGHT_THEME, "gold", "", () -> {
        });
        final Runnable update = () -> {
            final boolean dark = darkTheme.get();
            button.setGraphic((dark ? MenuIcon.DARK_THEME : MenuIcon.LIGHT_THEME).create(40));
            final String text = translator.translate(dark ? "ThemeLight" : "ThemeDark");
            button.setText(text);
            button.getTooltip().setText(text);
        };
        button.setOnAction(e -> {
            darkTheme.set(!darkTheme.get());
            final javafx.scene.Scene current = scene.get();
            if (current != null) {
                CssUtil.setPreferredStylesheets(ActiveConfigurationContext.getInstance(), current);
            }
            update.run();
        });
        update.run();
        return button;
    }

    /**
     * @return the version of GazePlay Learning, as a link opening its licence in a window of the menus
     */
    public static Button versionButton(final GazePlay gazePlay, final Translator translator) {
        final Button versionButton = new Button(MenuUtils.versionText(), MenuIcon.INFO.create(20));
        versionButton.getStyleClass().add("gp-link");
        versionButton.setTooltip(MenuStyle.tooltip(translator.translate("License")));
        versionButton.setOnAction(e -> showLicense(gazePlay, translator));
        return versionButton;
    }

    /**
     * @return the name of the current profile, as shown to the user ("Default user" for the default profile)
     */
    public static String currentProfileName(final Translator translator) {
        final String userName = ActiveConfigurationContext.getInstance().getUserName();
        return userName == null || userName.isEmpty() ? translator.translate("DefaultUser") : userName;
    }

    /**
     * Shows the licence of GazePlay Learning in a window of the menus.
     */
    private static void showLicense(final GazePlay gazePlay, final Translator translator) {
        final TextArea text = new TextArea(MenuUtils.licenseText());
        text.setEditable(false);
        text.setWrapText(true);
        text.setPrefSize(720, 480);
        text.getStyleClass().add("gp-license");
        final VBox content = new VBox(text);
        content.setPadding(new Insets(16, 24, 24, 24));

        final Stage dialog = new Stage();
        dialog.initOwner(gazePlay.getPrimaryStage());
        MenuDialog.undecorate(dialog);
        dialog.setTitle(translator.translate("License"));
        dialog.setScene(MenuDialog.createScene(dialog, content, translator.translate("Close"), dialog::close));
        CssUtil.setPreferredStylesheets(ActiveConfigurationContext.getInstance(), dialog.getScene());
        dialog.show();
    }
}
