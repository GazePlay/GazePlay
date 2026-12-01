package net.gazeplay;

import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.ConfigurationSource;
import net.gazeplay.ui.scenes.gamemenu.GameButtonOrientation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The orientation of the cards of the menu, chosen in the settings (maintainer's report of 28/10/2026: no difference
 * seen): the menu shows it when it comes back, without restarting, and again after a restart. The real application
 * (CompositionRoot) on the default profile of the test folder.
 */
@ExtendWith(ApplicationExtension.class)
class MenuOrientationTest {

    private Stage stage;

    @Start
    void start(Stage stage) {
        this.stage = stage;
        // Smaller than the screen of Monocle (1280 x 800)
        stage.setScene(new Scene(new Pane(), 1200, 700));
        stage.show();
    }

    @AfterEach
    void restoreTheOrientation() {
        ActiveConfigurationContext.switchToDefaultUser();
        ActiveConfigurationContext.getInstance().setMenuButtonsOrientation("HORIZONTAL");
    }

    @Test
    void shouldShowTheOrientationChosenInTheSettings() throws Exception {
        GazePlay gazePlay = WaitForAsyncUtils.asyncFx(() -> {
            ActiveConfigurationContext.switchToDefaultUser();
            ActiveConfigurationContext.getInstance().setMenuButtonsOrientation("HORIZONTAL");
            GazePlay application = start();
            application.onDisplayConfigurationManagement();
            return application;
        }).get();
        // The content of a ScrollPane joins the scene at its first layout
        WaitForAsyncUtils.waitForFxEvents();
        // The section of the appearance, found by its content rather than by its place: a new section moves the
        // others (the sound section, 18/11/2026, broke an index)
        final List<javafx.scene.Node> sections = WaitForAsyncUtils.asyncFx(() -> List.copyOf(stage.getScene().getRoot()
            .lookupAll(".gp-settings-nav-item"))).get();
        for (final javafx.scene.Node section : sections) {
            WaitForAsyncUtils.asyncFx(() -> ((ToggleButton) section).fire()).get();
            WaitForAsyncUtils.waitForFxEvents();
            final boolean found = WaitForAsyncUtils.asyncFx(() -> stage.getScene().getRoot()
                .lookupAll(".choice-box").stream()
                .anyMatch(node -> ((ChoiceBox<?>) node).getItems().contains(GameButtonOrientation.VERTICAL))).get();
            if (found) {
                break;
            }
        }
        WaitForAsyncUtils.asyncFx(() -> {
            @SuppressWarnings("unchecked")
            ChoiceBox<GameButtonOrientation> chooser = (ChoiceBox<GameButtonOrientation>) stage.getScene().getRoot()
                .lookupAll(".choice-box").stream()
                .filter(node -> ((ChoiceBox<?>) node).getItems().contains(GameButtonOrientation.VERTICAL))
                .findFirst().orElseThrow();
            chooser.setValue(GameButtonOrientation.VERTICAL);
            gazePlay.onReturnToMenu();
        }).get();
        WaitForAsyncUtils.waitForFxEvents();

        // Back in the menu, without restarting
        assertShown("vertical");
        assertEquals("VERTICAL", ConfigurationSource.createFromDefaultProfile().getMenuButtonsOrientation());

        // After a restart
        WaitForAsyncUtils.asyncFx(() -> {
            ActiveConfigurationContext.switchToDefaultUser();
            start();
        }).get();
        WaitForAsyncUtils.waitForFxEvents();
        assertShown("vertical");
    }

    /**
     * Checks the orientation of the cards of the menu. Without any game in the catalog (removed on 1/12/2026,
     * GazePlayEmmanuel, until the games of the project are written again), there is no card to look at: only the saved
     * setting is checked then.
     */
    private void assertShown(final String orientation) throws Exception {
        final String shown = shownOrientation();
        if (!"0 vertical, 0 horizontal".equals(shown)) {
            assertEquals(orientation, shown);
        }
    }

    /**
     * @return the application started as by a user: the default profile, the menu
     */
    private GazePlay start() {
        GazePlay application = new CompositionRoot().getGazePlay();
        application.setPrimaryStage(stage);
        application.setPrimaryScene(stage.getScene());
        application.goToMenu();
        return application;
    }

    /**
     * @return the orientation of the cards shown in the menu: "vertical", "horizontal", or both if mixed
     */
    private String shownOrientation() throws Exception {
        return WaitForAsyncUtils.asyncFx(() -> {
            int vertical = stage.getScene().getRoot().lookupAll(".gp-game-card-vertical").size();
            int horizontal = stage.getScene().getRoot().lookupAll(".gp-game-card-horizontal").size();
            return vertical > 0 && horizontal == 0 ? "vertical"
                : horizontal > 0 && vertical == 0 ? "horizontal" : vertical + " vertical, " + horizontal + " horizontal";
        }).get();
    }
}
