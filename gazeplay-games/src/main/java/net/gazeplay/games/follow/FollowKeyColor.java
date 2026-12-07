package net.gazeplay.games.follow;

import javafx.scene.paint.Color;
import lombok.Getter;

/**
 * The colors of the keys of "Suivre le chemin": red, blue, green, black and yellow, plainer to see (client's request of
 * 7/12/2026, in place of yellow, orange, blue, purple and black); they still differ by their lightness too.
 */
@Getter
public enum FollowKeyColor {
    RED("rouge", "#D62828"),
    BLUE("bleue", "#1F63D6"),
    GREEN("verte", "#2E9E46"),
    BLACK("noire", "#1B2230"),
    YELLOW("jaune", "#F5C518");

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
