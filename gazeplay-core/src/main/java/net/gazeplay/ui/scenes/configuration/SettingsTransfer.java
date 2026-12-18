package net.gazeplay.ui.scenes.configuration;

import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.AppMode;
import net.gazeplay.GazePlay;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.SettingsFile;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.games.GazePlayDirectories;
import net.gazeplay.ui.menus.MenuIcon;
import net.gazeplay.ui.menus.MenuMessageDialog;
import net.gazeplay.ui.menus.MenuStyle;

import java.io.File;
import java.io.IOException;

/**
 * The buttons "Save" and "Import" of the settings page (users' feedback of 17/12/2026): the settings of the active
 * profile in a file, to find them again in another profile or on another computer (see {@link SettingsFile}). The file
 * is the one of the mode of the session, games or evaluations.
 */
@Slf4j
final class SettingsTransfer {

    private static final String EXTENSION = ".properties";

    private final GazePlay gazePlay;

    private final Translator translator;

    SettingsTransfer(final GazePlay gazePlay, final Translator translator) {
        this.gazePlay = gazePlay;
        this.translator = translator;
    }

    /**
     * @return the button saving the settings of the mode in a file
     */
    Button createSaveButton() {
        final Button button = button("SettingsSave", "SettingsSaveHint" + suffix(), MenuIcon.SAVE);
        button.setOnAction(event -> chooseAndSave(gazePlay.getPrimaryStage(), kind()));
        return button;
    }

    /**
     * @return the button importing in the profile a file of settings of the mode
     */
    Button createImportButton() {
        final Button button = button("SettingsImport", "SettingsImportHint" + suffix(), MenuIcon.UPLOAD_FILE);
        button.setOnAction(event -> chooseAndImport());
        return button;
    }

    /**
     * Adds to a question that will replace settings a button saving them first; the question stays open.
     */
    void addSaveAction(final MenuMessageDialog dialog, final SettingsFile.Kind kind) {
        dialog.addAction(translator.translate("SettingsSaveCurrent"), MenuIcon.SAVE, owner -> chooseAndSave(owner, kind));
    }

    private Button button(final String textKey, final String hintKey, final MenuIcon icon) {
        final Button button = new Button(translator.translate(textKey), icon.create(20));
        button.getStyleClass().addAll("gp-button", "gp-button-secondary");
        button.setTooltip(MenuStyle.tooltip(translator.translate(hintKey)));
        return button;
    }

    private SettingsFile.Kind kind() {
        return gazePlay.getMode() == AppMode.EVALUATIONS ? SettingsFile.Kind.EVAL : SettingsFile.Kind.LEARNING;
    }

    /**
     * @return the end of the translation keys having one text for each mode
     */
    private String suffix() {
        return kind() == SettingsFile.Kind.EVAL ? "Eval" : "Learning";
    }

    private void chooseAndSave(final Stage owner, final SettingsFile.Kind kind) {
        final FileChooser chooser = fileChooser("SettingsSaveCurrent");
        chooser.setInitialFileName(kind.fileName(profileName()));
        final File chosen = chooser.showSaveDialog(owner);
        if (chosen != null) {
            save(owner, kind, chosen);
        }
    }

    /**
     * Writes the settings of the profile in a file, then says where they are.
     */
    void save(final Stage owner, final SettingsFile.Kind kind, final File file) {
        try {
            SettingsFile.save(ActiveConfigurationContext.getInstance(), kind, file);
        } catch (final IOException e) {
            log.error("Cannot save the settings in {}", file, e);
            inform(owner, "SettingsSave", true, translator.translate("SettingsSaveFailed") + "\n" + file);
            return;
        }
        log.info("Settings ({}) saved in {}", kind, file);
        inform(owner, "SettingsSave", false, forProfile("SettingsSaveDone") + "\n" + file);
    }

    private void chooseAndImport() {
        final File chosen = fileChooser("SettingsImport").showOpenDialog(gazePlay.getPrimaryStage());
        if (chosen != null) {
            importFrom(chosen);
        }
    }

    /**
     * Checks a file, asks before replacing the settings of the profile, then replaces them and shows the page again.
     */
    void importFrom(final File file) {
        final Stage owner = gazePlay.getPrimaryStage();
        final SettingsFile.Content content;
        try {
            content = SettingsFile.read(file, kind());
        } catch (final SettingsFile.InvalidFileException e) {
            log.warn("Settings not imported: {}", e.getMessage());
            refuse(owner, switch (e.getReason()) {
                case NOT_SETTINGS -> "SettingsImportNotSettings";
                case OTHER_KIND -> kind() == SettingsFile.Kind.EVAL ? "SettingsImportIsLearning" : "SettingsImportIsEval";
                case NEWER_VERSION -> "SettingsImportNewer";
            });
            return;
        } catch (final IOException e) {
            log.error("Cannot read the settings of {}", file, e);
            refuse(owner, "SettingsImportFailed");
            return;
        }
        if (!confirm(owner, file)) {
            return;
        }
        try {
            SettingsFile.apply(content, ActiveConfigurationContext.getInstance());
        } catch (final IOException e) {
            log.error("Cannot write the settings imported from {}", file, e);
            refuse(owner, "SettingsImportFailed");
            return;
        }
        log.info("{} settings imported from {}, ignored: {}", content.values().size(), file, content.ignored());
        gazePlay.onSettingsImported();
        String message = forProfile("SettingsImportDone");
        if (!content.ignored().isEmpty()) {
            message += "\n\n" + translator.translate("SettingsImportIgnored") + "\n"
                + String.join("\n", content.ignored());
        }
        inform(owner, "SettingsImport", false, message);
    }

    private boolean confirm(final Stage owner, final File file) {
        final MenuMessageDialog dialog = new MenuMessageDialog(owner, translator.translate("SettingsImport"),
            forProfile("SettingsImportConfirm" + suffix()) + "\n" + file.getName() + "\n\n"
                + translator.translate("SettingsImportShared" + suffix()),
            false, translator.translate("SettingsImport"), translator.translate("Cancel"),
            translator.translate("Close"));
        addSaveAction(dialog, kind());
        dialog.showAndWait();
        return dialog.isAccepted();
    }

    /**
     * @return a window choosing a file of settings, opened in the folder holding the GazePlay folder (Documents)
     */
    private FileChooser fileChooser(final String titleKey) {
        final FileChooser chooser = new FileChooser();
        chooser.setTitle(translator.translate(titleKey));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
            translator.translate("SettingsFileType") + " (*" + EXTENSION + ")", "*" + EXTENSION));
        final File folder = GazePlayDirectories.getGazePlayFolder().getAbsoluteFile().getParentFile();
        if (folder != null && folder.isDirectory()) {
            chooser.setInitialDirectory(folder);
        }
        return chooser;
    }

    private String profileName() {
        final String name = ActiveConfigurationContext.getInstance().getUserName();
        return name == null || name.isBlank() ? translator.translate("DefaultUser") : name;
    }

    private String forProfile(final String key) {
        return translator.translate(key).replace("{0}", profileName());
    }

    private void refuse(final Stage owner, final String key) {
        inform(owner, "SettingsImport", true, translator.translate(key) + "\n\n"
            + translator.translate("SettingsImportNothingChanged"));
    }

    private void inform(final Stage owner, final String titleKey, final boolean error, final String message) {
        MenuMessageDialog.inform(owner, translator.translate(titleKey), message, error,
            translator.translate("OkButton"), translator.translate("Close"));
    }
}
