package net.gazeplay.commons.utils.stats;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.gazeplay.commons.utils.FixationPoint;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReplayDataWriterTest {

    private static ReplayDataWriter.Round round(List<LinkedList<FixationPoint>> fixationSequence) {
        JsonArray coordinates = new JsonArray();
        JsonObject sample = new JsonObject();
        sample.addProperty("X", 0.25);
        sample.addProperty("Y", 0.5);
        sample.addProperty("time", 120);
        sample.addProperty("event", "gaze");
        coordinates.add(sample);
        return new ReplayDataWriter.Round(3.5, "Divisor", "IntGameVariant:2", 1000L, "16:9", 1.6,
            2, 5, 1, 0, 1000L, 9000L, 2500L, 4500L, List.of(1200L, 3300L), fixationSequence, coordinates);
    }

    /**
     * Exact text of replayData.json, key order included: persistent format, version 6. Compared to version 1, only
     * "formatVersion" is added in front and "x"/"y" of the fixation points are no longer swapped (the point in memory
     * holds Y in "x": 40 is the Y coordinate), and "menuDuration" is added to "lifeCycle" (time spent in the menu, not counted in the durations).
     */
    @Test
    void shouldWriteTheReplayDataFormat() {
        List<LinkedList<FixationPoint>> fixationSequence = new ArrayList<>(List.of(
            new LinkedList<>(), new LinkedList<>(List.of(new FixationPoint(1100, 300, 40, 10)))));

        assertEquals("{\"formatVersion\":6,\"gameSeed\":3.5,\"gameName\":\"Divisor\",\"gameVariant\":\"IntGameVariant:2\","
                + "\"gameStartedTime\":1000,\"screenAspectRatio\":\"16:9\",\"sceneAspectRatio\":1.6,"
                + "\"statsNbGoalsReached\":2,\"statsNbGoalsToReach\":5,\"statsNbUnCountedGoalsReached\":1,"
                + "\"statsNbMistakes\":0,\"lifeCycle\":{\"startTime\":1000,\"stopTime\":9000,\"menuDuration\":2500},"
                + "\"roundsDurationReport\":{\"totalAdditiveDuration\":4500,\"durationBetweenGoals\":[1200,3300]},"
                + "\"fixationSequence\":[[],[{\"timeGaze\":1100,\"gazeDuration\":300,\"x\":10,\"y\":40}]],"
                + "\"coordinatesAndTimeStamp\":[{\"X\":0.25,\"Y\":0.5,\"time\":120,\"event\":\"gaze\"}]}",
            ReplayDataWriter.toJson(round(fixationSequence)).toString());
    }

    /**
     * The settings of the game and the delays before a selection (23/11/2026, point 22), after "roundsDurationReport".
     */
    @Test
    void shouldWriteTheSettingsAndTheDelaysBeforeASelection() {
        final ReplayDataWriter.Round base = round(null);
        final ReplayDataWriter.Round round = new ReplayDataWriter.Round(base.gameSeed(), base.gameName(),
            base.gameVariant(), base.gameStartedTime(), base.screenAspectRatio(), base.sceneAspectRatio(),
            base.nbGoalsReached(), base.nbGoalsToReach(), base.nbUnCountedGoalsReached(), base.nbMistakes(),
            base.lifeCycleStartTime(), base.lifeCycleStopTime(), base.lifeCycleMenuDuration(),
            base.totalAdditiveDuration(), base.durationBetweenGoals(), null, base.coordinates(),
            new GameSettings(1200, 1000, "tobii_and_mouse", false, 1.5),
            List.of(new long[]{2000L, 3000L}, new long[]{5000L, 5800L}));

        final String json = ReplayDataWriter.toJson(round).toString();
        assertTrue(json.contains("\"roundsDurationReport\":{\"totalAdditiveDuration\":4500,"
            + "\"durationBetweenGoals\":[1200,3300]},\"settings\":{\"fixationLength\":1200,\"selectionDelay\":1000,"
            + "\"inputMode\":\"tobii_and_mouse\",\"movingFixationKept\":false,\"animationSpeedRatio\":1.5},"
            + "\"selectionDelays\":[{\"start\":2000,\"end\":3000},{\"start\":5000,\"end\":5800}],"
            + "\"fixationSequence\":"), json);
    }

    /**
     * The openings of the menu (3/12/2026, after D8), after the delays before a selection, for the replay to pause the
     * game at the same moments; not written when unknown.
     */
    @Test
    void shouldWriteTheOpeningsOfTheMenu() {
        final ReplayDataWriter.Round base = round(null);
        final ReplayDataWriter.Round round = new ReplayDataWriter.Round(base.gameSeed(), base.gameName(),
            base.gameVariant(), base.gameStartedTime(), base.screenAspectRatio(), base.sceneAspectRatio(),
            base.nbGoalsReached(), base.nbGoalsToReach(), base.nbUnCountedGoalsReached(), base.nbMistakes(),
            base.lifeCycleStartTime(), base.lifeCycleStopTime(), base.lifeCycleMenuDuration(),
            base.totalAdditiveDuration(), base.durationBetweenGoals(), null, base.coordinates(),
            new GameSettings(1200, 1000, "tobii_and_mouse", false, 1.5), List.of(new long[]{2000L, 3000L}),
            List.of(new long[]{4000L, 9000L}));

        final String json = ReplayDataWriter.toJson(round).toString();
        assertTrue(json.contains("\"selectionDelays\":[{\"start\":2000,\"end\":3000}],"
            + "\"menuPeriods\":[{\"start\":4000,\"end\":9000}],\"fixationSequence\":"), json);
        assertFalse(ReplayDataWriter.toJson(base).has("menuPeriods"));
    }

    /**
     * Regression test: with the fixation sequence disabled in the settings, the conversion used to fail, leaving an
     * empty replayData.json and no heatmap.csv nor metrics images.
     */
    @Test
    void shouldWriteAnEmptyFixationSequenceWhenItIsDisabled() {
        JsonObject json = ReplayDataWriter.toJson(round(null));

        // Mouse and gaze lists, empty: the shape expected by the replay
        assertEquals("[[],[]]", json.getAsJsonArray("fixationSequence").toString());
    }
}
