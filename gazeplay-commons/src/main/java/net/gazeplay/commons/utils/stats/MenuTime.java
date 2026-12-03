package net.gazeplay.commons.utils.stats;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongSupplier;

/**
 * The time spent with the menu of the game screen (Esc) open. Since the format 6 of the results (17/11/2026, decision
 * of the maintainer), it is not counted in the durations: the durations of the rounds are measured on a clock that
 * stops while the menu is open ({@link #gameClock()}), and the duration of the game is its stop minus its start minus
 * the time spent in the menu ({@link LifeCycle}).
 * <p>
 * Static on purpose, as the state of the menu in {@link Stats}: one game per JVM, and the menu belongs to the game
 * screen, built before the games create their statistics.
 */
public final class MenuTime {

    private static final Object LOCK = new Object();

    private static LongSupplier clock = System::currentTimeMillis;

    /**
     * When the menu was opened, or -1 while it is closed.
     */
    private static long openedAt = -1;

    /**
     * Time spent in the menu before its current opening, in ms.
     */
    private static long closedTotal = 0;

    /**
     * The openings of the menu over, each its opening and its closing (times of the clock), written in the results so
     * that the replay pauses the game at the same moments (3/12/2026, after D8).
     */
    private static final List<long[]> PERIODS = new ArrayList<>();

    private MenuTime() {
    }

    /**
     * Follows the opening and closing of the menu.
     */
    static void setOpen(final boolean open) {
        synchronized (LOCK) {
            final long now = clock.getAsLong();
            if (open && openedAt < 0) {
                openedAt = now;
            } else if (!open && openedAt >= 0) {
                closedTotal += now - openedAt;
                PERIODS.add(new long[]{openedAt, now});
                openedAt = -1;
            }
        }
    }

    /**
     * @return the time spent in the menu since the start of the JVM, the current opening included, in ms
     */
    public static long total() {
        synchronized (LOCK) {
            return closedTotal + (openedAt >= 0 ? clock.getAsLong() - openedAt : 0);
        }
    }

    /**
     * @return a time in ms that does not move while the menu is open: the difference of two of its values is the time
     *   spent playing between them
     */
    public static long gameClock() {
        synchronized (LOCK) {
            return clock.getAsLong() - total();
        }
    }

    /**
     * @return the openings of the menu between two times (those of a round), cut at these times, each its opening and
     *   its closing; an opening not closed yet ends at {@code to}
     */
    public static List<long[]> between(final long from, final long to) {
        synchronized (LOCK) {
            final List<long[]> all = new ArrayList<>(PERIODS);
            if (openedAt >= 0) {
                all.add(new long[]{openedAt, to});
            }
            final List<long[]> result = new ArrayList<>();
            for (final long[] period : all) {
                final long start = Math.max(from, period[0]);
                final long end = Math.min(to, period[1]);
                if (end > start) {
                    result.add(new long[]{start, end});
                }
            }
            return result;
        }
    }

    /**
     * Replaces the clock and forgets the time spent in the menu (tests only).
     */
    static void resetForTests(final LongSupplier testClock) {
        synchronized (LOCK) {
            clock = testClock;
            openedAt = -1;
            closedTotal = 0;
            PERIODS.clear();
        }
    }
}
