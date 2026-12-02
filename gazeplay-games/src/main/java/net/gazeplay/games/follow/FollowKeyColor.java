package net.gazeplay.games.follow;

import javafx.scene.paint.Color;
import lombok.Getter;

/**
 * The colors of the keys of "Suivre le chemin" (decision of the maintainer of 1/12/2026): they also differ by their
 * lightness, not only by their hue, from the light yellow to the black.
 */
@Getter
public enum FollowKeyColor {
    YELLOW("jaune", "#F2C230"),
    ORANGE("orange", "#E8781E"),
    BLUE("bleue", "#4A90D9"),
    PURPLE("violette", "#6B3FA0"),
    BLACK("noire", "#1B2230");

    /**
     * The name of the color in the results ("la clé jaune"...).
     */
    private final String resultsName;
    private final Color color;

    FollowKeyColor(final String resultsName, final String color) {
        this.resultsName = resultsName;
        this.color = Color.web(color);
    }
}
