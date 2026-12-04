package net.gazeplay;

import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.lang.ref.WeakReference;

import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * The menu built again at the end of each game must let the former one go (maintainer's report of 2/12/2026: after
 * about 28 games launched from the same menu, the menu ran out of its 1 GB, OutOfMemoryError while decoding the
 * thumbnails, and no game could be launched any more). The former menus were kept by listeners of objects living as
 * long as the application: the translator (every translated text), the window (full screen button) and the music
 * manager (music row of the menu). The real application (CompositionRoot) on the default profile of the test folder.
 */
@ExtendWith(ApplicationExtension.class)
class MenuMemoryTest {

    private static final int GAMES = 3;

    private Stage stage;

    @Start
    void start(Stage stage) {
        this.stage = stage;
        stage.setScene(new Scene(new Pane(), 1200, 700));
        stage.show();
    }

    @Test
    void shouldLetTheFormerMenuOfTheGamesAndTheSettingsGoAfterEachGame() throws Exception {
        final GazePlay gazePlay = startIn(AppMode.GAMES);
        final WeakReference<Object> firstMenu = new WeakReference<>(gazePlay.homeMenuScreen);
        final WeakReference<Object> firstSettings = new WeakReference<>(gazePlay.configurationContext);

        endGames(gazePlay);

        collectGarbage(firstMenu, firstSettings);
        assertNull(firstMenu.get(), "the menu of before the games is still in memory");
        assertNull(firstSettings.get(), "the settings page of before the games is still in memory");
    }

    @Test
    void shouldLetTheFormerMenuOfTheEvaluationsGoAfterEachEvaluation() throws Exception {
        final GazePlay gazePlay = startIn(AppMode.EVALUATIONS);
        final WeakReference<Object> firstMenu = new WeakReference<>(gazePlay.evalMenuScreen);
        final WeakReference<Object> firstSettings = new WeakReference<>(gazePlay.configurationContext);

        endGames(gazePlay);

        collectGarbage(firstMenu, firstSettings);
        assertNull(firstMenu.get(), "the menu of before the evaluations is still in memory");
        assertNull(firstSettings.get(), "the settings page of before the evaluations is still in memory");
    }

    /**
     * An evaluation imported from the menu of the evaluations builds the settings page again (4/12/2026): the former
     * page, shown then left, must be let go, even after several imports.
     */
    @Test
    void shouldLetTheFormerSettingsPageGoAfterAnImport() throws Exception {
        final GazePlay gazePlay = startIn(AppMode.EVALUATIONS);
        WaitForAsyncUtils.asyncFx(gazePlay::onDisplayConfigurationManagement).get();
        WaitForAsyncUtils.waitForFxEvents();
        final WeakReference<Object> firstSettings = new WeakReference<>(gazePlay.configurationContext);

        for (int i = 0; i < GAMES; i++) {
            WaitForAsyncUtils.asyncFx(() -> {
                gazePlay.onReturnToMenu();
                gazePlay.refreshSettingsPage();
                gazePlay.onDisplayConfigurationManagement();
            }).get();
            WaitForAsyncUtils.waitForFxEvents();
        }
        // The settings page left, as when the user goes back to the menu
        WaitForAsyncUtils.asyncFx(gazePlay::onReturnToMenu).get();
        WaitForAsyncUtils.waitForFxEvents();

        collectGarbage(firstSettings);
        assertNull(firstSettings.get(), "the settings page of before the imports is still in memory");
    }

    /**
     * The profile page and the page choosing the mode are built again each time they are shown: the former ones must
     * be let go (4/12/2026: their logo followed the height of the window by a listener, which kept the whole page).
     */
    @Test
    void shouldLetTheFormerProfileAndModePagesGo() throws Exception {
        final GazePlay gazePlay = startIn(AppMode.GAMES);
        final WeakReference<Object> firstModePage = WaitForAsyncUtils.asyncFx(() -> {
            gazePlay.goToModePage();
            return new WeakReference<Object>(stage.getScene().getRoot());
        }).get();
        final WeakReference<Object> firstProfilePage = WaitForAsyncUtils.asyncFx(() -> {
            gazePlay.chooseMode(AppMode.GAMES);
            return new WeakReference<Object>(stage.getScene().getRoot());
        }).get();
        WaitForAsyncUtils.waitForFxEvents();

        for (int i = 0; i < GAMES; i++) {
            WaitForAsyncUtils.asyncFx(() -> {
                gazePlay.goToModePage();
                gazePlay.chooseMode(AppMode.GAMES);
            }).get();
            WaitForAsyncUtils.waitForFxEvents();
        }
        WaitForAsyncUtils.asyncFx(gazePlay::onReturnToMenu).get();
        WaitForAsyncUtils.waitForFxEvents();

        collectGarbage(firstModePage, firstProfilePage);
        assertNull(firstModePage.get(), "the former page choosing the mode is still in memory");
        assertNull(firstProfilePage.get(), "the former profile page is still in memory");
    }

    /**
     * @return the application started as by a user: the mode, the default profile, the menu
     */
    private GazePlay startIn(final AppMode mode) throws Exception {
        final GazePlay gazePlay = WaitForAsyncUtils.asyncFx(() -> {
            ActiveConfigurationContext.switchToDefaultUser();
            final GazePlay application = new CompositionRoot().getGazePlay();
            application.setPrimaryStage(stage);
            application.setPrimaryScene(stage.getScene());
            application.goToModePage();
            application.chooseMode(mode);
            application.onReturnToMenu();
            return application;
        }).get();
        WaitForAsyncUtils.waitForFxEvents();
        return gazePlay;
    }

    /**
     * Ends a game several times, as when the JVM of each game ends: the menu and the settings page are built again.
     */
    private static void endGames(final GazePlay gazePlay) throws Exception {
        for (int i = 0; i < GAMES; i++) {
            WaitForAsyncUtils.asyncFx(gazePlay::onGameProcessEnded).get();
            WaitForAsyncUtils.waitForFxEvents();
        }
    }

    /**
     * Asks the garbage collector to run until the references are cleared, 5 s at most.
     */
    private static void collectGarbage(final WeakReference<?>... references) throws InterruptedException {
        final long end = System.currentTimeMillis() + 5_000;
        while (System.currentTimeMillis() < end) {
            boolean cleared = true;
            for (final WeakReference<?> reference : references) {
                cleared &= reference.get() == null;
            }
            if (cleared) {
                return;
            }
            System.gc();
            Thread.sleep(100);
        }
    }
}
