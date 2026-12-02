package net.gazeplay.commons.app;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import lombok.Getter;

/**
 * Creates the title shown at the top of the menu: "GazePlay Emmanuel", written (decision of the maintainer of 2/12/2026:
 * the image of GAZE PLAY Learning with its mascot did not suit elderly people). Its look is in menus.css (gp-logo).
 */
public class LogoFactory {

    @Getter
    private static final LogoFactory instance = new LogoFactory();

    static final String NAME = "GazePlay";
    static final String PROJECT = "Emmanuel";

    /**
     * @return the title, its text of the given height (in pixels)
     */
    public HBox createLogoStatic(final double height) {
        final Label name = new Label(NAME);
        final Label project = new Label(PROJECT);
        name.getStyleClass().add("gp-logo-name");
        project.getStyleClass().add("gp-logo-project");
        // The size of the letters: about two thirds of the height given
        final String size = "-fx-font-size: " + Math.round(height * 0.55) + "px;";
        name.setStyle(size);
        project.setStyle(size);
        final HBox logo = new HBox(height * 0.18, name, project);
        logo.getStyleClass().add("gp-logo");
        logo.setAlignment(Pos.BASELINE_LEFT);
        return logo;
    }
}
