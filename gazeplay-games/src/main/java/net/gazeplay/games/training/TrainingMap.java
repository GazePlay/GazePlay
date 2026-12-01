package net.gazeplay.games.training;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * The floor of a step of "Entraînement" with the key to move (steps 2 and 3), on a grid of 32 × 18 boxes of 40 pixels
 * over the screen of 1280 × 720 pixels the game is drawn in (then scaled to the real screen). Everything that is not
 * floor is a wall. The layouts are those of the former game of the branch emmanuel (2024), validated on the mockups of
 * 1/12/2026: a straight corridor (step 2), then the same corridor cut by a wall to go round by a passage below (step 3).
 */
public final class TrainingMap {

    /**
     * In pixels of the screen of 1280 × 720: the side of a box.
     */
    public static final double BOX = 40;
    public static final int COLUMNS = 32;
    public static final int LINES = 18;

    private final boolean[][] floor = new boolean[LINES][COLUMNS];

    /**
     * The rectangles of floor, in pixels of the screen of 1280 × 720 (left, top, width, height), to draw them in one
     * piece each.
     */
    @Getter
    private final List<double[]> areas = new ArrayList<>();

    /**
     * Where the key starts and where the lock is, in pixels of the screen of 1280 × 720.
     */
    @Getter
    private final double startX;
    @Getter
    private final double startY;
    @Getter
    private final double lockX;
    @Getter
    private final double lockY;

    private TrainingMap(final double startX, final double startY, final double lockX, final double lockY) {
        this.startX = startX;
        this.startY = startY;
        this.lockX = lockX;
        this.lockY = lockY;
    }

    /**
     * @return the corridor of step 2: 5 boxes high (lines 6 to 10), from column 2 to column 29
     */
    public static TrainingMap straight() {
        final TrainingMap map = new TrainingMap(170, 340, 1110, 340);
        map.open(6, 10, 2, 29);
        return map;
    }

    /**
     * @return the corridor of step 3: the same corridor, higher (lines 5 to 9), cut by a wall (columns 14 to 16); a
     *   passage below (lines 10 to 14, columns 10 to 20) goes round it, 4 boxes wide on each side of the wall
     */
    public static TrainingMap detour() {
        final TrainingMap map = new TrainingMap(170, 300, 1110, 300);
        map.open(5, 9, 2, 13);
        map.open(5, 9, 17, 29);
        map.open(10, 14, 10, 20);
        return map;
    }

    /**
     * Makes floor of the boxes of the lines and columns given (included).
     */
    private void open(final int firstLine, final int lastLine, final int firstColumn, final int lastColumn) {
        areas.add(new double[]{firstColumn * BOX, firstLine * BOX, (lastColumn - firstColumn + 1) * BOX,
            (lastLine - firstLine + 1) * BOX});
        for (int line = firstLine; line <= lastLine; line++) {
            for (int column = firstColumn; column <= lastColumn; column++) {
                floor[line][column] = true;
            }
        }
    }

    /**
     * @return whether a box is floor; out of the grid, a wall
     */
    public boolean isFloor(final int line, final int column) {
        return line >= 0 && line < LINES && column >= 0 && column < COLUMNS && floor[line][column];
    }

    /**
     * @return whether a disc of the given radius, centered on a point, touches no wall
     */
    public boolean fits(final double x, final double y, final double radius) {
        final int firstColumn = (int) Math.floor((x - radius) / BOX);
        final int lastColumn = (int) Math.floor((x + radius) / BOX);
        final int firstLine = (int) Math.floor((y - radius) / BOX);
        final int lastLine = (int) Math.floor((y + radius) / BOX);
        for (int line = firstLine; line <= lastLine; line++) {
            for (int column = firstColumn; column <= lastColumn; column++) {
                if (!isFloor(line, column) && touches(x, y, radius, column * BOX, line * BOX)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * @return whether a disc touches the box whose top left corner is given (the edge itself does not count)
     */
    private static boolean touches(final double x, final double y, final double radius, final double left,
                                   final double top) {
        final double nearestX = Math.max(left, Math.min(x, left + BOX));
        final double nearestY = Math.max(top, Math.min(y, top + BOX));
        final double dx = x - nearestX;
        final double dy = y - nearestY;
        return dx * dx + dy * dy < radius * radius;
    }
}
