package net.gazeplay.games.follow;

import net.gazeplay.games.session.TouchButtons;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The mazes of "Suivre le chemin" (2/12/2026): the same seed gives the same maze; every box can be reached; the ruby is
 * in a corner behind the door only; the keys are where they must be; the boy fits in the corridors, not through the
 * closed door.
 */
class FollowMazeTest {

    @Test
    void shouldGiveTheSameMazeForTheSameSeed() {
        for (final FollowLevel level : FollowLevel.values()) {
            assertEquals(FollowMaze.generate(level, 42).plan(), FollowMaze.generate(level, 42).plan());
            assertNotEquals(FollowMaze.generate(level, 42).plan(), FollowMaze.generate(level, 43).plan());
        }
    }

    @Test
    void shouldBuildMazesThatCanBePlayed() {
        for (final FollowVersion version : FollowVersion.values()) {
            shouldBuildMazesThatCanBePlayed(version);
        }
    }

    private static void shouldBuildMazesThatCanBePlayed(final FollowVersion version) {
        for (final FollowLevel level : FollowLevel.values()) {
            for (long seed = 0; seed < 40; seed++) {
                final FollowMaze maze = FollowMaze.generate(level, version, seed);
                final String name = version + " " + level + " seed " + seed;
                // On the screen of 1280 x 720, under the label of the level, above the band of the touch buttons
                // (7/12/2026)
                assertTrue(maze.getLeft() >= 0 && maze.getLeft() + maze.getColumns() * maze.getBox() <= 1280, name);
                assertTrue(maze.getTop() >= 68
                    && maze.getTop() + maze.getLines() * maze.getBox() <= TouchButtons.BAND_TOP, name);
                assertTrue(TouchButtons.CENTER_Y - TouchButtons.RADIUS > TouchButtons.BAND_TOP, name);
                assertEquals(new FollowMaze.Cell(level.getColumns() / 2, level.getLines() / 2), maze.getStart());
                for (final FollowMaze.Cell cell : maze.allCells()) {
                    assertFalse(maze.path(maze.getStart(), cell).isEmpty(), name + " " + cell);
                }
                // The ruby: a corner, reached from the box in front of the door only
                final FollowMaze.Cell ruby = maze.getRuby();
                assertTrue((ruby.column() == 0 || ruby.column() == level.getColumns() - 1)
                    && (ruby.line() == 0 || ruby.line() == level.getLines() - 1), name);
                assertEquals(List.of(maze.getDoorFront()), maze.links(ruby), name);
                // The keys
                final List<FollowMaze.Key> keys = maze.getKeys();
                assertEquals(level.getKeys(), keys.size(), name);
                final Set<FollowMaze.Cell> cells = new HashSet<>();
                final Set<FollowKeyColor> colors = new HashSet<>();
                for (final FollowMaze.Key key : keys) {
                    cells.add(key.cell());
                    colors.add(key.color());
                    assertNotEquals(maze.getStart(), key.cell(), name);
                    assertNotEquals(ruby, key.cell(), name);
                    assertNotEquals(maze.getDoorFront(), key.cell(), name);
                    assertFalse(maze.neighbours(maze.getStart()).contains(key.cell()), name);
                }
                assertEquals(keys.size(), cells.size(), name);
                assertEquals(keys.size(), colors.size(), name);
                assertTrue(colors.contains(maze.getRightKey()), name);
                // The boy (radius: 0.3 box) fits at the start and on the keys, not through the closed door
                final double radius = maze.getBox() * 0.3;
                assertTrue(maze.fits(maze.centerX(maze.getStart()), maze.centerY(maze.getStart()), radius, true));
                for (final FollowMaze.Key key : keys) {
                    assertTrue(maze.fits(maze.centerX(key.cell()), maze.centerY(key.cell()), radius, true), name);
                }
                assertFalse(maze.fits(maze.getDoorX(), maze.getDoorY(), radius, true), name);
                assertTrue(maze.fits(maze.getDoorX(), maze.getDoorY(), radius, false), name);
                assertTrue(maze.fits(maze.centerX(ruby), maze.centerY(ruby), radius, false), name);
            }
        }
    }

    /**
     * "Suivre le chemin 2": the same seed gives the same open maze, with far fewer walls than the maze (more than half
     * of them taken away), and the version in its plan.
     */
    @Test
    void shouldOpenTheMazeOfSuivreLeChemin2() {
        for (final FollowLevel level : FollowLevel.values()) {
            for (long seed = 0; seed < 20; seed++) {
                final FollowMaze open = FollowMaze.generate(level, FollowVersion.OPEN, seed);
                assertEquals(open.plan(), FollowMaze.generate(level, FollowVersion.OPEN, seed).plan());
                final int passages = ((List<?>) open.plan().get("passages")).size();
                final int edges = level.getColumns() * (level.getLines() - 1) + level.getLines() * (level.getColumns() - 1);
                final int tree = level.getColumns() * level.getLines() - 1;
                // The walls left by the perfect maze (edges - tree), less the share taken away (the ruby keeps its own)
                assertTrue(edges - passages <= (edges - tree) * (1 - level.getOpenShare()) + 3,
                    level + " seed " + seed + ": " + (edges - passages) + " walls");
                assertEquals("ouvert", open.plan().get("version"));
            }
        }
        assertEquals("labyrinthe", FollowMaze.generate(FollowLevel.LEVEL_1, 1).plan().get("version"));
    }

    /**
     * Level 3 has no loop: exactly one way between two boxes (a tree: one passage less than the boxes).
     */
    @Test
    void shouldHaveOneWayOnlyAtLevelThree() {
        final FollowMaze maze = FollowMaze.generate(FollowLevel.LEVEL_3, 7);
        @SuppressWarnings("unchecked") final List<List<Integer>> passages =
            (List<List<Integer>>) maze.plan().get("passages");
        assertEquals(maze.getColumns() * maze.getLines() - 1, passages.size());
        final FollowMaze easy = FollowMaze.generate(FollowLevel.LEVEL_1, 7);
        @SuppressWarnings("unchecked") final List<List<Integer>> easyPassages =
            (List<List<Integer>>) easy.plan().get("passages");
        assertEquals(easy.getColumns() * easy.getLines() - 1 + FollowLevel.LEVEL_1.getLoops(), easyPassages.size());
    }

    @Test
    void shouldTellWallsAndCorridors() {
        final FollowMaze maze = FollowMaze.generate(FollowLevel.LEVEL_1, 3);
        assertFalse(maze.isWall(maze.centerX(maze.getStart()), maze.centerY(maze.getStart())));
        assertTrue(maze.isWall(maze.getLeft(), maze.getTop() + 50), "the border");
        assertTrue(maze.isWall(5, 5), "out of the maze");
        assertEquals(maze.getStart(), maze.cellAt(maze.centerX(maze.getStart()), maze.centerY(maze.getStart())));
    }
}
