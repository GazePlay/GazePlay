package net.gazeplay;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Labeled;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.configuration.ConfigurationSource;
import net.gazeplay.commons.configuration.SettingsFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A file of settings imported from the settings page acts at once, without restarting (17/12/2026).
 */
@ExtendWith(ApplicationExtension.class)
class SettingsImportTest {

    @TempDir
    File folder;

    private Stage stage;

    @Start
    void start(final Stage stage) {
        this.stage = stage;
        stage.setScene(new Scene(new Pane(), 1280, 720));
        stage.show();
    }

    @Test
    void shouldShowTheSettingsPageAgainWithTheImportedSettings() throws Exception {
        final File before = new File(folder, "before.properties");
        final File imported = new File(folder, "imported.properties");
        WaitForAsyncUtils.asyncFx(() -> {
            ActiveConfigurationContext.switchToDefaultUser();
            SettingsFile.save(ActiveConfigurationContext.getInstance(), SettingsFile.Kind.LEARNING, before);
            try {
                ActiveConfigurationContext.getInstance().setLanguage(Configuration.LANGUAGE_FRENCH);
                final GazePlay gazePlay = new CompositionRoot().getGazePlay();
                gazePlay.setPrimaryStage(stage);
                gazePlay.setPrimaryScene(stage.getScene());
                gazePlay.chooseMode(AppMode.GAMES);
                gazePlay.onReturnToMenu();
                gazePlay.onDisplayConfigurationManagement();
                final Parent formerPage = stage.getScene().getRoot();
                assertTrue(shows(formerPage, "Sauvegarder"));

                final Configuration other =
                    ConfigurationSource.createFromPropertiesResource(new File(folder, "other.properties"));
                other.setLanguage(Configuration.LANGUAGE_ENGLISH);
                SettingsFile.save(other, SettingsFile.Kind.LEARNING, imported);
                SettingsFile.apply(SettingsFile.read(imported, SettingsFile.Kind.LEARNING),
                    ActiveConfigurationContext.getInstance());
                gazePlay.onSettingsImported();

                final Parent page = stage.getScene().getRoot();
                assertNotSame(formerPage, page);
                assertTrue(shows(page, "Save"));
                assertFalse(shows(page, "Sauvegarder"));
                gazePlay.onReturnToMenu();
                assertNotSame(page, stage.getScene().getRoot());
            } finally {
                SettingsFile.apply(SettingsFile.read(before, SettingsFile.Kind.LEARNING),
                    ActiveConfigurationContext.getInstance());
            }
            return null;
        }).get();
    }

    private static boolean shows(final Parent root, final String text) {
        return root.lookupAll(".button").stream().anyMatch(node -> node instanceof Labeled labeled
            && text.equals(labeled.getText()));
    }
}
