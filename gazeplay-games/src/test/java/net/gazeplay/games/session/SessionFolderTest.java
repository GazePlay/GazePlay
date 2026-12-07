package net.gazeplay.games.session;

import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import net.gazeplay.commons.configuration.Configuration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The heatmaps of the screens of a session (1/12/2026): one image per source with positions, at the size of the screen,
 * the heat where the positions were (placed by the scale and the offset of the game), the image alone without position.
 */
@ExtendWith(ApplicationExtension.class)
class SessionFolderTest {

    @TempDir
    Path results;

    @Test
    void shouldWriteTheHeatmapsOfAScreen() throws Exception {
        final Configuration config = mock(Configuration.class);
        when(config.getHeatMapOpacity()).thenReturn(0.7);
        when(config.getHeatMapColors()).thenReturn(List.of(Color.BLUE, Color.RED));
        final SessionFolder folder = new SessionFolder(results, LocalDateTime.of(2026, 12, 1, 9, 0), "Entrainement");
        // The game area: 800 × 450, the screen of 1280 × 720 scaled by 0.625
        final WritableImage screen = WaitForAsyncUtils.asyncFx(() -> new WritableImage(800, 450)).get();
        final List<SessionRecorder.Sample> samples = new java.util.ArrayList<>();
        // Around (1000, 200), more in the middle (a heatmap needs different counts to have colors)
        for (int i = 0; i < 200; i++) {
            samples.add(new SessionRecorder.Sample(i, 2, 1, SessionRecorder.GAZE, 1000 + i % 20, 200 + i % 7, "cle",
                null, null));
        }
        WaitForAsyncUtils.asyncFx(() -> {
            folder.saveHeatmaps(screen, samples, "ecran-02-etape-1", config, 0.625, 0, 0);
            folder.saveHeatmaps(screen, List.of(), "ecran-01-consigne-1", config, 0.625, 0, 0);
        }).get();
        folder.close();

        final Path heatmaps = folder.getFolder().resolve(SessionFolder.HEATMAPS_FOLDER);
        final Path gaze = heatmaps.resolve("ecran-02-etape-1-regard.png");
        assertTrue(Files.isRegularFile(gaze));
        assertFalse(Files.exists(heatmaps.resolve("ecran-02-etape-1-souris.png")), "no position of the mouse");
        assertFalse(Files.exists(heatmaps.resolve("ecran-02-etape-1-souris-fond-blanc.png")));
        assertFalse(Files.exists(heatmaps.resolve("ecran-01-consigne-1-fond-blanc.png")), "no heatmap, no white one");
        assertTrue(Files.isRegularFile(heatmaps.resolve("ecran-01-consigne-1.png")), "the image alone");
        final BufferedImage image = ImageIO.read(gaze.toFile());
        assertEquals(800, image.getWidth());
        assertEquals(450, image.getHeight());
        // The heat at 1000 × 0.625 = 625, 200 × 0.625 = 125; nothing far from it, at the left
        assertNotEquals(0, image.getRGB(625, 125) & 0xFFFFFF);
        assertEquals(0, image.getRGB(100, 400) & 0xFFFFFF);
        // The same heatmap on a white background: white far from it, the heat at the same place
        final BufferedImage white = ImageIO.read(heatmaps.resolve("ecran-02-etape-1-regard-fond-blanc.png").toFile());
        assertEquals(800, white.getWidth());
        assertEquals(0xFFFFFF, white.getRGB(100, 400) & 0xFFFFFF);
        assertNotEquals(0xFFFFFF, white.getRGB(625, 125) & 0xFFFFFF);
    }

    /**
     * The heatmaps of a level of "Suivre le chemin" go to the folder of the level (7/12/2026).
     */
    @Test
    void shouldWriteTheHeatmapsInTheFolderOfALevel() throws Exception {
        final Configuration config = mock(Configuration.class);
        when(config.getHeatMapOpacity()).thenReturn(0.7);
        when(config.getHeatMapColors()).thenReturn(List.of(Color.BLUE, Color.RED));
        final SessionFolder folder = new SessionFolder(results, LocalDateTime.of(2026, 12, 7, 9, 0), "SuivreLeChemin");
        final WritableImage screen = WaitForAsyncUtils.asyncFx(() -> new WritableImage(64, 36)).get();
        WaitForAsyncUtils.asyncFx(() -> folder.saveHeatmaps("Niveau2", screen, List.of(), "ecran-01-consigne", config,
            0.05, 0, 0)).get();
        folder.close();

        assertTrue(Files.isRegularFile(folder.getFolder().resolve("Niveau2").resolve(SessionFolder.HEATMAPS_FOLDER)
            .resolve("ecran-01-consigne.png")));
        assertFalse(Files.exists(folder.getFolder().resolve(SessionFolder.HEATMAPS_FOLDER)));
    }
}
