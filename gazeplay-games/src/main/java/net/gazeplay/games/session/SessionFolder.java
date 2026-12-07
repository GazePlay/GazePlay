package net.gazeplay.games.session;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.utils.HeatMap;
import net.gazeplay.commons.utils.stats.HeatMapGrid;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * The folder of a session of a game of GazePlayEmmanuel and its heatmaps, as for GazePlay Eval (decision of the
 * maintainer of 1/12/2026): Documents\GazePlay_Emmanuel\resultats\&lt;day&gt;\&lt;day&gt;_&lt;time&gt;_&lt;game&gt;\, a new folder
 * for each session; in it the files of {@link SessionResultsWriter} and a folder "heatmaps" with, for each screen, its
 * image with the heatmap of the positions recorded on it, and the same heatmap on a white background (decision of the
 * maintainer of 2/12/2026, for every game of GazePlayEmmanuel); colors and opacity of the settings, legend on the right.
 * The images are taken on the JavaFX thread and written in the background.
 */
@Slf4j
public final class SessionFolder {

    /** Folder of the heatmaps of the screens, in the folder of the session. */
    public static final String HEATMAPS_FOLDER = "heatmaps";

    /** End of the name of a heatmap on a white background: {@code <prefix>-regard-fond-blanc.png}. */
    public static final String WHITE_BACKGROUND = "-fond-blanc";

    /** Columns of the heatmaps, as those of GazePlay (format version 6). */
    static final int HEAT_MAP_COLUMNS = 400;

    private static final DateTimeFormatter SESSION_FOLDER_TIME =
        DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss", Locale.ROOT);

    @Getter
    private final Path folder;

    private final ExecutorService writer;

    /**
     * Creates the folder of a session, and its parents if needed.
     *
     * @param resultsFolder the folder of the results (resultats)
     * @param start         the start of the session: its day and its time name the folder
     * @param name          the name of the game in the folder name (e.g. "Entrainement")
     */
    public SessionFolder(final Path resultsFolder, final LocalDateTime start, final String name) throws IOException {
        this.folder = create(resultsFolder, start, name);
        this.writer = Executors.newSingleThreadExecutor(runnable -> {
            final Thread thread = new Thread(runnable, "GazePlayEmmanuel-heatmaps");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * @return the folder of a session: a folder per day, and in it a folder named after the start of the session and
     *   its game, e.g. 2026-12-01\2026-12-01_10-38-02_Entrainement
     */
    static Path path(final Path resultsFolder, final LocalDateTime start, final String name) {
        return resultsFolder.resolve(start.format(DateTimeFormatter.ISO_LOCAL_DATE))
            .resolve(start.format(SESSION_FOLDER_TIME) + "_" + name);
    }

    /**
     * Creates the folder of a session; two sessions started in the same second get two different folders.
     */
    static Path create(final Path resultsFolder, final LocalDateTime start, final String name) throws IOException {
        final Path first = path(resultsFolder, start, name);
        Files.createDirectories(first.getParent());
        Path candidate = first;
        for (int number = 2; ; number++) {
            try {
                return Files.createDirectory(candidate);
            } catch (FileAlreadyExistsException e) {
                candidate = first.resolveSibling(first.getFileName() + "_" + number);
            }
        }
    }

    /**
     * Writes the heatmaps of a screen in the background: for each source with positions, the image of the screen with
     * its heatmap ({@code <prefix>-regard.png}, {@code <prefix>-souris.png}), and the heatmap alone on a white background
     * ({@code <prefix>-regard-fond-blanc.png}, {@code <prefix>-souris-fond-blanc.png}); the image alone when no position
     * was recorded. The positions are in pixels of the screen of reference, placed on the image by the scale and the offset
     * given.
     *
     * @param screenshot the image of the screen (game area), null: nothing is written
     */
    public void saveHeatmaps(final Image screenshot, final List<SessionRecorder.Sample> samples, final String prefix,
                             final Configuration config, final double scale, final double offsetX,
                             final double offsetY) {
        saveHeatmaps(null, screenshot, samples, prefix, config, scale, offsetX, offsetY);
    }

    /**
     * Same as {@link #saveHeatmaps(Image, List, String, Configuration, double, double, double)}, in the heatmaps folder
     * of a sub-folder of the session (e.g. Niveau2, 7/12/2026), or of the session itself when it is null.
     */
    public void saveHeatmaps(final String subFolder, final Image screenshot, final List<SessionRecorder.Sample> samples,
                             final String prefix, final Configuration config, final double scale,
                             final double offsetX, final double offsetY) {
        if (screenshot == null || writer.isShutdown()) {
            return;
        }
        try {
            final BufferedImage image = SwingFXUtils.fromFXImage(screenshot, null);
            final Path heatmaps = (subFolder == null ? folder : folder.resolve(subFolder)).resolve(HEATMAPS_FOLDER);
            boolean written = false;
            for (final String source : List.of(SessionRecorder.GAZE, SessionRecorder.MOUSE)) {
                final List<SessionRecorder.Sample> ofSource = samples.stream()
                    .filter(sample -> sample.source().equals(source)).toList();
                if (ofSource.isEmpty()) {
                    continue;
                }
                final HeatMapGrid grid = new HeatMapGrid(image.getWidth(), image.getHeight(),
                    image.getWidth() / (double) HEAT_MAP_COLUMNS);
                ofSource.forEach(sample -> grid.add((int) (offsetX + sample.x() * scale),
                    (int) (offsetY + sample.y() * scale)));
                final HeatMap heatMap = new HeatMap(grid.counts(), opacity(config), colors(config));
                final BufferedImage heat = SwingFXUtils.fromFXImage(heatMap.getImage(), null);
                final BufferedImage key = SwingFXUtils.fromFXImage(heatMap.getColorKey(
                    Math.max(20, image.getWidth() / 20), Math.max(40, image.getHeight() / 2)), null);
                final String name = prefix + "-" + source;
                writer.execute(() -> {
                    writeImage(withHeatMap(image, heat, key), heatmaps.resolve(name + ".png"));
                    writeImage(withHeatMap(white(image.getWidth(), image.getHeight()), heat, key),
                        heatmaps.resolve(name + WHITE_BACKGROUND + ".png"));
                });
                written = true;
            }
            if (!written) {
                writer.execute(() -> writeImage(image, heatmaps.resolve(prefix + ".png")));
            }
        } catch (RuntimeException e) {
            log.warn("Cannot save the heatmaps of the screen {}", prefix, e);
        }
    }

    /**
     * Waits for the images still being written (20 s at most).
     */
    public void close() {
        writer.shutdown();
        try {
            if (!writer.awaitTermination(20, TimeUnit.SECONDS)) {
                log.warn("Heatmaps of the session still being written");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * @return the image of the screen with the heatmap, smoothed, over it and its legend on the right (as
     * {@code Stats.addHeatMapToMetrics})
     */
    private static BufferedImage withHeatMap(final BufferedImage screenshot, final BufferedImage heat,
                                             final BufferedImage key) {
        final BufferedImage result = new BufferedImage(screenshot.getWidth(), screenshot.getHeight(),
            BufferedImage.TYPE_INT_ARGB);
        final Graphics2D graphics = result.createGraphics();
        graphics.drawImage(screenshot, 0, 0, null);
        final Kernel kernel = new Kernel(3, 3,
            new float[]{1 / 16f, 1 / 8f, 1 / 16f, 1 / 8f, 1 / 4f, 1 / 8f, 1 / 16f, 1 / 8f, 1 / 16f});
        final BufferedImage smoothed = new ConvolveOp(kernel).filter(heat, null);
        graphics.drawImage(smoothed, 0, 0, screenshot.getWidth(), screenshot.getHeight(), null);
        graphics.drawImage(key, result.getWidth() - key.getWidth(), (result.getHeight() - key.getHeight()) / 2, null);
        graphics.dispose();
        return result;
    }

    /**
     * @return a white image of the given size, the background of a heatmap without the game
     */
    private static BufferedImage white(final int width, final int height) {
        final BufferedImage white = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        final Graphics2D graphics = white.createGraphics();
        graphics.setColor(java.awt.Color.WHITE);
        graphics.fillRect(0, 0, width, height);
        graphics.dispose();
        return white;
    }

    private static void writeImage(final BufferedImage image, final Path file) {
        try {
            Files.createDirectories(file.getParent());
            ImageIO.write(image, "png", file.toFile());
        } catch (IOException e) {
            log.warn("Cannot write {}", file, e);
        }
    }

    private static double opacity(final Configuration config) {
        final Double opacity = config.getHeatMapOpacity();
        return opacity == null ? 0.7 : opacity;
    }

    private static List<Color> colors(final Configuration config) {
        final List<Color> colors = config.getHeatMapColors();
        if (colors == null || colors.size() < 2) {
            return List.of(Color.BLUE, Color.CYAN, Color.LIME, Color.YELLOW, Color.RED);
        }
        return colors;
    }
}
