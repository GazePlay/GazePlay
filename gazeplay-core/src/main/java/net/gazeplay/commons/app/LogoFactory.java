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
     * @return the static logo, which follows the size of the window: in half of its width and a tenth of its height.
     *   Bound, not listened to: a binding holds the window weakly, a listener held the logo, and through it its whole
     *   screen (profiles, choice of the mode), for as long as the window (4/12/2026)
     */
    public Node createLogoStatic(Stage stage) {
        final Image logoImage = new Image(staticLogoImagePath);
        final ImageView logoView = new ImageView(logoImage);
        logoView.setPreserveRatio(true);
        logoView.fitWidthProperty().bind(stage.widthProperty().multiply(0.5d));
        logoView.fitHeightProperty().bind(stage.heightProperty().multiply(0.1d));        return logoView;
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

}
