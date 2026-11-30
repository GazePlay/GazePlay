package net.gazeplay.games.colors;

import net.gazeplay.commons.gamevariants.generators.EnumGameVariantGenerator;

/**
 * Gives the variants of the game "Coloring" proposed in the menu: the three levels of coloring pages, and the images of
 * the user.
 */
public class ColorsGameVariantGenerator extends EnumGameVariantGenerator<ColoringVariant> {

    /**
     * Creates the generator of the variants: the three levels of coloring pages and the images of the user.
     */
    public ColorsGameVariantGenerator() {
        super(ColoringVariant.values(), ColoringVariant::getLabel);
    }
}
