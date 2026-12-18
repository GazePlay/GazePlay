package net.gazeplay.commons.utils.stats;

import net.gazeplay.commons.utils.FixationPoint;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Versions of replayData.json. Two versions only (decision of the maintainer, 20/11/2026): version 1, written by the
 * published versions of GazePlay up to 1.11 (no "formatVersion"), and version 6, written by GazePlay Learning 2.0
 * ("formatVersion": 6). The numbers 2 to 5 were steps of the development, written only by beta versions whose files
 * are not kept; version 6 includes all their changes. The files are never rewritten: a reader must look at
 * "formatVersion" to interpret them. Differences of version 6 (see docs/suivi/MODERNIZATION.md, steps 2i, 2v, 2aj, 2ap, 2aq):
 * <ul>
 * <li>"coordinatesAndTimeStamp" only holds the samples of the round (version 1: also the previous rounds, R5), and
 * the mouse samples are the movements only (version 1: also the button events, R1);</li>
 * <li>"fixationSequence": "x" is the horizontal and "y" the vertical coordinate (version 1: swapped, R11), and the
 * durations are those of the fixations (version 1: twice the time elapsed, R2);</li>
 * <li>the "time" of the gaze samples of "coordinatesAndTimeStamp", and the "timeGaze" (hence the durations) of the
 * gaze fixation sequence, are the times the samples were acquired, not the times they were handled on the JavaFX
 * thread (version 1: samples queued while this thread was busy got the same time, and a later one). Each source
 * ("gaze", "mouse") stays in increasing time order, but a mouse sample can precede a gaze sample of a slightly earlier
 * time in the array;</li>
 * <li>the gaze samples of a Tobii eye tracker are the new measures only (version 1: the position read every 10 ms,
 * repeated when the eye tracker had sent nothing new, about 70 % of the samples with an Eye Tracker 5, R6): about 3
 * times fewer gaze samples in "coordinatesAndTimeStamp" and in the gaze heatmaps, whose values are lower in
 * proportion;</li>
 * <li>in the other files of the round, the heatmaps (heatmap.csv and metricsMouseAndGaze.png, mouse and gaze
 * together) are also written for each source, a heatmap and a metrics image of the gaze and of the mouse (version
 * 1: the matrix of both sources in every file, R1), and always have 400 columns, cells of width / 400 pixels of the scene
 * (version 1: width / 200 when the JVM had less than 1 GiB of memory, R7);</li>
 * <li>"statsNbMistakes" is the number of mistakes of the round: 0 for a game that counts the mistakes when there is
 * none, -1 only for a game that does not count them (version 1: N mistakes were written N - 1, -1 for none, 0 for
 * one, R14; a reader of a file of version 1 must add 1 to a value of 0 or more, except for the former "Apprends les
 * Maths", which counted right; -1 means no mistake, or a game that did not count them);</li>
 * <li>the time spent with the menu of the game screen open (Esc) is not counted in the durations. "lifeCycle" has
 * "menuDuration", the time spent in the menu between "startTime" and "stopTime" (times of the clock): the duration of
 * the game is "stopTime" - "startTime" - "menuDuration". The durations of the rounds ("roundsDurationReport":
 * "totalAdditiveDuration", "durationBetweenGoals") do not include the menu time. The "time" of the samples (in ms since
 * "gameStartedTime") and the "timeGaze" of the fixations (times of the clock) go on during the menu: nothing is recorded
 * while it is open, which leaves a gap.
 * In version 1, the durations included the time spent in the menu, which cannot be known afterwards.</li>
 * <li>(23/11/2026, keys added to version 6 before its publication, maintainer's decision) "settings" holds the settings
 * the game started with: "fixationLength" and "selectionDelay" in ms, "inputMode" ("mouse_control", "tobii",
 * "tobii_and_mouse"), "movingFixationKept", "animationSpeedRatio" (a setting changed during the game in the menu is not
 * followed). "selectionDelays" lists the delays before a selection of the round, each its "start" and "end" in ms since
 * "gameStartedTime", like the "time" of the samples: nothing could be chosen meanwhile, though the samples are
 * recorded. A file
 * of version 1 has neither key, nor the delays, which were then only run at the start of 3 games.</li>
 * <li>(3/12/2026, key added to version 6 before its publication, maintainer's decision, after the pause of the game by
 * the menu) "menuPeriods" lists the openings of the menu (Esc) during the round, each its "start" and "end" in ms since
 * "gameStartedTime", like the "time" of the samples: the game was paused meanwhile (its animations, its sounds, its
 * fixations left), and its replay pauses it at the same moments. A file without the key (version 1, or version 6 written
 * before) is replayed without pause, as before.</li>
 * <li>(4/12/2026, change of version 6 before its publication, maintainer's decision) only the sources of the inputs of
 * the game ("inputMode") are recorded and written: with "mouse_control", the mouse alone (samples "mouse",
 * heatmapMouse.csv, metricsMouse.png); with "tobii", the gaze alone (samples "gaze", heatmapGaze.csv, metricsGaze.png),
 * the mouse moved by someone else no longer recorded; with "tobii_and_mouse", both, and metricsMouseAndGaze.png.
 * heatmap.csv is always written, with the sources recorded. Before, both sources were recorded in every mode, and the
 * three images and the heatmaps of both sources always written, those of a source not used empty (an empty heatmap has
 * no legend any more). Version 1 recorded both sources in every mode.</li>
 * <li>(18/12/2026, maintainer's decision, before the publication of version 6) heatmap*.csv and screenshot.png are only
 * written with the setting "full results" of the games, off by default: this file does not change, and the heatmaps can
 * be computed again from its samples. Version 1 always wrote them.</li>
 * </ul>
 * <p>
 * In memory, {@link FixationPoint} keeps the convention of version 1 (Y in "x", X in "y"), which the drawing code
 * relies on: the conversion happens when the file is written and read.
 */
public final class ReplayDataFormat {

    /**
     * Version written in the new files.
     */
    public static final int CURRENT_VERSION = 6;

    /**
     * Version of the files written without "formatVersion".
     */
    public static final int LEGACY_VERSION = 1;

    private ReplayDataFormat() {
    }

    /**
     * @param formatVersion the "formatVersion" of a file, null when absent
     * @return the version of the file
     */
    public static int versionOf(final Integer formatVersion) {
        return formatVersion == null ? LEGACY_VERSION : formatVersion;
    }

    /**
     * @return the sequences as written in a file of the current version
     */
    static List<LinkedList<FixationPoint>> toFile(final List<LinkedList<FixationPoint>> inMemory) {
        return swapCoordinates(inMemory);
    }

    /**
     * @return the sequences read from a file of the given version, in the convention used in memory; null when the file
     *   has none, as the replay received before this conversion existed (an empty list would change the replay)
     */
    public static ArrayList<LinkedList<FixationPoint>> fromFile(
        final int version, final List<LinkedList<FixationPoint>> inFile) {
        if (inFile == null) {
            return null;
        }
        return version >= 2 ? swapCoordinates(inFile) : new ArrayList<>(inFile);
    }

    /**
     * @return copies of the sequences whose points have their x and y swapped (R11: in memory, x holds Y and y holds X)
     */
    private static ArrayList<LinkedList<FixationPoint>> swapCoordinates(final List<LinkedList<FixationPoint>> sequences) {
        final ArrayList<LinkedList<FixationPoint>> result = new ArrayList<>();
        for (final LinkedList<FixationPoint> sequence : sequences) {
            final LinkedList<FixationPoint> swapped = new LinkedList<>();
            for (final FixationPoint point : sequence) {
                swapped.add(new FixationPoint(point.getTimeGaze(), point.getGazeDuration(), point.getY(), point.getX()));
            }
            result.add(swapped);
        }
        return result;
    }
}
