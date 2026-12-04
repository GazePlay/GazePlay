package net.gazeplay.games.follow;

import javafx.geometry.Bounds;
import javafx.geometry.Dimension2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.stats.Stats;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

/**
 * The instructions of Suivre le chemin and Suivre le chemin 2 with the texts of the maintainer (4/12/2026, several
 * lines) and the font of the game (Andika): nothing goes below the top of "Appuyez sur Espace pour continuer", nothing
 * out of the screen, at every level.
 */
@ExtendWith(ApplicationExtension.class)
class FollowInstructionLayoutTest {

    @Test
    void shouldKeepEachInstructionAboveTheKeyToGoOn() throws Exception {
        for (final String file : new String[]{"Andika-Regular.ttf", "Andika-Bold.ttf"}) {
            assertNotNull(Font.loadFont(Path.of("..", "gazeplay-core", "src", "main", "resources", "data", "fonts", file)
                .toUri().toString(), 12));
        }
        for (final int language : new int[]{9, 7}) {
            final Map<String, String> texts = texts(language);
            final IGameContext gameContext = mock(IGameContext.class,
                withSettings().defaultAnswer(Answers.RETURNS_DEEP_STUBS));
            final Translator translator = mock(Translator.class);
            final Configuration configuration = mock(Configuration.class, withSettings().stubOnly());
            final Pane gameArea = new Pane();
            when(gameContext.getChildren()).thenReturn(gameArea.getChildren());
            when(gameContext.getGamePanelDimensionProvider().getDimension2D()).thenReturn(new Dimension2D(1280, 720));
            when(gameContext.getConfiguration()).thenReturn(configuration);
            when(gameContext.getTranslator()).thenReturn(translator);
            when(translator.translate(anyString())).thenAnswer(call -> texts.getOrDefault(call.<String>getArgument(0),
                call.getArgument(0)));
            when(configuration.getFixationLength()).thenReturn(500);
            when(configuration.getAnimationSpeedRatio()).thenReturn(1.0);

            WaitForAsyncUtils.asyncFx(() -> new Scene(gameArea, 1280, 720)).get();
            for (final FollowVersion version : FollowVersion.values()) {
                for (final FollowLevel level : FollowLevel.values()) {
                    WaitForAsyncUtils.asyncFx(() -> {
                        checkTheInstruction(gameContext, gameArea, version, level);
                        return null;
                    }).get();
                }
            }
        }
    }

    private static void checkTheInstruction(final IGameContext gameContext, final Pane gameArea,
                                            final FollowVersion version, final FollowLevel level) {
        gameArea.getChildren().clear();
        final FollowThePath game = new FollowThePath(gameContext, mock(Stats.class), version, level, 1);
        game.launch();
        final String screen = version + " " + level;
        final Node hint = gameArea.lookup("#spaceHint");
        final double hintTop = hint.localToScene(hint.getBoundsInLocal()).getMinY();
        for (final Node node : gameArea.lookupAll("Text")) {
            if (hint.lookupAll("Text").contains(node)) {
                continue;
            }
            final Bounds bounds = node.localToScene(node.getBoundsInLocal());
            final String text = screen + ": " + ((Text) node).getText() + " " + bounds;
            assertTrue(bounds.getMaxY() <= hintTop, text);
            assertTrue(bounds.getMinX() >= 0 && bounds.getMaxX() <= FollowThePath.WIDTH, text);
            assertTrue(bounds.getMinY() >= 0, text);
        }
        game.dispose();
    }

    /**
     * @return the texts of a column of multilinguism.csv (9: French, 7: English), read as the application reads them
     */
    private static Map<String, String> texts(final int column) throws java.io.IOException {
        final Map<String, String> texts = new HashMap<>();
        for (final String line : Files.readAllLines(Path.of("..", "gazeplay-core", "src", "main", "resources", "data",
            "multilinguism", "multilinguism.csv"), StandardCharsets.UTF_8)) {
            final String[] data = line.split("(?<!\\\\),");
            if (data.length > column) {
                texts.put(data[0].strip(), data[column].strip().replace("\\n", "\n").replace("\\,", ","));
            }
        }
        return texts;
    }
}
