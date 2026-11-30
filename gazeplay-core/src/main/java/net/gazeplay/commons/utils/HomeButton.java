package net.gazeplay.commons.utils;

import javafx.geometry.Dimension2D;

/**
 * Button going back to the menu of the games.
 */
public class HomeButton extends CustomButton {

    /**
     * @param screenDimension the size of the screen, from which the size of the button is computed
     */
    public HomeButton(Dimension2D screenDimension) {
        super("data/common/images/home-button.png", screenDimension);
    }

}
