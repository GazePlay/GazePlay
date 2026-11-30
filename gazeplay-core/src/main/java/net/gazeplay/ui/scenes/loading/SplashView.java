package net.gazeplay.ui.scenes.loading;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.net.URL;
import java.util.function.DoubleSupplier;

/**
 * The loading screen of the start drawn by JavaFX (point A11 of 30/11/2026): it takes the place of the image shown by
 * Java ({@code outils/ressources/make_splash.py}) as soon as JavaFX runs, at the same place and with the same look, because
 * an animated image of Java was jerky while the application was loading; its image is now still, this window animates it
 * from the moment it is shown. 640 x 400, in the colors of the image
 * (not those of the theme: the two must look the same), in French as the image.
 */
public class SplashView extends VBox {

    public static final double WIDTH = 640;

    public static final double HEIGHT = 400;

    /**
     * The background of the image of Java (#FFF7EE, the one of the menus), also the one of the window from its first frame.
     */
    public static final Color BACKGROUND = Color.web("#FFF7EE");

    static final String FONT = "data/fonts/Fredoka-SemiBold.ttf";

    private final BibouleDots animation = new BibouleDots(1);

    /**
     * Creates the screen: the logo, the animation of the Biboule and "Chargement en cours…", animated once started.
     */
    public SplashView() {
        super(18);
        setAlignment(Pos.CENTER);
        setMinSize(WIDTH, HEIGHT);
        setPrefSize(WIDTH, HEIGHT);
        setMaxSize(WIDTH, HEIGHT);
        setBackground(new Background(new BackgroundFill(BACKGROUND, CornerRadii.EMPTY, Insets.EMPTY)));
        setBorder(new Border(new BorderStroke(Color.web("#F0DFCB"), BorderStrokeStyle.SOLID, CornerRadii.EMPTY,
            new BorderWidths(2))));

        final ImageView logo = new ImageView(new Image(LoadingContext.LOGO));
        logo.setPreserveRatio(true);
        logo.setFitWidth(340);

        final Label loading = new Label("Chargement en cours…");
        loading.setTextFill(Color.web("#2B2118"));
        loading.setFont(font());

        getChildren().addAll(logo, animation, loading);
    }

    private static Font font() {
        final URL url = SplashView.class.getClassLoader().getResource(FONT);
        final Font font = url == null ? null : Font.loadFont(url.toExternalForm(), 29);
        return font == null ? Font.font(29) : font;
    }

    /**
     * Starts the animation, following a clock (the time since the start of the JVM, as the image of Java).
     */
    public void start(final DoubleSupplier clock) {
        animation.start(clock);
    }

    /**
     * Stops the animation.
     */
    public void stop() {
        animation.stop();
    }
}
