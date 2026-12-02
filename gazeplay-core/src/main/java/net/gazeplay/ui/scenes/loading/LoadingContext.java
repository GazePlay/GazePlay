package net.gazeplay.ui.scenes.loading;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import lombok.Getter;
import net.gazeplay.GazePlay;
import net.gazeplay.commons.app.LogoFactory;
import net.gazeplay.commons.ui.Translator;

/**
 * Screen shown by the menu while a game starts in its own JVM (point A11 of the review of 30/11/2026, screen D of the
 * mockups): the title "GazePlay Emmanuel", the name of the game (or of the evaluation), the Biboule jumping from one dot to the next
 * ({@link BibouleDots}) and "Loading the game…". The same animation as the loading screen of the start, larger: this
 * screen fills the window. Its colors are those of the theme of the menus.
 */
public class LoadingContext extends BorderPane {

    @Getter
    private final Label title;

    private final BibouleDots animation;

    /**
     * @param gameName the name of the game starting, null for none
     */
    public LoadingContext(final GazePlay gazePlay, final String gameName) {
        this(gazePlay, gameName, false);
    }

    /**
     * @param gameName   the name of the game, or of the evaluation, starting; null for none
     * @param evaluation whether an evaluation starts: "Loading the evaluation…" instead of "Loading the game…"
     */
    public LoadingContext(final GazePlay gazePlay, final String gameName, final boolean evaluation) {
        getStyleClass().addAll("gp-menu", "gp-loading");
        final Translator translator = gazePlay.getTranslator();

        // The title of the menu, written (GazePlayEmmanuel, 2/12/2026: no image of GAZE PLAY Learning)
        final HBox logo = LogoFactory.getInstance().createLogoStatic(96);
        logo.setAlignment(Pos.CENTER);
        logo.setMaxWidth(Region.USE_PREF_SIZE);

        title = new Label(gameName == null ? "" : gameName);
        title.getStyleClass().add("gp-loading-title");
        title.setVisible(gameName != null);
        title.setManaged(gameName != null);

        animation = new BibouleDots(1.5);

        final Label loading = new Label(translator.translate(evaluation ? "LoadingEvaluation" : "LoadingGame"));
        loading.getStyleClass().add("gp-loading-text");

        final VBox content = new VBox(28, logo, title, animation, loading);
        content.setAlignment(Pos.CENTER);
        setCenter(content);
        animation.start();
    }

    /**
     * Stops the animation (the game is shown).
     */
    public void stopAnimation() {
        animation.stop();
    }
}
