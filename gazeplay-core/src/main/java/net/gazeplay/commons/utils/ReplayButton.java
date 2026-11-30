package net.gazeplay.commons.utils;

import javafx.geometry.Dimension2D;

/**
 * Button opening the replay of a game.
 */
public class ReplayButton extends CustomButton {

    /**
     * @param screenDimension the size of the screen, from which the size of the button is computed
     */
    public ReplayButton(Dimension2D screenDimension) {
        super("data/common/images/replay_button.png", screenDimension);
    }
}
