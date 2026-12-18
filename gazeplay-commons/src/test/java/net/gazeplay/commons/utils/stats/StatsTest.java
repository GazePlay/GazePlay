package net.gazeplay.commons.utils.stats;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javafx.application.Platform;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import net.gazeplay.TestingUtils;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.utils.games.DateUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationExtension;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(ApplicationExtension.class)
class StatsTest {

    @Mock
    private Scene mockScene;

    private Stats stats;

    @AfterEach
    void restoreActiveConfiguration() {
        ActiveConfigurationContext.switchToDefaultUser();
    }

    @BeforeEach
    void setUp() {
        initMocks();
        stats = new Stats(mockScene, "testGame");
    }

    void initMocks() {
        MockitoAnnotations.initMocks(this);
        when(mockScene.getWidth()).thenReturn(1080d);
        when(mockScene.getHeight()).thenReturn(1920d);
    }

    @Test
    void shouldInstantiateHeatMapData() {
        double[][] result = new HeatMapGrid(60.0, 30.0, 3.0).counts();

        assertEquals(10, result.length);
        assertEquals(20, result[0].length);
    }

    @Test
    void shouldSetTargetAOIList() {
        ArrayList<TargetAOI> testList = new ArrayList<>(List.of(
            new TargetAOI(1, 1, 2, 1000),
            new TargetAOI(2, 2, 2, 3000),
            new TargetAOI(3, 3, 2, 6000)
        ));

        testList.get(0).setTimeEnded(2500);
        testList.get(1).setTimeEnded(5500);
        testList.get(2).setTimeEnded(6000);

        stats.setTargetAOIList(testList);
        ArrayList<TargetAOI> resultList = stats.getTargetAOIList();

        assertEquals(1500, resultList.get(0).getDuration());
        assertEquals(2500, resultList.get(1).getDuration());
        assertEquals(0, resultList.get(2).getDuration());
    }

    @Test
    void shouldSetEmptyTargetAOIList() {
        ArrayList<TargetAOI> testList = new ArrayList<>();

        stats.setTargetAOIList(testList);
        ArrayList<TargetAOI> resultList = stats.getTargetAOIList();

        assertEquals(testList, resultList);
    }

    @Test
    void shouldTakeScreenshotWhenNewRoundIsReady() {
        Stats statsSpy = spy(stats);

        statsSpy.notifyNewRoundReady();

        verify(statsSpy).takeScreenShot();
    }

    @Test
    void shouldAddRoundDurationToReportOnNextRound() {
        long start = System.currentTimeMillis();
        stats.notifyNewRoundReady();
        stats.notifyNextRound();
        long end = System.currentTimeMillis();

        // The round is timed by Stats between the two calls: within the times measured around them (an exact
        // comparison failed when the clock ticked between a call and the measure)
        List<Long> durations = stats.getOriginalDurationsBetweenGoals();
        assertTrue(durations.stream().anyMatch(duration -> duration >= 0 && duration <= end - start),
            durations + " has no duration in [0, " + (end - start) + "]");
    }

    @Test
    void shouldCreateVideoRecording() {
        // user.home is a temporary folder during tests (see build.gradle)
        stats.startVideoRecording();
        stats.endVideoRecording();

        File gameFolder = stats.getGameFolder();
        assertTrue(gameFolder.getPath().contains("testGame"));
        assertNotEquals(0, gameFolder.list().length);
    }

    /**
     * One folder per game (20/11/2026): statistics/&lt;game&gt;/&lt;day&gt;/&lt;time&gt;_&lt;variant&gt;, kept for the whole
     * game, a new one after reset() ("Restart"), never the folder of another game started in the same second.
     */
    @Test
    void shouldGiveEachGameItsOwnFolder() {
        stats.setGameVariant("GroupedGameVariant:Farm:WhereIsItEnd10:2x3:-", "testGame");

        File first = stats.getGameFolder();

        assertTrue(first.isDirectory());
        assertEquals(DateUtils.today(), first.getParentFile().getName());
        assertEquals("testGame", first.getParentFile().getParentFile().getName());
        assertTrue(first.getName().matches("\\d{2}-\\d{2}-\\d{2}_Farm_WhereIsItEnd10_2x3(-\\d+)?"), first.getName());
        assertEquals(first, stats.getGameFolder());

        when(stats.gameContextScene.getRoot()).thenReturn(new Pane());
        stats.reset();
        File second = stats.getGameFolder();

        assertNotEquals(first, second);
        assertTrue(second.isDirectory());
    }

    @Test
    void shouldNameTheFolderOfAGameAfterItsTimeAndVariant() {
        assertEquals("14-05-32", Stats.gameFolderName("14-05-32", null));
        assertEquals("14-05-32_Farm_WhereIsItEnd10_2x3",
            Stats.gameFolderName("14-05-32", "GroupedGameVariant:Farm:WhereIsItEnd10:2x3:-"));
        // Characters a file name cannot hold are removed; a variant of one part keeps it
        assertEquals("14-05-32_A_Bc", Stats.gameFolderName("14-05-32", "Type:A:B/c"));
        assertEquals("14-05-32_Easy", Stats.gameFolderName("14-05-32", "Easy"));
        // A long variant is cut
        assertEquals("14-05-32_" + "x".repeat(Stats.VARIANT_NAME_MAX_LENGTH),
            Stats.gameFolderName("14-05-32", "Type:" + "x".repeat(100)));
    }

    @Test
    void shouldEndAVideoRecordingThatNeverStarted() {
        // No recorder (not started, or it could not be created): it used to call stop() on null in a background thread
        stats.endVideoRecording();

        assertTrue(stats.awaitVideoRecordingEnd(1, java.util.concurrent.TimeUnit.SECONDS));
    }

    @Test
    void shouldCreateVideoRecordingWhenStartsAndStops() {
        Stats statsSpy = spy(stats);

        Configuration mockConfig = mock(Configuration.class);
        when(mockConfig.isVideoRecordingEnabled()).thenReturn(true);
        when(mockConfig.getUserName()).thenReturn("");
        ActiveConfigurationContext.setInstance(mockConfig);

        when(statsSpy.gameContextScene.getRoot()).thenReturn(new Pane());

        statsSpy.start();
        statsSpy.stop();

        verify(statsSpy).startVideoRecording();
        verify(statsSpy).endVideoRecording();

        statsSpy.reset();

        verify(statsSpy, atLeastOnce()).start();
    }

    /**
     * Format 5 (17/11/2026): N mistakes are N (they were counted from -1, so N - 1), 0 for a game that counts them
     * without any, -1 for a game that does not count them; a new game starts again.
     */
    @Test
    void shouldCountTheMistakesFromZero() {
        assertEquals(-1, stats.getNbMistakes(), "a game that does not count them");
        stats.countMistakes();
        assertEquals(0, stats.getNbMistakes(), "counted, none yet");
        stats.incrementNumberOfMistakes();
        stats.incrementNumberOfMistakes();
        assertEquals(2, stats.getNbMistakes());
        // Said again at the launch of a new round of the same game: unchanged
        stats.countMistakes();
        assertEquals(2, stats.getNbMistakes());

        final Stats undeclared = new Stats(stats.gameContextScene);
        undeclared.incrementNumberOfMistakes();
        assertEquals(1, undeclared.getNbMistakes(), "one mistake is one, even without countMistakes()");
    }

    @Test
    void shouldIncrementHeatMapOnGazeMoved() {
        Stats statsSpy = spy(stats);
        when(statsSpy.gameContextScene.getRoot()).thenReturn(new Pane());

        statsSpy.start();
        statsSpy.gazeMoved(new Point2D(20.0, 40.0));

        verify(statsSpy).incrementHeatMap(20, 40, true);
    }

    @Test
    void shouldSaveImageAsPNG() {
        BufferedImage image = new BufferedImage(30, 40, BufferedImage.TYPE_INT_RGB);
        File testFile = new File("testImage.png");

        Stats.saveImageAsPng(image, testFile);

        assertTrue(testFile.isFile());

        testFile.delete();
    }

    /**
     * With the fixation sequence disabled in the settings, the sequence is null when the statistics are saved.
     */
    @Test
    void shouldSaveStatsWithTheFixationSequenceDisabled() throws InterruptedException {
        Configuration config = mock(Configuration.class);
        when(config.getUserName()).thenReturn("");
        when(config.isGameFullResultsEnabled()).thenReturn(true);
        when(config.isHeatMapDisabled()).thenReturn(false);
        when(config.isFixationSequenceDisabled()).thenReturn(true);
        when(config.isVideoRecordingEnabled()).thenReturn(false);
        when(config.isAreaOfInterestDisabled()).thenReturn(false);
        when(config.getHeatMapOpacity()).thenReturn(0.7);
        when(config.getHeatMapColors()).thenReturn(List.of(javafx.scene.paint.Color.BLUE, javafx.scene.paint.Color.RED));
        when(config.getEyeTracker()).thenReturn("tobii_and_mouse");
        ActiveConfigurationContext.setInstance(config);
        when(stats.gameContextScene.getRoot()).thenReturn(new Pane());
        when(mockScene.snapshot(null)).thenReturn(new WritableImage(40, 30));

        stats.start();
        stats.takeScreenShot();

        CompletableFuture<SavedStatsInfo> saved = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                saved.complete(stats.saveStats());
            } catch (Throwable e) {
                saved.completeExceptionally(e);
            }
        });
        TestingUtils.waitForRunLater();

        SavedStatsInfo info = saved.join();
        assertTrue(info.getReplayDataFile().isFile());
        assertTrue(info.getHeatMapCsvFile().isFile());
        assertTrue(info.getGazeMetricsFileGaze().isFile());
    }

    /**
     * Decision of the maintainer of 4/12/2026: only the files of the inputs of the game, here Tobii alone (format 6:
     * the three images and the heatmaps of both sources were always written, those of a source not used empty).
     */
    @Test
    void shouldWriteOnlyTheFilesOfTheInputs() throws InterruptedException {
        Configuration config = mock(Configuration.class);
        when(config.getUserName()).thenReturn("");
        when(config.getHeatMapOpacity()).thenReturn(0.7);
        when(config.getHeatMapColors()).thenReturn(List.of(javafx.scene.paint.Color.BLUE, javafx.scene.paint.Color.RED));
        when(config.isGameFullResultsEnabled()).thenReturn(true);
        when(config.getEyeTracker()).thenReturn("tobii");
        // The areas of interest recorded (true: enabled), to see that the mouse is not
        when(config.isAreaOfInterestDisabled()).thenReturn(true);
        ActiveConfigurationContext.setInstance(config);
        Pane root = new Pane();
        when(stats.gameContextScene.getRoot()).thenReturn(root);
        when(mockScene.snapshot(null)).thenReturn(new WritableImage(40, 30));

        stats.start();
        stats.takeScreenShot();
        CompletableFuture<SavedStatsInfo> saved = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                saved.complete(stats.saveStats());
            } catch (Throwable e) {
                saved.completeExceptionally(e);
            }
        });
        TestingUtils.waitForRunLater();

        SavedStatsInfo info = saved.join();
        File folder = info.getReplayDataFile().getParentFile();
        assertTrue(info.getGazeMetricsFileGaze().isFile());
        assertNull(info.getGazeMetricsFileMouse());
        assertNull(info.getGazeMetricsFileMouseAndGaze());
        assertFalse(new File(folder, "metricsMouse.png").exists());
        assertFalse(new File(folder, "metricsMouseAndGaze.png").exists());
        assertTrue(new File(folder, "heatmapGaze.csv").isFile());
        assertFalse(new File(folder, "heatmapMouse.csv").exists());
        assertTrue(info.getHeatMapCsvFile().isFile());
        // The mouse is not even listened to
        Platform.runLater(() -> root.fireEvent(new javafx.scene.input.MouseEvent(javafx.scene.input.MouseEvent.MOUSE_MOVED,
            10, 10, 10, 10, javafx.scene.input.MouseButton.NONE, 0, false, false, false, false, false, false, false,
            false, false, false, null)));
        TestingUtils.waitForRunLater();
        assertEquals(0, stats.getMouseAreasOfInterest().getMovementHistory().size());
    }

    /**
     * Decision of the maintainer of 17/12/2026: without the full results (the default), neither the heatmaps in CSV nor
     * the screenshot.
     */
    @Test
    void shouldWriteOnlyTheEssentialFiles() throws InterruptedException {
        Configuration config = mock(Configuration.class);
        when(config.getUserName()).thenReturn("");
        when(config.getHeatMapOpacity()).thenReturn(0.7);
        when(config.getHeatMapColors()).thenReturn(List.of(javafx.scene.paint.Color.BLUE, javafx.scene.paint.Color.RED));
        when(config.getEyeTracker()).thenReturn("tobii_and_mouse");
        ActiveConfigurationContext.setInstance(config);
        when(stats.gameContextScene.getRoot()).thenReturn(new Pane());
        when(mockScene.snapshot(null)).thenReturn(new WritableImage(40, 30));

        stats.start();
        stats.gazeMoved(new Point2D(30, 20));
        stats.takeScreenShot();
        CompletableFuture<SavedStatsInfo> saved = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                saved.complete(stats.saveStats());
            } catch (Throwable e) {
                saved.completeExceptionally(e);
            }
        });
        TestingUtils.waitForRunLater();

        SavedStatsInfo info = saved.join();
        File folder = info.getReplayDataFile().getParentFile();
        assertTrue(info.getReplayDataFile().isFile());
        for (String image : List.of("metricsMouse.png", "metricsGaze.png", "metricsMouseAndGaze.png")) {
            assertTrue(new File(folder, image).isFile(), image);
        }
        for (String research : List.of("heatmap.csv", "heatmapGaze.csv", "heatmapMouse.csv", "screenshot.png")) {
            assertFalse(new File(folder, research).exists(), research);
        }
    }

    @Test
    void shouldSaveStats() throws InterruptedException {
        // Default configuration of the temporary user.home: heatmap and fixation sequence enabled
        // and, for this test, the full results
        ActiveConfigurationContext.getInstance().getGameFullResultsEnabledProperty().set(true);
        when(stats.gameContextScene.getRoot()).thenReturn(new Pane());
        when(mockScene.snapshot(null)).thenReturn(new WritableImage(40, 30));

        stats.start();
        stats.gazeMoved(new Point2D(30, 40));
        stats.gazeMoved(new Point2D(20, 50));
        stats.takeScreenShot();

        CompletableFuture<SavedStatsInfo> saved = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                saved.complete(stats.saveStats());
            } catch (Throwable e) {
                saved.completeExceptionally(e);
            }
        });
        TestingUtils.waitForRunLater();
        ActiveConfigurationContext.getInstance().getGameFullResultsEnabledProperty().set(false);

        SavedStatsInfo info = saved.join();
        assertTrue(info.getHeatMapCsvFile().isFile());
        assertTrue(info.getGazeMetricsFileMouse().isFile());
        assertTrue(info.getGazeMetricsFileGaze().isFile());
        assertTrue(info.getGazeMetricsFileMouseAndGaze().isFile());
        assertTrue(info.getScreenshotFile().isFile());
        assertTrue(info.getReplayDataFile().isFile());
        // In the folder of the game, without the time in their names (20/11/2026)
        assertEquals(stats.getGameFolder(), info.getHeatMapCsvFile().getParentFile());
        assertEquals("heatmap.csv", info.getHeatMapCsvFile().getName());
        assertEquals(Stats.REPLAY_DATA_FILE, info.getReplayDataFile().getName());
        // Format version 6: one heatmap per source next to heatmap.csv
        assertTrue(new File(info.getHeatMapCsvFile().getParentFile(), "heatmapGaze.csv").isFile());
        assertTrue(new File(info.getHeatMapCsvFile().getParentFile(), "heatmapMouse.csv").isFile());

        // replayData.json is a persistent format (read by the replay and by researchers): pin its structure
        JsonObject replayData;
        try {
            replayData = JsonParser.parseString(Files.readString(info.getReplayDataFile().toPath(), Charset.defaultCharset()))
                .getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        // Format 5 since 17/11/2026 (the mistakes counted from 0)
        assertEquals(6, replayData.get("formatVersion").getAsInt());
        assertEquals(Set.of("formatVersion", "gameSeed", "gameName", "gameVariant", "gameStartedTime", "screenAspectRatio",
            "sceneAspectRatio", "statsNbGoalsReached", "statsNbGoalsToReach", "statsNbUnCountedGoalsReached",
            "statsNbMistakes", "lifeCycle", "roundsDurationReport", "settings", "selectionDelays", "menuPeriods",
            "fixationSequence", "coordinatesAndTimeStamp"),
            replayData.keySet());
        // The settings of the game and the delays before a selection (23/11/2026, point 22)
        assertEquals(Set.of("fixationLength", "selectionDelay", "inputMode", "movingFixationKept", "animationSpeedRatio"),
            replayData.getAsJsonObject("settings").keySet());
        // stopTime and menuDuration (format 6) are written even when null (round not stopped yet)
        assertEquals(Set.of("startTime", "stopTime", "menuDuration"),
            replayData.getAsJsonObject("lifeCycle").keySet());
        assertEquals(Set.of("totalAdditiveDuration", "durationBetweenGoals"),
            replayData.getAsJsonObject("roundsDurationReport").keySet());
        // Two lists: mouse, then gaze; the samples given to gazeMoved() go to the gaze list
        JsonArray fixationSequence = replayData.getAsJsonArray("fixationSequence");
        assertEquals(2, fixationSequence.size());
        assertEquals(Set.of("timeGaze", "gazeDuration", "x", "y"),
            fixationSequence.get(1).getAsJsonArray().get(0).getAsJsonObject().keySet());
    }

    /**
     * A session saving nothing (GazePlay Eval Test): saveStats writes no file and gives no saved files.
     */
    @Test
    void shouldSaveNothingWhenTheSavingIsDisabled() throws IOException {
        when(stats.gameContextScene.getRoot()).thenReturn(new Pane());
        stats.disableSaving();
        stats.start();
        stats.gazeMoved(new Point2D(30, 40));
        File directory = stats.getGameFolder();
        String[] before = directory.list();

        assertNull(stats.saveStats());

        assertTrue(stats.isSavingDisabled());
        assertNull(stats.getSavedStatsInfo());
        assertEquals(before == null ? 0 : before.length, directory.list() == null ? 0 : directory.list().length);
    }

    @Test
    void shouldIncrementNumberOfGoalsToReachByOne() {
        int initial = stats.getNbGoalsToReach();

        stats.incrementNumberOfGoalsToReach();

        int result = stats.getNbGoalsToReach();

        assertEquals(initial + 1, result);
    }

    @Test
    void shouldIncrementNumberOfGoalsToReachByAmount() {
        int initial = stats.getNbGoalsToReach();

        stats.incrementNumberOfGoalsToReach(5);

        int result = stats.getNbGoalsToReach();

        assertEquals(initial + 5, result);
    }

    @Test
    void shouldIncrementNumberOfGoalsReachedByOne() throws InterruptedException {
        int initial = stats.getNbGoalsReached();

        stats.setAccidentalShotPreventionPeriod(10L);
        stats.incrementNumberOfGoalsToReach();
        Thread.sleep(20);

        stats.incrementNumberOfGoalsReached();
        int result = stats.getNbGoalsReached();

        assertEquals(initial + 1, result);
    }

    @Test
    void shouldIncrementNumberOfUncountedGoalsReachedByOne() throws InterruptedException {
        int initial = stats.getNbUnCountedGoalsReached();

        stats.setAccidentalShotPreventionPeriod(50L);
        stats.incrementNumberOfGoalsToReach();
        Thread.sleep(20);

        stats.incrementNumberOfGoalsReached();
        int result = stats.getNbUnCountedGoalsReached();

        assertEquals(initial + 1, result);
    }

    @Test
    void shouldGetDefaultShotRatio() {
        int result = stats.getShotRatio();

        assertEquals(100, result);
    }

    @Test
    void shouldGetShotRatio() throws InterruptedException {
        stats.incrementNumberOfGoalsToReach(4);

        stats.setAccidentalShotPreventionPeriod(10L);
        Thread.sleep(20);

        stats.incrementNumberOfGoalsReached();

        int result = stats.getShotRatio();

        assertEquals(25, result);
    }
}
