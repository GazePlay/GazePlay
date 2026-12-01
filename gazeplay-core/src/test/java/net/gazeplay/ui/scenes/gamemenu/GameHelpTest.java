package net.gazeplay.ui.scenes.gamemenu;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.Window;
import net.gazeplay.GameSpec;
import net.gazeplay.GameSummary;
import net.gazeplay.GazePlay;
import net.gazeplay.IGameLauncher;
import net.gazeplay.commons.gamevariants.generators.IGameVariantGenerator;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.ui.menus.HelpDialog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * The help of the games already reviewed (maintainer's request of 30/10/2026): in French and in English, with the same
 * parts; a game without variants shows it with a button starting the game.
 */
@ExtendWith(ApplicationExtension.class)
class GameHelpTest {

    private Stage stage;

    @Start
    void start(Stage stage) {
        this.stage = stage;
        stage.setScene(new Scene(new Pane(), 800, 600));
        stage.setWidth(800);
        stage.setHeight(600);
        stage.show();
    }

    @Test
    void shouldHaveNoHelpForAGameNotReviewedYet() {
        assertFalse(GameHelp.exists("NotReviewedGame"));
    }

    /**
     * A game without variants and without help starts at once (no game has a help since the games were removed on
     * 1/12/2026, GazePlayEmmanuel; the help of a game, with its button starting it, comes back with the games).
     */
    @Test
    void shouldStartAGameWithoutVariantsNorHelpAtOnce() throws Exception {
        GazePlay gazePlay = mock(GazePlay.class);
        IGameVariantGenerator generator = mock(IGameVariantGenerator.class);
        when(generator.getVariants()).thenReturn(new LinkedHashSet<>());
        GameSpec spec = new GameSpec(GameSummary.builder().nameCode("NotReviewedGame").gameThumbnail("none").build(),
            generator, mock(IGameLauncher.class));
        GameMenuController controller = mock(GameMenuController.class, Mockito.CALLS_REAL_METHODS);
        doNothing().when(controller).chooseAndStartNewGameProcess(any(), any(), any());

        WaitForAsyncUtils.asyncFx(() -> controller.onGameSelection(gazePlay, new BorderPane(), spec, "Jeu")).get();

        verify(controller).chooseAndStartNewGameProcess(gazePlay, spec, null);
    }

    private static List<String> headings(List<String> lines) {
        return lines.stream().filter(line -> line.startsWith("# ")).map(line -> line.substring(2)).toList();
    }

    private static char kind(String line) {
        return line.isBlank() ? ' ' : line.startsWith("# ") ? '#' : line.startsWith("- ") ? '-' : 'p';
    }
}
