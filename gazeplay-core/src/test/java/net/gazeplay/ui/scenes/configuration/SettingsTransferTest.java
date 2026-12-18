package net.gazeplay.ui.scenes.configuration;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.stage.Window;
import net.gazeplay.AppMode;
import net.gazeplay.GazePlay;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.configuration.ConfigurationSource;
import net.gazeplay.commons.configuration.SettingsFile;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.ui.menus.MenuMessageDialog;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;
import org.testfx.util.WaitForAsyncUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * The buttons "Save" and "Import" of the settings page: the question before the import, and the messages.
 */
@ExtendWith(ApplicationExtension.class)
class SettingsTransferTest {

    @TempDir
    File folder;

    private Stage stage;
    private final GazePlay gazePlay = mock(GazePlay.class);
    private final Translator translator = mock(Translator.class);
    private final List<String> messages = new ArrayList<>();
    private Configuration config;
    private File file;

    @Start
    void start(final Stage stage) {
        this.stage = stage;
        stage.setScene(new Scene(new Pane(), 800, 600));
        stage.show();
    }

    @BeforeEach
    void setup() throws Exception {
        when(translator.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(gazePlay.getPrimaryStage()).thenReturn(stage);
        when(gazePlay.getMode()).thenReturn(AppMode.GAMES);
        file = new File(folder, "saved.properties");
        final Configuration other =
            ConfigurationSource.createFromPropertiesResource(new File(folder, "other.properties"));
        other.setFixationLength(700);
        SettingsFile.save(other, SettingsFile.Kind.LEARNING, file);
        config = ConfigurationSource.createFromPropertiesResource(new File(folder, "active.properties"));
        ActiveConfigurationContext.setInstance(config);
    }

    @AfterEach
    void restoreGlobalState() {
        ActiveConfigurationContext.switchToDefaultUser();
    }

    /**
     * Runs an action opening windows waited for: each one is answered as soon as it is shown.
     */
    private void run(final Runnable action, final Consumer<MenuMessageDialog> answer) throws Exception {
        WaitForAsyncUtils.asyncFx(() -> {
            answerNext(answer);
            action.run();
        }).get();
    }

    private void answerNext(final Consumer<MenuMessageDialog> answer) {
        Platform.runLater(() -> Window.getWindows().stream()
            .filter(window -> window instanceof MenuMessageDialog && window.isShowing())
            .map(MenuMessageDialog.class::cast).findFirst().ifPresent(dialog -> {
                messages.add(dialog.getMessageLabel().getText());
                answerNext(answer);
                answer.accept(dialog);
            }));
    }

    private SettingsTransfer transfer() {
        return new SettingsTransfer(gazePlay, translator);
    }

    @Test
    void shouldImportAfterTheQuestion() throws Exception {
        run(() -> transfer().importFrom(file), dialog -> dialog.getOkButton().fire());

        assertEquals(700, config.getFixationLength());
        verify(gazePlay).onSettingsImported();
        assertEquals(2, messages.size());
        assertTrue(messages.get(0).startsWith("SettingsImportConfirmLearning\nsaved.properties"), messages.get(0));
        assertEquals("SettingsImportDone", messages.get(1));
    }

    @Test
    void shouldChangeNothingWhenTheQuestionIsCancelled() throws Exception {
        run(() -> transfer().importFrom(file), dialog -> dialog.getCancelButton().fire());

        assertEquals(Configuration.DEFAULT_VALUE_FIXATION_LENGTH, config.getFixationLength());
        verify(gazePlay, never()).onSettingsImported();
        assertEquals(1, messages.size());
    }

    @Test
    void shouldRefuseTheFileOfTheGamesInTheModeOfTheEvaluations() throws Exception {
        when(gazePlay.getMode()).thenReturn(AppMode.EVALUATIONS);

        run(() -> transfer().importFrom(file), dialog -> dialog.getOkButton().fire());

        assertEquals(List.of("SettingsImportIsLearning\n\nSettingsImportNothingChanged"), messages);
        assertEquals(Configuration.DEFAULT_VALUE_FIXATION_LENGTH, config.getFixationLength());
        verify(gazePlay, never()).onSettingsImported();
    }

    @Test
    void shouldSaveThenSayWhere() throws Exception {
        final File target = new File(folder, "GazePlayLearning-Marie.properties");
        config.setFixationLength(900);

        run(() -> transfer().save(stage, SettingsFile.Kind.LEARNING, target), dialog -> dialog.getOkButton().fire());

        assertEquals("900", SettingsFile.read(target, SettingsFile.Kind.LEARNING).values().get("FIXATION_LENGTH"));
        assertEquals(List.of("SettingsSaveDone\n" + target), messages);
    }

    /**
     * The button saving the settings is on the left of the others, and does not answer the question.
     */
    @Test
    void shouldOfferToSaveWithoutClosingTheQuestion() throws Exception {
        WaitForAsyncUtils.asyncFx(() -> {
            final MenuMessageDialog dialog =
                new MenuMessageDialog(stage, "Reset", "Sure?", false, "Yes", "Cancel", "Close");
            final List<Stage> owners = new ArrayList<>();
            final Button save = dialog.addAction("Save", net.gazeplay.ui.menus.MenuIcon.SAVE, owners::add);
            dialog.show();
            save.fire();
            assertEquals(List.of((Stage) dialog), owners);
            assertTrue(dialog.isShowing());
            assertFalse(dialog.isAccepted());
            assertSame(save, ((HBox) save.getParent()).getChildren().get(0));
            dialog.close();
        }).get();
    }
}
