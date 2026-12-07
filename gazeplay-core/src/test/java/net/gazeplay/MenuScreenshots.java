package net.gazeplay;

import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.utils.games.GazePlayDirectories;
import net.gazeplay.components.CssUtil;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Captures of the menus (menu of the games, settings, statistics; GazePlayEmmanuel has no mode page, no profile page
 * and no evaluation since 1/12/2026), without any window (Monocle), to compare their look before and after a change (docs/suivi/REFONTE_GRAPHIQUE.md). Run by the
 * {@code menuScreenshots} Gradle task, one JVM per theme and width; not a test.
 * <p>
 * Arguments: the output folder, then {@code light} or {@code dark}. The size of the screen is the one of Monocle
 * ({@code headless.geometry}); user.home and gazeplay.folder are given by the task.
 */
public final class MenuScreenshots {

    private static final long SETTLE_MILLIS = 2500;

    private MenuScreenshots() {
    }

    public static void main(final String[] args) throws Exception {
        final File output = new File(args[0]);
        final boolean dark = "dark".equals(args[1]);
        if (!output.isDirectory() && !output.mkdirs()) {
            throw new IOException("Cannot create " + output);
        }

        final File gazePlayFolder = GazePlayDirectories.getGazePlayFolder();
        if (!gazePlayFolder.isDirectory() && !gazePlayFolder.mkdirs()) {
            throw new IOException("Cannot create " + gazePlayFolder);
        }
        // menu.color: another main color than the default one
        final String color = System.getProperty("menu.color", "");
        final String colorSetting = color.isEmpty() ? "" : "CSS_FILE=builtin:" + color + "\n";
        Files.writeString(new File(gazePlayFolder, "GazePlay.properties").toPath(),
            "EYE_TRACKER=mouse_control\nLANGUAGE=fra\nCOUNTRY=FR\nDARK_THEME_ENABLED=" + dark + "\n" + colorSetting,
            StandardCharsets.UTF_8);

        final CompletableFuture<Void> started = new CompletableFuture<>();
        Platform.startup(() -> started.complete(null));
        started.get(30, TimeUnit.SECONDS);

        final CompositionRoot root = onFx(CompositionRoot::new);
        final GazePlay gazePlay = root.getGazePlay();
        onFx(() -> {
            final Stage stage = new Stage();
            final Rectangle2D bounds = Screen.getPrimary().getBounds();
            final Scene scene = new Scene(new Pane(), bounds.getWidth(), bounds.getHeight(), Color.BLACK);
            CssUtil.setPreferredStylesheets(ActiveConfigurationContext.getInstance(), scene);
            stage.setScene(scene);
            gazePlay.setPrimaryScene(scene);
            gazePlay.setPrimaryStage(stage);
            gazePlay.goToMenu();
            return null;
        });
        capture(gazePlay, output, "1-menu");
        // The other orientation of the cards: the menu is built again
        onFx(() -> {
            ActiveConfigurationContext.getInstance().setMenuButtonsOrientation("VERTICAL");
            gazePlay.refreshMenu();
            gazePlay.onReturnToMenu();
            ActiveConfigurationContext.getInstance().setMenuButtonsOrientation("HORIZONTAL");
            return null;
        });
        capture(gazePlay, output, "1b-menu-vertical");
        onFx(() -> {
            gazePlay.onDisplayConfigurationManagement();
            return null;
        });
        capture(gazePlay, output, "2-parametres");
        // The other sections of the settings, one capture each
        final int sections = onFx(() -> gazePlay.getPrimaryScene().getRoot()
            .lookupAll(".gp-settings-nav-item").size());
        for (int i = 1; i < sections; i++) {
            final int index = i;
            onFx(() -> {
                ((ToggleButton) List.copyOf(gazePlay.getPrimaryScene().getRoot()
                    .lookupAll(".gp-settings-nav-item")).get(index)).fire();
                return null;
            });
            capture(gazePlay, output, "2-parametres-" + (i + 1));
        }
        captureVariants(gazePlay, output, "net.gazeplay.games.follow.FollowGameSpecSource", "4-variantes");
        captureVariants(gazePlay, output, "net.gazeplay.games.oddoneout.OddOneOutGameSpecSource",
            "5-variantes-intrus");
        captureStatistics(gazePlay, output);
        System.exit(0);
    }

    /**
     * The statistics screen (refonte of 16/11/2026) of an example game of "Where is the animal?": simple mode, then
     * the advanced mode with the durations, the positions and the chi-squared test. Mouse and gaze, so that the choice
     * of the source of the heat map shows.
     */
    private static void captureStatistics(final GazePlay gazePlay, final File output) throws Exception {
        final File heatmap = File.createTempFile("heatmap", ".png");
        heatmap.deleteOnExit();
        ImageIO.write(exampleHeatmap(), "png", heatmap);
        final net.gazeplay.stats.SelectionGamesStats stats = org.mockito.Mockito.mock(
            net.gazeplay.stats.SelectionGamesStats.class);
        org.mockito.Mockito.when(stats.getCurrentGameNameCode()).thenReturn("WhereIsTheAnimal");
        org.mockito.Mockito.when(stats.getCurrentGameVariant())
            .thenReturn("GroupedGameVariant:Farm:WhereIsItEnd10:2x3:-");
        org.mockito.Mockito.when(stats.computeTotalElapsedDuration()).thenReturn(222_000L);
        org.mockito.Mockito.when(stats.getNbGoalsReached()).thenReturn(10);
        org.mockito.Mockito.when(stats.getNbGoalsToReach()).thenReturn(10);
        org.mockito.Mockito.when(stats.getNbMistakes()).thenReturn(2);
        org.mockito.Mockito.when(stats.getRoundsTotalAdditiveDuration()).thenReturn(184_000L);
        org.mockito.Mockito.when(stats.computeRoundsDurationAverageDuration()).thenReturn(18_400L);
        org.mockito.Mockito.when(stats.computeRoundsDurationMedianDuration()).thenReturn(16_500L);
        org.mockito.Mockito.when(stats.computeRoundsDurationStandardDeviation()).thenReturn(5_700.0);
        org.mockito.Mockito.when(stats.getOriginalDurationsBetweenGoals()).thenReturn(List.of(22_000L, 15_000L,
            19_000L, 31_000L, 14_000L, 17_000L, 12_000L, 25_000L, 16_000L, 13_000L));
        org.mockito.Mockito.when(stats.getSavedStatsInfo()).thenReturn(new net.gazeplay.commons.utils.stats
            .SavedStatsInfo(null, heatmap, heatmap, heatmap, null, null, null));
        final java.util.LinkedList<net.gazeplay.commons.utils.FixationPoint> fixations = new java.util.LinkedList<>();
        for (int i = 0; i < 60; i++) {
            // In memory, x holds the vertical position and y the horizontal one (FixationPoint)
            fixations.add(new net.gazeplay.commons.utils.FixationPoint(1_000L + i * 3_500L, 400,
                250 + (int) (180 * Math.sin(i / 3.0)), 800 + (int) (500 * Math.cos(i / 5.0))));
        }
        org.mockito.Mockito.when(stats.getFixationSequence()).thenReturn(new java.util.ArrayList<>(List.of(
            new java.util.LinkedList<>(), fixations)));
        final net.gazeplay.commons.utils.stats.ChiReport chi = new net.gazeplay.commons.utils.stats.ChiReport();
        chi.addChiObs(4.5);
        chi.addChiLevel(1);
        org.mockito.Mockito.when(stats.getChiReport()).thenReturn(chi);

        onFx(() -> {
            ActiveConfigurationContext.switchToDefaultUser();
            ActiveConfigurationContext.getInstance().setEyeTracker("tobii");
            gazePlay.onDisplayStats(net.gazeplay.ui.scenes.stats.StatsContextFactory.newInstance(gazePlay, stats));
            return null;
        });
        capture(gazePlay, output, "3-statistiques-simple");
        clickToggle(gazePlay, gazePlay.getTranslator().translate("StatsAdvanced"));
        capture(gazePlay, output, "3-statistiques-avance");
        clickToggle(gazePlay, gazePlay.getTranslator().translate("StatsTabPositions"));
        capture(gazePlay, output, "3-statistiques-avance-positions");
        clickToggle(gazePlay, gazePlay.getTranslator().translate("StatsTabChi2"));
        capture(gazePlay, output, "3-statistiques-avance-khi2");
    }

    /**
     * The window of the variants of a game ("Suivre le chemin", "Trouvez l'intrus"), with its first group, then with
     * "Enchaîner les niveaux" (its last switch).
     */
    private static void captureVariants(final GazePlay gazePlay, final File output, final String specSource,
                                        final String name) throws Exception {
        final GameSpec spec = ((GameSpecSource) Class.forName(specSource)
            .getDeclaredConstructor().newInstance()).getGameSpec();
        final net.gazeplay.ui.scenes.gamemenu.GameVariantDialog dialog = onFx(() -> {
            final net.gazeplay.ui.scenes.gamemenu.GameVariantDialog window =
                new net.gazeplay.ui.scenes.gamemenu.GameVariantDialog(gazePlay,
                    org.mockito.Mockito.mock(net.gazeplay.ui.scenes.gamemenu.GameMenuController.class),
                    gazePlay.getPrimaryStage(), spec, gazePlay.getPrimaryScene().getRoot(),
                    spec.getGameVariantGenerator().getVariantChooseText());
            window.show();
            return window;
        });
        captureWindow(dialog, output, name);
        onFx(() -> {
            final List<javafx.scene.control.RadioButton> switches = dialog.getScene().getRoot()
                .lookupAll(".radio-button").stream().map(javafx.scene.control.RadioButton.class::cast).toList();
            switches.get(switches.size() - 1).fire();
            return null;
        });
        captureWindow(dialog, output, name + "-enchainer");
        onFx(() -> {
            dialog.close();
            return null;
        });
    }

    private static void captureWindow(final Stage window, final File output, final String name) throws Exception {
        Thread.sleep(SETTLE_MILLIS);
        final WritableImage image = onFx(() -> window.getScene().snapshot(null));
        final File file = new File(output, name + ".png");
        ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);
        System.out.println("Capture : " + file);
    }

    private static void clickToggle(final GazePlay gazePlay, final String text) throws Exception {
        onFx(() -> {
            gazePlay.getPrimaryScene().getRoot().lookupAll(".toggle-button").stream()
                .map(ToggleButton.class::cast).filter(button -> text.equals(button.getText()))
                .findFirst().orElseThrow().fire();
            return null;
        });
    }

    /**
     * @return an example of the image of the results: a grid of 6 cards and the band of the question, with warm spots
     */
    private static java.awt.image.BufferedImage exampleHeatmap() {
        final int width = 1600;
        final int height = 900;
        final java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(width, height,
            java.awt.image.BufferedImage.TYPE_INT_RGB);
        final java.awt.Graphics2D g = image.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new java.awt.Color(0xEA, 0xF1, 0xE6));
        g.fillRect(0, 0, width, height);
        for (int line = 0; line < 2; line++) {
            for (int column = 0; column < 3; column++) {
                g.setColor(java.awt.Color.WHITE);
                g.fillRoundRect(40 + column * 520, 40 + line * 340, 480, 300, 40, 40);
            }
        }
        g.setColor(new java.awt.Color(0xF6, 0xEF, 0xE4));
        g.fillRect(0, 760, width, 140);
        final int[][] spots = {{800, 190, 200}, {280, 530, 130}, {1320, 180, 100}, {820, 830, 110}};
        for (final int[] spot : spots) {
            final java.awt.RadialGradientPaint paint = new java.awt.RadialGradientPaint(spot[0], spot[1], spot[2],
                new float[]{0f, 0.4f, 1f}, new java.awt.Color[]{new java.awt.Color(214, 40, 40, 210),
                new java.awt.Color(247, 127, 0, 140), new java.awt.Color(252, 191, 73, 0)});
            g.setPaint(paint);
            g.fillOval(spot[0] - spot[2], spot[1] - spot[2], spot[2] * 2, spot[2] * 2);
        }
        g.dispose();
        return image;
    }

    private static void capture(final GazePlay gazePlay, final File output, final String name)
        throws Exception {
        Thread.sleep(SETTLE_MILLIS);
        final WritableImage image = onFx(() -> gazePlay.getPrimaryScene().snapshot(null));
        final File file = new File(output, name + ".png");
        ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", file);
        System.out.println("Capture : " + file);
    }

    private static <T> T onFx(final Callable<T> action) throws Exception {
        final CompletableFuture<T> result = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                result.complete(action.call());
            } catch (final Throwable e) {
                result.completeExceptionally(e);
            }
        });
        return result.get(60, TimeUnit.SECONDS);
    }
}
