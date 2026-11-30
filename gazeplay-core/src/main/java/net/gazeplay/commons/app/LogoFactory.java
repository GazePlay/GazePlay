package net.gazeplay.commons.app;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import lombok.Getter;

/**
 * Creates the logo shown at the top of the main screens: the static image of GazePlay Learning (the animated letters
 * of the former versions were removed on 30/11/2026, used by no screen any more).
 */
public class LogoFactory {

    @Getter
    private static final LogoFactory instance = new LogoFactory();

    /**
     * GAZE PLAY and its mascot, with "Learning" below (October 2026). The word is written with the Fredoka font
     * (SIL Open Font License 1.1); the images are built by outils/logo/make_logo.py.
     */
    final static String staticLogoImagePath = "data/common/images/logos/gazeplay-learning-top-logo.png";

    /**
     * @return the static logo, which follows the size of the window
     */
    public Node createLogoStatic(Stage stage) {
        final Image logoImage = new Image(staticLogoImagePath);
        final ImageView logoView = new ImageView(logoImage);
        logoView.setPreserveRatio(true);
        fitStaticLogo(logoView, stage);

        stage.heightProperty().addListener((observable, oldValue, newValue) -> {
            fitStaticLogo(logoView, stage);
        });

        return logoView;
    }

    /**
     * @return the static logo at a fixed height, e.g. in the top bar of a menu
     */
    public Node createLogoStatic(double height) {
        final ImageView logoView = new ImageView(new Image(staticLogoImagePath));
        logoView.setPreserveRatio(true);
        logoView.setSmooth(true);
        logoView.setFitHeight(height);
        return logoView;
    }

    /**
     * Fits the logo in half of the width and a tenth of the height of the window.
     */
    private static void fitStaticLogo(ImageView logoView, Stage stage) {
        final double preferredWidth = stage.getWidth() * 0.5d;
        final double preferredHeight = stage.getHeight() * 0.1d;
        logoView.setFitHeight(preferredHeight);
        logoView.setFitWidth(preferredWidth);

    }

}
