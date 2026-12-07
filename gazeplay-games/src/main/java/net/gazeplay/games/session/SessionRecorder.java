package net.gazeplay.games.session;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * What happens during a session of a game of GazePlayEmmanuel (1/12/2026, on the model of GazePlay Eval, decision of the
 * maintainer): the screens shown, with the measures of each, the events (entries in and exits from the targets,
 * selections, keys of the examiner, menu...) and every position of the gaze or of the mouse. Without JavaFX:
 * {@link SessionResultsWriter} writes it.
 * <p>
 * The times are in milliseconds since the start of the session ({@link #getStartTime()}, System.currentTimeMillis()).
 * The positions are in pixels of the screen of reference of the game (1280 × 720 for "Entraînement"), whatever the size
 * of the real screen.
 */
public final class SessionRecorder {

    /**
     * Version of the files of results written by {@link SessionResultsWriter} (session.json "formatVersion"). To be
     * increased at each change of their columns or of their meaning, with what changed.
     * <ul>
     *     <li>1 (1/12/2026): the first format, "Entraînement".</li>
     *     <li>2 (7/12/2026, client's requests): the touch buttons, events "bouton" of the source "bouton"; "Suivre le
     *     chemin" (both games) may chain the levels in one session: session.json gives "modeNiveaux", "niveauDepart",
     *     "niveauxJoues" and "niveaux" instead of "niveau" and "labyrinthe"; a screen "niveau_suivant" between two
     *     levels (in the folder of the next level); the key Enter ("touche", "entree") stops after a level. Its files
     *     are in a folder per level (Niveau1...), times from the start of the level, screens numbered from 1, with the
     *     plan of the maze (labyrinthe.json) and the heatmaps; at the top, session.json and a resultats.csv with a row
     *     per level. "Entraînement" writes the same files as in 1.</li>
     * </ul>
     */
    public static final int FORMAT_VERSION = 2;

    /** Sources of the events and of the positions. */
    public static final String GAZE = "regard";
    public static final String MOUSE = "souris";
    public static final String KEYBOARD = "clavier";
    public static final String SYSTEM = "systeme";
    /** The touch buttons of the screen (finger or mouse; 7/12/2026, {@code TouchButtons}). */
    public static final String BUTTON = "bouton";

    /**
     * An event. {@code x} and {@code y} are null when the event has no position.
     */
    public record Event(long time, int screen, String screenType, int step, String name, String source, String target,
                        Double x, Double y, String detail) {
    }

    /**
     * A position of the gaze or of the mouse, the target under it ("-" when none), and the position of the object the
     * game moves (the key of "Entraînement"), null when there is none.
     */
    public record Sample(long time, int screen, int step, String source, double x, double y, String target,
                         Double objectX, Double objectY) {
    }

    /**
     * A screen shown: its number in the session, its type, the step of the game it belongs to, its times, why it ended
     * and the measures the game gives it (in the order of the columns of the game).
     */
    @Getter
    public static final class ScreenRecord {
        private final int screen;
        private final String type;
        private final int step;
        private final long start;
        private long end = -1;
        private String endReason = "";
        private final Map<String, String> measures = new LinkedHashMap<>();

        ScreenRecord(final int screen, final String type, final int step, final long start) {
            this.screen = screen;
            this.type = type;
            this.step = step;
            this.start = start;
        }

        /**
         * Gives a measure of the screen (a column of the results of the game).
         */
        public void measure(final String column, final Object value) {
            measures.put(column, value == null ? "" : String.valueOf(value));
        }
    }

    private final LongSupplier clock;

    /**
     * The name of the game, as written in the results (e.g. "Entraînement").
     */
    @Getter
    private final String gameName;

    @Getter
    private final long startTime;

    @Getter
    private long endTime = -1;

    @Getter
    private boolean completed;

    /** Settings and context of the session, written in session.json. */
    @Getter
    private final Map<String, Object> context = new LinkedHashMap<>();

    private final List<ScreenRecord> screens = new ArrayList<>();
    private final List<Event> events = new ArrayList<>();
    private final List<Sample> samples = new ArrayList<>();
    private ScreenRecord current;

    /**
     * Starts recording a session; its times are counted from now on the clock given (System.currentTimeMillis in the
     * game, a fake clock in the tests).
     */
    public SessionRecorder(final String gameName, final LongSupplier clock) {
        this.gameName = gameName;
        this.clock = clock;
        this.startTime = clock.getAsLong();
        event("debut_session", SYSTEM, "", null, null, "");
    }

    /**
     * @return milliseconds since the start of the session
     */
    public long elapsed() {
        return clock.getAsLong() - startTime;
    }

    /**
     * @return milliseconds since the start of the session, of a time of System.currentTimeMillis() (0 or less: now)
     */
    public long elapsedAt(final long absoluteTime) {
        return absoluteTime > 0 ? absoluteTime - startTime : elapsed();
    }

    /**
     * Starts the record of a screen, with its event; the screen before, if not ended, ends first ("interrompu").
     *
     * @return the record, to give it its measures
     */
    public ScreenRecord beginScreen(final String type, final int step) {
        if (current != null && current.end < 0) {
            endScreen("interrompu");
        }
        current = new ScreenRecord(screens.size() + 1, type, step, elapsed());
        screens.add(current);
        event("debut_ecran", SYSTEM, "", null, null, "");
        return current;
    }

    /**
     * Ends the record of the current screen, with why it ended; nothing when it is already ended.
     */
    public void endScreen(final String reason) {
        if (current == null || current.end >= 0) {
            return;
        }
        current.end = elapsed();
        current.endReason = reason;
        event("fin_ecran", SYSTEM, "", null, null, reason);
    }

    /**
     * Records an event of the current screen (or of the session, before the first screen).
     */
    public void event(final String name, final String source, final String target, final Double x, final Double y,
                      final String detail) {
        eventAt(elapsed(), name, source, target, x, y, detail);
    }

    /**
     * Same as {@link #event}, at a given time since the start of the session.
     */
    public void eventAt(final long time, final String name, final String source, final String target, final Double x,
                        final Double y, final String detail) {
        events.add(new Event(time, current == null ? 0 : current.screen, current == null ? "" : current.type,
            current == null ? 0 : current.step, name, source, target, x, y, detail));
    }

    /**
     * Records a position of the gaze or of the mouse on the current screen.
     */
    public void sample(final long time, final String source, final double x, final double y, final String target,
                       final Double objectX, final Double objectY) {
        samples.add(new Sample(time, current == null ? 0 : current.screen, current == null ? 0 : current.step, source,
            x, y, target, objectX, objectY));
    }

    /**
     * Ends the session; the current screen, if not ended, ends as interrupted.
     *
     * @param completed false when the game was left before its end
     */
    public void finish(final boolean completed) {
        if (endTime >= 0) {
            return;
        }
        if (current != null && current.end < 0) {
            endScreen("interrompu");
        }
        this.completed = completed;
        endTime = elapsed();
        event("fin_session", SYSTEM, "", null, null, completed ? "terminée" : "interrompue");
    }

    /**
     * @return whether the session is ended
     */
    public boolean isFinished() {
        return endTime >= 0;
    }

    /**
     * @return the record of the screen being shown, null before the first one
     */
    public ScreenRecord getCurrentScreen() {
        return current;
    }

    public List<ScreenRecord> getScreens() {
        return Collections.unmodifiableList(screens);
    }

    public List<Event> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public List<Sample> getSamples() {
        return Collections.unmodifiableList(samples);
    }

    /**
     * @return the samples of a screen
     */
    public List<Sample> samplesOf(final int screen) {
        return samples.stream().filter(sample -> sample.screen() == screen).toList();
    }
}
