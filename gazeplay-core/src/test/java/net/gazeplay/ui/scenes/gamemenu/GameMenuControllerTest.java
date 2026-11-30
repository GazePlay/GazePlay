package net.gazeplay.ui.scenes.gamemenu;

import net.gazeplay.GameSpec;
import net.gazeplay.GameSummary;
import net.gazeplay.GazePlayLauncher;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.games.BackgroundMusicManager;
import net.gazeplay.ui.MusicControl;
import net.gazeplay.ui.scenes.ingame.GameContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationExtension;

import java.util.List;

import net.gazeplay.commons.gamevariants.DimensionGameVariant;
import net.gazeplay.commons.gamevariants.GazeplayEvalGameVariant;
import net.gazeplay.commons.gamevariants.GroupedGameVariant;
import net.gazeplay.commons.gamevariants.IGameVariant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(ApplicationExtension.class)
class GameMenuControllerTest {

    @InjectMocks
    private GameMenuController gameMenuController;

    @Mock
    private GameContext mockGameContext;

    @Mock
    private GameSpec mockGameSpec;

    @Mock
    private GameSummary mockGameSummary;

    @Mock
    private MusicControl mockMusicControl;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private BackgroundMusicManager mockMusicManager;

    @BeforeEach
    void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    void shouldSetBackgroundMusic() {
        when(mockMusicManager.getCurrentMusic().getMedia().getSource()).thenReturn("songidea(copycat)_0.mp3");
        when(mockMusicManager.getPlaylist().isEmpty()).thenReturn(false);

        when(mockGameSpec.getGameSummary()).thenReturn(mockGameSummary);
        when(mockGameSummary.getBackgroundMusicUrl()).thenReturn("https://opengameart.org/sites/default/files/DST-TowerDefenseTheme_1.mp3");
        when(mockGameContext.getMusicControl()).thenReturn(mockMusicControl);

        gameMenuController.playBackgroundMusic(mockGameContext, mockGameSpec, mockMusicManager);

        verify(mockMusicManager).backupPlaylist();
    }

    @Test
    void shouldNotSetBackgroundMusic() {
        when(mockMusicManager.getCurrentMusic().getMedia().getSource()).thenReturn("another-song.mp3");
        when(mockMusicManager.getPlaylist().isEmpty()).thenReturn(false);

        gameMenuController.playBackgroundMusic(mockGameContext, mockGameSpec, mockMusicManager);

        assertTrue(BackgroundMusicManager.getInstance().getBackupPlaylist().isEmpty());
    }

    /**
     * The window of the variants for several variants, and for a single one playing with the images of the user
     * (Opinions, 2/11/2026: it says when there is no image and does not start the game without); a single other
     * variant goes to the help or starts at once.
     */
    @Test
    void shouldShowTheVariantsOfASingleVariantPlayingWithTheImagesOfTheUser() {
        IGameVariant mine = new GroupedGameVariant("G", "S", "MyImages", "Opinions");
        IGameVariant other = new DimensionGameVariant(2, 2);
        assertTrue(GameMenuController.showsTheVariants(List.of(mine)));
        assertTrue(GameMenuController.showsTheVariants(List.of(other, new DimensionGameVariant(3, 3))));
        assertFalse(GameMenuController.showsTheVariants(List.of(other)));
        assertFalse(GameMenuController.showsTheVariants(List.of()));
    }

    /**
     * The JVM of a game gets the same JVM options as GazePlay (it used to get none, hence the warnings of Java 25).
     */
    @Test
    void shouldGiveTheJvmOptionsToTheGameProcess() {
        List<String> command = gameMenuController.createBuilder("WhereIsTheShape", null, 0, 0).command();

        // The tests load JavaFX from the classpath: no JavaFX module to name
        List<String> options = List.of("--enable-native-access=ALL-UNNAMED", "--sun-misc-unsafe-memory-access=allow");
        assertEquals(options, GazePlayLauncher.jvmOptions());
        assertTrue(command.containsAll(options), command.toString());
        int launcher = command.indexOf(GazePlayLauncher.class.getName());
        options.forEach(option -> assertTrue(command.indexOf(option) < launcher, option));
        assertEquals(List.of("--game", "WhereIsTheShape"), command.subList(command.size() - 2, command.size()));
    }

    /**
     * Started without a terminal (shortcuts of the Windows installer), nothing is inherited: the output of the game is
     * discarded, not left in pipes that nobody reads.
     */
    @Test
    void shouldDiscardTheOutputOfTheGameWithoutTerminal() {
        ProcessBuilder withoutConsole = GameMenuController.shareOutput(new ProcessBuilder("java"), true);
        assertEquals(ProcessBuilder.Redirect.DISCARD, withoutConsole.redirectOutput());
        assertEquals(ProcessBuilder.Redirect.DISCARD, withoutConsole.redirectError());

        ProcessBuilder withConsole = GameMenuController.shareOutput(new ProcessBuilder("java"), false);
        assertEquals(ProcessBuilder.Redirect.INHERIT, withConsole.redirectOutput());
        assertEquals(ProcessBuilder.Redirect.INHERIT, withConsole.redirectError());
        assertEquals(ProcessBuilder.Redirect.INHERIT, withConsole.redirectInput());
    }


    /**
     * The loading screen names the game, or the evaluation, starting (point A11 of 30/11/2026).
     */
    @Test
    void shouldNameTheGameOrTheEvaluationOnTheLoadingScreen() {
        Translator translator = org.mockito.Mockito.mock(Translator.class);
        when(translator.translate("TrainSwitches")).thenReturn("Aiguillages");
        assertEquals("Aiguillages", GameMenuController.loadingTitle(translator, "TrainSwitches", null));
        assertEquals("Tests sons et vidéos", GameMenuController.loadingTitle(translator, "GazePlayEval",
            new GazeplayEvalGameVariant("Tests sons et vidéos")));
        assertTrue(GameMenuController.isEvaluation("GazePlayEval"));
        assertTrue(GameMenuController.isEvaluation("GazePlayEvalTest"));
        assertFalse(GameMenuController.isEvaluation("TrainSwitches"));
    }
}
