package net.gazeplay;

import net.gazeplay.commons.utils.games.GazePlayDirectories;
import net.gazeplay.ui.menus.HelpDialog;
import net.gazeplay.ui.scenes.gamemenu.HomeMenuScreen;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReplayingGameFromJsonTest {

    /**
     * Each sample is played at its recorded time since the start of the round, whatever its source: the waits of the
     * gaze and of the mouse no longer add up.
     */
    @Test
    void shouldWaitUntilTheRecordedTimeOfTheSample() {
        assertEquals(300, ReplayingGameFromJson.delayBeforeSample(1000, 700));
        assertEquals(0, ReplayingGameFromJson.delayBeforeSample(1000, 1000));
        // a sample slightly earlier than the previous one of the other source (format version 6): no wait
        assertEquals(0, ReplayingGameFromJson.delayBeforeSample(990, 1000));
    }

    /**
     * The other files of a replayed game: in its folder since 20/11/2026, next to it with its time prefix before.
     */
    /**
     * The openings of the menu of the recorded game (3/12/2026, after D8), in time order: the replay pauses the game at
     * each opening and ends the pause at each closing.
     */
    @Test
    void shouldPauseTheReplayAtTheOpeningsOfTheMenu() {
        final java.util.List<long[]> changes = ReplayingGameFromJson.menuChanges(
            java.util.List.of(new long[]{9000, 9500}, new long[]{2000, 5000}));
        assertEquals(4, changes.size());
        assertArrayEquals(new long[]{2000, 1}, changes.get(0));
        assertArrayEquals(new long[]{5000, 0}, changes.get(1));
        assertArrayEquals(new long[]{9000, 1}, changes.get(2));
        assertArrayEquals(new long[]{9500, 0}, changes.get(3));
        assertTrue(ReplayingGameFromJson.menuChanges(java.util.List.of()).isEmpty());
    }

    @Test
    void shouldFindTheOtherFilesOfTheReplayedGame() {
        final File gameFolder = new File(new File("statistics", "2026-11-20"), "14-23-34_Farm");
        assertEquals(new File(gameFolder, "heatmap.csv"),
            new File(ReplayingGameFromJson.resultFilesPrefix(new File(gameFolder, "replayData.json")) + "heatmap.csv"));
        final File day = new File("statistics", "2026-10-22");
        assertEquals(new File(day, "2026-10-22-14-23-34-heatmap.csv"), new File(ReplayingGameFromJson.resultFilesPrefix(
            new File(day, "2026-10-22-14-23-34-replayData.json")) + "heatmap.csv"));
    }

    /**
     * The choice of the file starts in the folder of the games of the profile (30/11/2026), else in the GazePlay folder.
     */
    @Test
    void shouldStartTheChoiceInTheFolderOfTheGamesOfTheProfile() {
        final File games = GazePlayDirectories.getUserStatsFolder("Camille-replay");
        assertEquals(GazePlayDirectories.getGazePlayFolder().isDirectory() ? GazePlayDirectories.getGazePlayFolder()
            : new File(System.getProperty("user.home")), ReplayingGameFromJson.initialFolder("Camille-replay"));
        assertTrue(games.mkdirs() || games.isDirectory());
        try {
            assertEquals(games, ReplayingGameFromJson.initialFolder("Camille-replay"));
        } finally {
            games.delete();
            games.getParentFile().delete();
        }
    }

    /**
     * The window explaining the replay (30/11/2026) has its text in French and in English.
     */
    @Test
    void shouldExplainTheReplay() {
        for (final String language : List.of("fra", "eng")) {
            final List<String> lines = HelpDialog.read(HomeMenuScreen.REPLAY_HELP, language);
            assertNotNull(lines, language);
            assertTrue(lines.stream().anyMatch(line -> line.contains("replayData.json")), language);
        }
    }

    /**
     * The games saved before they became variants of another game (30/10/2026) are replayed with today's game.
     */
    @Test
    void shouldReplayTheFormerGamesWithTheirNewGame() {
        assertArrayEquals(new String[]{"Memory",
                "GroupedGameVariant:MemoryContentLetters:MemoryVisible:2x3:-"},
            ReplayingGameFromJson.formerGame("OpenMemoryLetters", "DimensionDifficultyGameVariant:2:3:Normal"));
        assertArrayEquals(new String[]{"Memory", "GroupedGameVariant:MemoryContentImages:MemoryHidden:Dynamic:-"},
            ReplayingGameFromJson.formerGame("Memory", "DimensionDifficultyGameVariant:2:2:Dynamic"));
        assertEquals("Horses", ReplayingGameFromJson.formerGame("Horses Simplified", "IntGameVariant:3")[0]);
        assertArrayEquals(new String[]{"EggGame", "GroupedGameVariant:EggGame:EggMyImages:EggSteps4:images"},
            ReplayingGameFromJson.formerGame("PersonalizeEggGame", "IntStringGameVariant:4:ImageShrink"));
        // The egg game of before: its variant (a number of steps) is still read by the game
        assertNull(ReplayingGameFromJson.formerGame("EggGame", "IntStringGameVariant:3:Classic"));
        // A game of Memory saved today, and the other games: unchanged
        assertNull(ReplayingGameFromJson.formerGame("Memory", "GroupedGameVariant:MemoryContentImages:MemoryHidden:2x2:-"));
        assertNull(ReplayingGameFromJson.formerGame("Ninja", "DimensionDifficultyGameVariant:2:3:Normal"));
    }
}
