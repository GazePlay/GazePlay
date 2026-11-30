package net.gazeplay.commons.utils.screen;

import javafx.geometry.Dimension2D;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;

import java.util.function.Supplier;

/**
 * Gives the size, in pixels, of the screen given by another supplier (e.g. the screen showing GazePlay).
 */
public class ScreenDimensionSupplier implements Supplier<Dimension2D> {

    private final Supplier<Screen> screenSupplier;

    /**
     * @param screenSupplier the screen whose size is given (the one of the window of GazePlay)
     */
    public ScreenDimensionSupplier(Supplier<Screen> screenSupplier) {
        this.screenSupplier = screenSupplier;
    }

    @Override
    public Dimension2D get() {
        Screen screen = screenSupplier.get();
        Rectangle2D bounds = screen.getBounds();
        return new Dimension2D(bounds.getWidth(), bounds.getHeight());
    }
}
