package net.gazeplay.commons.utils.screen;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;

import java.util.function.Supplier;

/**
 * Gives the position, in the desktop, of the top left corner of the screen given by another supplier: not (0, 0) for a
 * second screen.
 */
public class ScreenPositionSupplier implements Supplier<Point2D> {

    private final Supplier<Screen> screenSupplier;

    /**
     * @param screenSupplier the screen whose position is given (the one of the window of GazePlay)
     */
    public ScreenPositionSupplier(Supplier<Screen> screenSupplier) {
        this.screenSupplier = screenSupplier;
    }

    @Override
    public Point2D get() {
        Screen screen = screenSupplier.get();
        Rectangle2D bounds = screen.getBounds();
        return new Point2D(bounds.getMinX(), bounds.getMinY());
    }
}
