package net.gazeplay.games.follow;

import lombok.Getter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The maze of a level of "Suivre le chemin", drawn at random from a seed (decisions of the maintainer of 1/12/2026): a
 * perfect maze dug from the box in the middle, where the boy starts; the ruby in a corner reached by one passage only,
 * closed by the door; the keys far enough from the start, at the end of blind alleys when there are enough of them; their
 * colors and the right key (the color of the door). Level 1 and 2 have a few loops more, never around the ruby; in
 * the open maze ({@link FollowVersion#OPEN}, "Suivre le chemin" since 7/12/2026), more than half of the walls are taken
 * away. The same
 * seed always gives the same maze, written in session.json with everything it holds ({@link #plan()}).
 * <p>
 * Everything is in pixels of the screen of 1280 × 720 the game is drawn in: the maze is centered under the label of the
 * level, above the band of the touch buttons (from 68 to 632 pixels high since 7/12/2026).
 */
public final class FollowMaze {

    /**
     * A box of the maze.
     */
    public record Cell(int column, int line) {
    }

    /**
     * A key: its box and its color.
     */
    public record Key(Cell cell, FollowKeyColor color) {
    }

    static final double TOP = 68;
    /**
     * Down to the band kept at the bottom for the gear of the touch buttons (7/12/2026; before, from 84 to 700).
     */
    static final double HEIGHT_AVAILABLE = net.gazeplay.games.session.TouchButtons.BAND_TOP - TOP;
    static final double SCREEN_WIDTH = 1280;

    @Getter
    private final FollowLevel level;
    @Getter
    private final FollowVersion version;
    @Getter
    private final long seed;
    @Getter
    private final int columns;
    @Getter
    private final int lines;
    @Getter
    private final double box;
    @Getter
    private final double left;
    @Getter
    private final double top;
    /**
     * In pixels: the thickness of the walls.
     */
    @Getter
    private final double wallThickness;

    /**
     * Whether the wall on the right of a box, and the one under it, is open.
     */
    private final boolean[][] rightOpen;
    private final boolean[][] downOpen;

    @Getter
    private Cell start;
    @Getter
    private Cell ruby;
    /**
     * The box in front of the door, the only one from which the ruby can be reached.
     */
    @Getter
    private Cell doorFront;
    @Getter
    private List<Key> keys = List.of();
    @Getter
    private FollowKeyColor rightKey;

    /**
     * The walls (left, top, width, height), each a little longer than its edge: no gap at the corners.
     */
    @Getter
    private final List<double[]> walls = new ArrayList<>();
    /**
     * The door, drawn on the edge between the ruby and the box in front of it (left, top, width, height), and the same
     * edge, its whole length, as a wall while the door is closed.
     */
    @Getter
    private double[] door;
    private double[] doorWall;

    private FollowMaze(final FollowLevel level, final FollowVersion version, final long seed) {
        this.level = level;
        this.version = version;
        this.seed = seed;
        this.columns = level.getColumns();
        this.lines = level.getLines();
        this.box = level.getBox();
        this.left = (SCREEN_WIDTH - columns * box) / 2;
        this.top = TOP + (HEIGHT_AVAILABLE - lines * box) / 2;
        this.wallThickness = Math.max(8, box * 0.11);
        this.rightOpen = new boolean[lines][columns];
        this.downOpen = new boolean[lines][columns];
    }

    /**
     * @return the maze of a level drawn from a seed (always the same for the same seed)
     */
    public static FollowMaze generate(final FollowLevel level, final long seed) {
        return generate(level, FollowVersion.MAZE, seed);
    }

    /**
     * @return the maze of a level of a version of the game drawn from a seed (always the same for the same seed)
     */
    public static FollowMaze generate(final FollowLevel level, final FollowVersion version, final long seed) {
        final Random random = new Random(seed);
        while (true) {
            final FollowMaze maze = new FollowMaze(level, version, seed);
            if (maze.dig(random)) {
                maze.buildWalls();
                return maze;
            }
            // No corner at the end of a blind alley: another maze with the same draw, which goes on
        }
    }

    /**
     * Digs the maze, places the ruby, the loops and the keys.
     *
     * @return false when no corner is at the end of a blind alley (the ruby must be reached by one passage only)
     */
    private boolean dig(final Random random) {
        start = new Cell(columns / 2, lines / 2);
        final boolean[][] seen = new boolean[lines][columns];
        final ArrayDeque<Cell> stack = new ArrayDeque<>();
        stack.push(start);
        seen[start.line()][start.column()] = true;
        while (!stack.isEmpty()) {
            final Cell cell = stack.peek();
            final List<Cell> next = new ArrayList<>();
            for (final Cell neighbour : neighbours(cell)) {
                if (!seen[neighbour.line()][neighbour.column()]) {
                    next.add(neighbour);
                }
            }
            if (next.isEmpty()) {
                stack.pop();
                continue;
            }
            final Cell chosen = next.get(random.nextInt(next.size()));
            setOpen(cell, chosen, true);
            seen[chosen.line()][chosen.column()] = true;
            stack.push(chosen);
        }
        final List<Cell> corners = new ArrayList<>(List.of(new Cell(0, 0), new Cell(columns - 1, 0),
            new Cell(0, lines - 1), new Cell(columns - 1, lines - 1)));
        Collections.shuffle(corners, random);
        ruby = corners.stream().filter(corner -> links(corner).size() == 1).findFirst().orElse(null);
        if (ruby == null) {
            return false;
        }
        doorFront = links(ruby).get(0);
        addLoops(random);
        placeKeys(random);
        return true;
    }

    /**
     * Opens walls at random, never one of the ruby: loops, so that there are several ways (levels 1 and 2); in "Suivre
     * le chemin 2", a share of all the walls left, so that the person can wander.
     */
    private void addLoops(final Random random) {
        final List<Cell[]> closed = new ArrayList<>();
        for (int line = 0; line < lines; line++) {
            for (int column = 0; column < columns; column++) {
                final Cell cell = new Cell(column, line);
                for (final Cell other : new Cell[]{new Cell(column + 1, line), new Cell(column, line + 1)}) {
                    if (inside(other) && !isOpen(cell, other) && !cell.equals(ruby) && !other.equals(ruby)) {
                        closed.add(new Cell[]{cell, other});
                    }
                }
            }
        }
        Collections.shuffle(closed, random);
        final int opened = version == FollowVersion.OPEN ? (int) (closed.size() * level.getOpenShare())
            : level.getLoops();
        for (int i = 0; i < Math.min(opened, closed.size()); i++) {
            setOpen(closed.get(i)[0], closed.get(i)[1], true);
        }
    }

    /**
     * Places the keys: far enough from the start (a third of the longest way at least, never next to it), at the end of
     * blind alleys when there are enough of them, as spread out as possible; then their colors and the right key.
     */
    private void placeKeys(final Random random) {
        final Map<Cell, Integer> distances = distancesFrom(start);
        final int longest = distances.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        final int far = Math.max(4, longest / 3);
        final List<Cell> banned = new ArrayList<>(neighbours(start));
        banned.addAll(List.of(start, ruby, doorFront));
        final List<Cell> candidates = new ArrayList<>();
        final List<Cell> others = new ArrayList<>();
        for (final Cell cell : allCells()) {
            if (banned.contains(cell) || distances.getOrDefault(cell, 0) < far) {
                continue;
            }
            (links(cell).size() == 1 ? candidates : others).add(cell);
        }
        if (candidates.size() < level.getKeys()) {
            candidates.addAll(others);
        }
        final List<Cell> chosen = new ArrayList<>();
        chosen.add(candidates.get(random.nextInt(candidates.size())));
        while (chosen.size() < level.getKeys()) {
            Cell best = null;
            int bestDistance = -1;
            for (final Cell cell : candidates) {
                if (chosen.contains(cell)) {
                    continue;
                }
                int nearest = Integer.MAX_VALUE;
                for (final Cell other : chosen) {
                    nearest = Math.min(nearest, Math.abs(cell.column() - other.column())
                        + Math.abs(cell.line() - other.line()));
                }
                if (nearest > bestDistance) {
                    bestDistance = nearest;
                    best = cell;
                }
            }
            chosen.add(best);
        }
        final List<FollowKeyColor> colors = new ArrayList<>(Arrays.asList(FollowKeyColor.values()));
        Collections.shuffle(colors, random);
        final List<Key> placed = new ArrayList<>();
        for (int i = 0; i < chosen.size(); i++) {
            placed.add(new Key(chosen.get(i), colors.get(i)));
        }
        keys = List.copyOf(placed);
        rightKey = keys.get(random.nextInt(keys.size())).color();
    }

    /**
     * The walls of the closed edges and of the border, and the door.
     */
    private void buildWalls() {
        final double half = wallThickness / 2;
        for (int line = 0; line < lines; line++) {
            for (int column = 0; column < columns; column++) {
                final double x = left + column * box;
                final double y = top + line * box;
                if (column + 1 < columns && !rightOpen[line][column]) {
                    walls.add(new double[]{x + box - half, y - half, wallThickness, box + wallThickness});
                }
                if (line + 1 < lines && !downOpen[line][column]) {
                    walls.add(new double[]{x - half, y + box - half, box + wallThickness, wallThickness});
                }
            }
        }
        final double width = columns * box;
        final double height = lines * box;
        walls.add(new double[]{left - half, top - half, width + wallThickness, wallThickness});
        walls.add(new double[]{left - half, top + height - half, width + wallThickness, wallThickness});
        walls.add(new double[]{left - half, top - half, wallThickness, height + wallThickness});
        walls.add(new double[]{left + width - half, top - half, wallThickness, height + wallThickness});

        final double centerX = getDoorX();
        final double centerY = getDoorY();
        final double thickness = box * 0.24;
        final double length = box * 0.86;
        if (isDoorVertical()) {
            door = new double[]{centerX - thickness / 2, centerY - length / 2, thickness, length};
            doorWall = new double[]{centerX - thickness / 2, centerY - box / 2, thickness, box};
        } else {
            door = new double[]{centerX - length / 2, centerY - thickness / 2, length, thickness};
            doorWall = new double[]{centerX - box / 2, centerY - thickness / 2, box, thickness};
        }
    }

    /**
     * @return whether the door stands upright (the ruby on the left or on the right of the box in front of it)
     */
    public boolean isDoorVertical() {
        return ruby.line() == doorFront.line();
    }

    /**
     * @return the middle of the door, on the edge between the ruby and the box in front of it
     */
    public double getDoorX() {
        return (centerX(ruby) + centerX(doorFront)) / 2;
    }

    public double getDoorY() {
        return (centerY(ruby) + centerY(doorFront)) / 2;
    }

    public double centerX(final Cell cell) {
        return left + (cell.column() + 0.5) * box;
    }

    public double centerY(final Cell cell) {
        return top + (cell.line() + 0.5) * box;
    }

    /**
     * @return the box under a point, or null out of the maze
     */
    public Cell cellAt(final double x, final double y) {
        final Cell cell = new Cell((int) Math.floor((x - left) / box), (int) Math.floor((y - top) / box));
        return inside(cell) ? cell : null;
    }

    /**
     * @return whether a disc of the given radius, centered on a point, touches no wall (nor the door while it is closed)
     */
    public boolean fits(final double x, final double y, final double radius, final boolean doorClosed) {
        if (cellAt(x, y) == null) {
            return false;
        }
        for (final double[] wall : walls) {
            if (touches(x, y, radius, wall)) {
                return false;
            }
        }
        return !doorClosed || !touches(x, y, radius, doorWall);
    }

    /**
     * @return whether a point is on a wall, or out of the maze
     */
    public boolean isWall(final double x, final double y) {
        if (cellAt(x, y) == null) {
            return true;
        }
        for (final double[] wall : walls) {
            if (touches(x, y, 0.001, wall)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return how far a point is from the door (0 on it)
     */
    public double distanceToDoor(final double x, final double y) {
        final double nearestX = Math.max(door[0], Math.min(x, door[0] + door[2]));
        final double nearestY = Math.max(door[1], Math.min(y, door[1] + door[3]));
        return Math.hypot(x - nearestX, y - nearestY);
    }

    private static boolean touches(final double x, final double y, final double radius, final double[] rectangle) {
        final double nearestX = Math.max(rectangle[0], Math.min(x, rectangle[0] + rectangle[2]));
        final double nearestY = Math.max(rectangle[1], Math.min(y, rectangle[1] + rectangle[3]));
        final double dx = x - nearestX;
        final double dy = y - nearestY;
        return dx * dx + dy * dy < radius * radius;
    }

    // --- The boxes and their passages ---

    public boolean inside(final Cell cell) {
        return cell.column() >= 0 && cell.column() < columns && cell.line() >= 0 && cell.line() < lines;
    }

    public List<Cell> neighbours(final Cell cell) {
        final List<Cell> result = new ArrayList<>(4);
        for (final int[] move : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            final Cell other = new Cell(cell.column() + move[0], cell.line() + move[1]);
            if (inside(other)) {
                result.add(other);
            }
        }
        return result;
    }

    /**
     * @return the boxes reached from a box without crossing a wall
     */
    public List<Cell> links(final Cell cell) {
        final List<Cell> result = new ArrayList<>(4);
        for (final Cell other : neighbours(cell)) {
            if (isOpen(cell, other)) {
                result.add(other);
            }
        }
        return result;
    }

    /**
     * @return whether two boxes side by side are joined by a passage
     */
    public boolean isOpen(final Cell a, final Cell b) {
        if (a.line() == b.line() && Math.abs(a.column() - b.column()) == 1) {
            return rightOpen[a.line()][Math.min(a.column(), b.column())];
        }
        if (a.column() == b.column() && Math.abs(a.line() - b.line()) == 1) {
            return downOpen[Math.min(a.line(), b.line())][a.column()];
        }
        return false;
    }

    private void setOpen(final Cell a, final Cell b, final boolean open) {
        if (a.line() == b.line()) {
            rightOpen[a.line()][Math.min(a.column(), b.column())] = open;
        } else {
            downOpen[Math.min(a.line(), b.line())][a.column()] = open;
        }
    }

    public List<Cell> allCells() {
        final List<Cell> cells = new ArrayList<>(columns * lines);
        for (int line = 0; line < lines; line++) {
            for (int column = 0; column < columns; column++) {
                cells.add(new Cell(column, line));
            }
        }
        return cells;
    }

    /**
     * @return the shortest way between two boxes, both included (empty when there is none), through the door
     */
    public List<Cell> path(final Cell from, final Cell to) {
        final Map<Cell, Cell> previous = new HashMap<>();
        previous.put(from, from);
        final ArrayDeque<Cell> queue = new ArrayDeque<>();
        queue.add(from);
        while (!queue.isEmpty() && !previous.containsKey(to)) {
            final Cell cell = queue.poll();
            for (final Cell next : links(cell)) {
                if (previous.putIfAbsent(next, cell) == null) {
                    queue.add(next);
                }
            }
        }
        if (!previous.containsKey(to)) {
            return List.of();
        }
        final List<Cell> way = new ArrayList<>();
        for (Cell cell = to; !cell.equals(from); cell = previous.get(cell)) {
            way.add(cell);
        }
        way.add(from);
        Collections.reverse(way);
        return way;
    }

    /**
     * @return the number of steps from a box to each box it reaches
     */
    private Map<Cell, Integer> distancesFrom(final Cell from) {
        final Map<Cell, Integer> distances = new HashMap<>();
        distances.put(from, 0);
        final ArrayDeque<Cell> queue = new ArrayDeque<>();
        queue.add(from);
        while (!queue.isEmpty()) {
            final Cell cell = queue.poll();
            for (final Cell next : links(cell)) {
                if (!distances.containsKey(next)) {
                    distances.put(next, distances.get(cell) + 1);
                    queue.add(next);
                }
            }
        }
        return distances;
    }

    /**
     * @return the plan played, for session.json (decision of the maintainer of 1/12/2026: the analysis and the replay):
     *   the seed, the grid, the start, the ruby, the door, the keys and the right one, and every passage between two
     *   boxes; the boxes are given as [column, line], from 0, from the top left corner
     */
    public Map<String, Object> plan() {
        final Map<String, Object> plan = new LinkedHashMap<>();
        plan.put("graine", seed);
        plan.put("version", version == FollowVersion.OPEN ? "ouvert" : "labyrinthe");
        plan.put("colonnes", columns);
        plan.put("lignes", lines);
        plan.put("tailleCasePx", box);
        plan.put("gauchePx", left);
        plan.put("hautPx", top);
        plan.put("depart", List.of(start.column(), start.line()));
        plan.put("rubis", List.of(ruby.column(), ruby.line()));
        plan.put("devantLaPorte", List.of(doorFront.column(), doorFront.line()));
        plan.put("bonneCle", rightKey.getResultsName());
        final List<Map<String, Object>> keyList = new ArrayList<>();
        for (final Key key : keys) {
            final Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("couleur", key.color().getResultsName());
            entry.put("case", List.of(key.cell().column(), key.cell().line()));
            entry.put("bonne", key.color() == rightKey);
            keyList.add(entry);
        }
        plan.put("cles", keyList);
        final List<List<Integer>> passages = new ArrayList<>();
        for (int line = 0; line < lines; line++) {
            for (int column = 0; column < columns; column++) {
                if (column + 1 < columns && rightOpen[line][column]) {
                    passages.add(List.of(column, line, column + 1, line));
                }
                if (line + 1 < lines && downOpen[line][column]) {
                    passages.add(List.of(column, line, column, line + 1));
                }
            }
        }
        plan.put("passages", passages);
        return plan;
    }
}
