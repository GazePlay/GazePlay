package net.gazeplay.ui.scenes.configuration;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.Property;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.NodeOrientation;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.AppMode;
import net.gazeplay.GameSpec;
import net.gazeplay.GazePlay;
import net.gazeplay.ui.SystemFileManager;
import net.gazeplay.commons.configuration.*;
import net.gazeplay.commons.gamevariants.UserImagesVariant;
import net.gazeplay.commons.gaze.EyeTracker;
import net.gazeplay.commons.themes.BuiltInUiTheme;
import net.gazeplay.commons.ui.*;
import net.gazeplay.commons.utils.games.BackgroundMusicManager;
import net.gazeplay.commons.utils.games.GazePlayDirectories;
import net.gazeplay.commons.utils.games.Utils;
import net.gazeplay.commons.utils.multilinguism.LanguageDetails;
import net.gazeplay.commons.utils.multilinguism.Languages;
import net.gazeplay.components.CssUtil;
import net.gazeplay.gameslocator.GamesLocator;
import net.gazeplay.ui.GameMenuControls;
import net.gazeplay.ui.GraphicalContext;
import net.gazeplay.ui.menus.MenuButtons;
import net.gazeplay.ui.menus.MenuIcon;
import net.gazeplay.ui.menus.MenuMessageDialog;
import net.gazeplay.ui.menus.MenuStyle;
import net.gazeplay.ui.scenes.gamemenu.GameButtonOrientation;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

/**
 * The settings page (look of the menus, docs/suivi/REFONTE_GRAPHIQUE.md 4.5): a top bar with the return to the menu and the
 * title; the sections on the left (language, games, eye tracker, appearance, folders, evaluations, statistics: those
 * of the mode of the session); the settings of the chosen section on the right, in cards (see {@link SettingsPage}).
 * Each control is bound to its property of {@link Configuration}, so that a change is saved at once. Arabic is laid
 * out from right to left.
 */
@Slf4j
public class ConfigurationContext extends GraphicalContext<BorderPane> {

    private static final double PREF_WIDTH = 200;

    private static final double PREF_HEIGHT = 25;

    private final boolean currentLanguageAlignmentIsLeftAligned;

    private GameSpec currentSelectedGame;

    Configuration config = ActiveConfigurationContext.getInstance();

    /**
     * The choice of the main color, in the appearance section.
     */
    private ComboBox<BuiltInUiTheme> mainColorChooser;

    /**
     * Builds the page for the active profile and the mode of the session.
     */
    public ConfigurationContext(GazePlay gazePlay) {
        super(gazePlay, new BorderPane());
        MenuStyle.applyTo(root);

        Translator translator = gazePlay.getTranslator();

        Locale currentLocale = translator.currentLocale();
        LanguageDetails languageDetails = Languages.getLocale(currentLocale);
        currentLanguageAlignmentIsLeftAligned = languageDetails.isLeftAligned();
        // Arabic: the whole page mirrored (sections on the right, names of the settings on the right)
        if (!currentLanguageAlignmentIsLeftAligned) {
            root.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        }

        // Top: back to the menu, then the title
        // "Settings", as the tooltip of the button of the menus opening this page
        final Label title = new I18NLabel(translator, "Options");
        title.getStyleClass().add("gp-title");
        final Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        // The theme is switched by its button, as on the other pages (no longer a setting of this page)
        final Button themeButton = MenuButtons.themeButton(gazePlay, translator);
        final HBox topBar = new HBox(16, createBackButton(gazePlay), title, spacer);
        final SettingsTransfer transfer = new SettingsTransfer(gazePlay, translator);
        topBar.getChildren().addAll(transfer.createSaveButton(), transfer.createImportButton(),
            createResetButton(translator), themeButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getStyleClass().add("gp-top-bar");

        root.setTop(topBar);
        root.setCenter(SettingsPage.create(translator, buildSections(translator)));
        // The swatches of the main colors follow the theme. Added handlers run before onAction, which switches it
        themeButton.addEventHandler(ActionEvent.ACTION, e -> Platform.runLater(() ->
            showMainColors(mainColorChooser, ActiveConfigurationContext.getInstance(), translator)));
    }

    /**
     * @return the round button going back to the menu, at the top left
     */
    Button createBackButton(@NonNull GazePlay gazePlay) {
        return MenuStyle.roundButton(MenuIcon.BACK, "accent", gazePlay.getTranslator().translate("BackToMenu"), () -> {
            root.setCursor(Cursor.WAIT);
            gazePlay.onReturnToMenu();
            root.setCursor(Cursor.DEFAULT);
        });
    }

    /**
     * @return the button putting back the default values of the settings of the games (those of the menu Esc of a
     * game; maintainer's request of 18/11/2026), after a confirmation, which offers to save the settings first (users'
     * feedback of 17/12/2026); the page is built again with them
     */
    Button createResetButton(final Translator translator) {
        final Button button = new Button(translator.translate("ResetGameSettings"), MenuIcon.REPLAY.create(20));
        button.getStyleClass().addAll("gp-button", "gp-button-secondary");
        button.setTooltip(MenuStyle.tooltip(translator.translate("ResetGameSettingsHint")));
        button.setOnAction(event -> {
            final MenuMessageDialog dialog = new MenuMessageDialog(getGazePlay().getPrimaryStage(),
                translator.translate("ResetGameSettings"), translator.translate("ResetGameSettingsMessage") + "\n\n"
                + translator.translate("ResetGameSettingsSaveFirst"), false,
                translator.translate("ResetGameSettingsOk"), translator.translate("Cancel"),
                translator.translate("Close"));
            // Always the file of the games, even in the mode of the evaluations: it has all the settings put back here
            new SettingsTransfer(getGazePlay(), translator).addSaveAction(dialog, SettingsFile.Kind.LEARNING);
            dialog.showAndWait();
            if (dialog.isAccepted()) {
                resetGameSettings(translator);
            }
        });
        return button;
    }

    /**
     * Puts back the default values of the settings of the games, and builds the page again to show them.
     */
    void resetGameSettings(final Translator translator) {
        final Configuration active = ActiveConfigurationContext.getInstance();
        active.resetGameSettings();
        BackgroundMusicManager.getInstance().setVolume(active.getMusicVolume());
        root.setCenter(SettingsPage.create(translator, buildSections(translator)));
    }

    @Override
    public ObservableList<Node> getChildren() {
        return root.getChildren();
    }

    /**
     * @return the sections of the settings of the mode of the session, in the order of the former single page: in the
     *   "Evaluations" mode, only the settings used by the evaluations (language, eye tracker, appearance, evaluations,
     *   heatmaps); in the "Games" mode, all the others, without the evaluations
     */
    List<SettingsPage.Section> buildSections(Translator translator) {
        final boolean evaluations = getGazePlay().getMode() == AppMode.EVALUATIONS;
        Configuration config = ActiveConfigurationContext.getInstance();

        if ((config.getUserName()) != null && !config.getUserName().equals("")) {
            ActiveConfigurationContext.switchToUser(config.getUserName());
        } else {
            ActiveConfigurationContext.switchToDefaultUser();
        }

        config = ActiveConfigurationContext.getInstance();

        final List<SettingsPage.Section> sections = new ArrayList<>();
        sections.add(languageSection(config, translator, evaluations));
        if (!evaluations) {
            sections.add(gamesSection(config));
        }
        sections.add(soundSection(config, evaluations));
        sections.add(eyeTrackerSection(config, translator));
        sections.add(appearanceSection(config, translator, evaluations));
        if (evaluations) {
            sections.add(evaluationsSection(config, translator));
        } else {
            sections.add(foldersSection(config, translator));
        }
        sections.add(statisticsSection(config, translator, evaluations));
        return sections;
    }

    /**
     * @return the language, and the voice of the games (games only)
     */
    private SettingsPage.Section languageSection(Configuration config, Translator translator, boolean evaluations) {
        final SettingsPage.SectionBuilder section = new SettingsPage.SectionBuilder("SettingsLanguage", MenuIcon.LANGUAGE)
            .add("Lang", buildLanguageChooser(config, this));
        if (!evaluations) {
            // The voice saying the questions of the games, under the language (maintainer's request of 18/11/2026);
            // not in the menu Esc of a game
            section.add("VoiceGender", buildVoiceChooser(config, translator));
        }
        return section.build();
    }

    /**
     * @return the settings of the games, with the shortcuts to the games (Windows only; in the section of the language
     * until the review of 30/11/2026, point A2)
     */
    private SettingsPage.Section gamesSection(Configuration config) {
        final net.gazeplay.ui.AnimationSpeedRatioControl speed = net.gazeplay.ui.AnimationSpeedRatioControl.getInstance();
        final Locale locale = getGazePlay().getTranslator().currentLocale();
        final SettingsPage.SectionBuilder section = new SettingsPage.SectionBuilder("SettingsGames", MenuIcon.GAMES)
            .add("QuestionLength", buildSpinner(0.5, 20, (double) config.getQuestionLength() / 1000,
                0.5, config.getQuestionLengthProperty()))
            .add("GameStartDelay", buildSpinner(0, 5, (double) config.getGameStartDelay() / 1000,
                0.1, config.getGameStartDelayProperty()))
            .add("ReaskQuestionOnFail", buildCheckBox(config.getQuestionReaskedOnFailProperty()))
            .add("EnableRewardSound", buildCheckBox(config.getRewardSoundEnabledProperty()))
            // The buttons "Print" and "Keep my drawing" of the coloring game, to hide (tester's feedback of 24/11/2026,
            // points 74 and 75)
            .add(COLORING_PRINT_KEY, buildCheckBox(config.getColoringPrintEnabledProperty()))
            .add(COLORING_SAVE_KEY, buildCheckBox(config.getColoringSaveEnabledProperty()));
        if (Utils.isWindows()) {
            section.add("CreateShortcut", buildGameShortcutMaker(config, this));
        }
        return section
            // The settings of the menu Esc of a game, to set them once for all (maintainer's request of 17/11/2026)
            .group("SettingsGameElements")
            // The values written as in the menu Esc (GameMenuView)
            .add("GameMenuSpeed", GameMenuControls.sliderWithValue(speed.createSpeedEffectSlider(config, new Label()),
                value -> String.format(locale, "× %.2f", speed.sliderValueToSpeedRatio(value))))
            .add("GameMenuSize", GameMenuControls.sliderWithValue(net.gazeplay.ui.ElementSizeControl.getInstance()
                .createElementSizeSlider(config, new Label()), value -> Math.round(value) + " %"))
            .add("MovingFixation", GameMenuControls.movingFixationChoice(getGazePlay().getTranslator(), config))
            .group("GameMenuRing")
            .add("GameMenuRingThickness", GameMenuControls.sliderWithValue(net.gazeplay.ui.ProgressBarControl
                .getInstance().createRingThicknessSlider(config, new Label()), value -> Math.round(value) + " %"))
            .add("GameMenuRingColor", ringColors(config))
            .build();
    }

    /**
     * @return the sound of the menu Esc of a game, the same controls (GameMenuControls; maintainer's request of
     * 18/11/2026: the volumes of the settings were different from those of the menu Esc): the music with its buttons,
     * its volume and the volume of the sounds for the games; the volume of the sounds and videos for the evaluations
     */
    private SettingsPage.Section soundSection(Configuration config, boolean evaluations) {
        final SettingsPage.SectionBuilder section = new SettingsPage.SectionBuilder("GameMenuSound", MenuIcon.SOUND);
        if (evaluations) {
            section.add("GameMenuVolume", GameMenuControls.sliderWithValue(
                GameMenuControls.effectsVolumeSlider(config), GameMenuControls::percent));
        } else {
            section.add("GameMenuMusic", GameMenuControls.musicPlayer(getGazePlay().getTranslator()))
                .add("GameMenuMusicVolume", GameMenuControls.sliderWithValue(
                    GameMenuControls.musicVolumeSlider(config), GameMenuControls::percent))
                .add("GameMenuEffectsVolume", GameMenuControls.sliderWithValue(
                    GameMenuControls.effectsVolumeSlider(config), GameMenuControls::percent));
        }
        return section.build();
    }

    /**
     * @return a slider made by {@code make} (bound to its setting, its value written in the label it is given), and
     * that value at its right, in the look of the menu Esc (GameMenuControls)
     */
    private static HBox sliderWithValue(final java.util.function.Function<Label, Slider> make) {
        final Label value = new Label();
        value.getStyleClass().add("gp-game-menu-value");
        value.setMinWidth(64);
        value.setAlignment(Pos.CENTER_RIGHT);
        final Slider slider = GameMenuControls.styled(make.apply(value));
        final HBox row = GameMenuControls.withStepButtons(new HBox(12, slider, value), slider);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPrefWidth(300);
        return row;
    }

    /**
     * @return the colors of the rings of the fixations (the main color of the menus first, by default), the chosen one
     * marked, saved when clicked
     */
    private static HBox ringColors(final Configuration config) {
        final HBox colors = new HBox(8);
        colors.setAlignment(Pos.CENTER_LEFT);
        for (final Label swatch : net.gazeplay.ui.ProgressBarControl.getInstance().createColorLabel(config)) {
            // As in the menu Esc
            swatch.getStyleClass().add("gp-game-menu-swatch");
            swatch.setStyle(swatch.getStyle() + " -fx-background-radius: 999; -fx-min-width: 32; -fx-min-height: 32;"
                + " -fx-pref-width: 32; -fx-pref-height: 32; -fx-text-fill: #2B2118; -fx-cursor: hand;");
            colors.getChildren().add(swatch);
        }
        return colors;
    }

    /**
     * @return the input (mouse, Tobii) and the duration of a fixation
     */
    private SettingsPage.Section eyeTrackerSection(Configuration config, Translator translator) {
        return new SettingsPage.SectionBuilder("SettingsEyeTracker", MenuIcon.TEST)
            .add("EyeTracker", buildEyeTrackerConfigChooser(config, translator))
            .add("FixationLength", buildSpinner(0, 10, (double) config.getFixationLength() / 1000,
                0.1, config.getFixationLengthProperty()))
            .build();
    }

    /**
     * @return the theme, the colors and the orientation of the cards of the menu (the dark theme is switched by its
     * button on every page, see {@link MenuButtons#themeButton})
     */
    private SettingsPage.Section appearanceSection(Configuration config, Translator translator, boolean evaluations) {
        mainColorChooser = buildMainColorChooser(config, this, translator);
        final SettingsPage.SectionBuilder section = new SettingsPage.SectionBuilder("SettingsAppearance",
            MenuIcon.APPEARANCE)
            .add("AccentColor", mainColorChooser);
        if (evaluations) {
            // The theme and the buttons of the evaluations, apart from those of the games (24/11/2026): changed here
            // only, never during an evaluation (its menu Esc offers nothing more, so as not to disturb the results)
            section.add("EvalTheme", twoValuesChooser(config.getEvalDarkThemeEnabledProperty(), translator,
                    "GameThemeLight", "GameThemeDark"))
                .add("EvalButtons", twoValuesChooser(config.getEvalDarkButtonsEnabledProperty(), translator,
                    "GameButtonsLight", "GameButtonsDark"));
        } else {
            // The theme and the buttons of the games, light or dark, apart from the theme of the menus (24/11/2026);
            // GazePlay Eval keeps its own until its turn
            section.add("GameTheme", buildGameThemeChooser(config, translator))
                .add("GameButtons", buildButtonsChooser(config, translator));
            final ChoiceBox<GameButtonOrientation> orientation = buildGameButtonOrientationChooser(config, translator);
            // The menu is built again when it is shown next: the new orientation is seen without restarting
            orientation.valueProperty().addListener((observable, oldValue, newValue) -> getGazePlay().refreshMenu());
            section.add("MenuOrientation", orientation)
                .add("BackgroundEnabled", buildCheckBox(config.getBackgroundEnabledProperty()));
        }
        return section.build();
    }

    /**
     * @return the folders of the images and of the music (the one of "Where is it?" is made by its own window,
     *   25/11/2026)
     */
    private SettingsPage.Section foldersSection(Configuration config, Translator translator) {
        // The images of the user, shared by all the games, then the drawings to color (maintainer's decision of
        // 3/11/2026: they replace the files folder and its subfolders by game)
        return new SettingsPage.SectionBuilder("SettingsFolders", MenuIcon.FOLDER)
            .add(USER_IMAGES_KEY, buildUserImagesButton(translator, USER_IMAGES_KEY, UserImagesVariant.IMAGES))
            .add(USER_COLORING_KEY, buildUserImagesButton(translator, USER_COLORING_KEY, UserImagesVariant.COLORING))
            // The drawings kept in "Gribouille" (12/11/2026) and in the coloring game (26/11/2026)
            .add(DRAWINGS_KEY, buildOpenFolderButton(translator, GazePlayDirectories::getDrawingsDirectory))
            .add("MusicFolder", buildDirectoryChooser(config, this, translator, DirectoryType.MUSIC))
            .build();
    }

    /**
     * Settings of the images of the user and of the drawings to color.
     */
    static final String USER_IMAGES_KEY = "UserImagesFolder";

    static final String USER_COLORING_KEY = "UserColoringFolder";

    static final String DRAWINGS_KEY = "DrawingsFolder";

    static final String COLORING_PRINT_KEY = "ColoringPrintEnabled";

    static final String COLORING_SAVE_KEY = "ColoringSaveEnabled";

    /**
     * @return the button opening a folder of GazePlay in the file manager of the system
     */
    private Node buildOpenFolderButton(final Translator translator, final java.util.function.Supplier<File> folder) {
        final Button button = new Button(translator.translate("SeeFolder"));
        button.setOnAction(event -> SystemFileManager.openFolder(folder.get()));
        return button;
    }

    /**
     * @return the button opening the window of the images of the user (or of the drawings to color)
     */
    private Node buildUserImagesButton(final Translator translator, final String titleKey, final String folder) {
        final Button button = new Button(translator.translate("ManageImages"));
        button.setOnAction(event -> {
            final Parent root = getGazePlay().getPrimaryScene().getRoot();
            root.setEffect(new GaussianBlur());
            new UserImagesDialog(getGazePlay().getPrimaryStage(), root, translator, folder,
                translator.translate(titleKey), null).show();
        });
        return button;
    }

    /**
     * @return the evaluations of GazePlay Eval
     */
    private SettingsPage.Section evaluationsSection(Configuration config, Translator translator) {
        return new SettingsPage.SectionBuilder("SettingsEvaluations", MenuIcon.EVALUATIONS)
            .add("EvalImported", EvalSettings.buildLibrary(translator, getGazePlay().getPrimaryStage()))
            .add("EvalOptions", EvalSettings.buildOptionsChooser(config, translator))
            .add("EvalDelayBeforeSelection", buildSpinner(0, 5,
                (double) config.getDelayBeforeSelectionTime() / 1000, 0.1, config.getDelayBeforeSelectionTimeProperty()))
            .add("EvalSoundBlocksSelection", buildCheckBox(config.getEvalSoundBlocksSelectionProperty()))
            .add("EvalWaitForSoundEnd", buildCheckBox(config.getEvalWaitForSoundEndProperty()))
            .add("EvalWaitForVideoEnd", buildCheckBox(config.getEvalWaitForVideoEndProperty()))
            .build();
    }

    /**
     * @return the statistics: the results folder, then the heatmaps, the areas of interest and the other recordings in
     * their own cards (the evaluations use only the heatmaps)
     */
    private SettingsPage.Section statisticsSection(Configuration config, Translator translator, boolean evaluations) {
        final SettingsPage.SectionBuilder section = new SettingsPage.SectionBuilder("SettingsStatistics",
            MenuIcon.STATISTICS);
        if (!evaluations) {
            section.add("ResultDir", buildResultFolder(config, this, translator));
        }
        section.add("ResultFiles", buildResultFilesChooser(config, translator, evaluations));
        section.group("HeatMapSettings")
            .add("DisableHeatMap", buildCheckBox(config.getHeatMapDisabledProperty()))
            .add("HeatMapOpacity", GameMenuControls.sliderWithValue(buildHeatMapOpacitySlider(config),
                GameMenuControls::percent))
            .add("HeatMapColors", buildHeatMapColorHBox(config, translator));
        if (!evaluations) {
            section.group("AOISettings")
                .add("EnableAreaOfInterest", buildCheckBox(config.getAreaOfInterestDisabledProperty()))
                .group("MoreStatsSettings")
                .add("DisableSequence", buildCheckBox(config.getFixationSequenceDisabledProperty()))
                .add("EnableVideoRecording", buildCheckBox(config.getVideoRecordingEnabledProperty()));
        }
        return section.build();
    }

    /**
     * @return a spinner of a decimal setting, bound to its property, between {@code min} and {@code max}
     */
    static Spinner<Double> buildSpinner(
        double min,
        double max,
        double initialValue,
        double step,
        Property<Number> configProperty
    ) {
        Spinner<Double> spinner = new Spinner<>(min, max, initialValue, step);
        spinner.setEditable(true);
        spinner.setPrefWidth(PREF_WIDTH);
        spinner.setPrefHeight(PREF_HEIGHT);

        spinner.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue >= min || newValue <= max) {
                final int newPropertyValue = (int) (1000 * spinner.getValue());
                configProperty.setValue(newPropertyValue);
            } else if (newValue > max) {
                final int newPropertyValue = (int) (1000 * max);
                configProperty.setValue(newPropertyValue);
            } else if (newValue < min) {
                final int newPropertyValue = (int) (1000 * min);
                configProperty.setValue(newPropertyValue);
            }
        });

        return spinner;
    }

    /**
     * @return the choice of the main color of the menus (CSS_FILE setting, docs/suivi/REFONTE_GRAPHIQUE.md 3.3), each color with
     * its swatch, applied at once. A value no longer offered (the system theme, a removed theme, a stylesheet file)
     * shows the default color, and stays saved until another color is chosen
     */
    static ComboBox<BuiltInUiTheme> buildMainColorChooser(Configuration configuration,
                                                          ConfigurationContext configurationContext,
                                                          Translator translator) {
        final ComboBox<BuiltInUiTheme> colors = new ComboBox<>();
        colors.getItems().addAll(BuiltInUiTheme.offeredColors());
        colors.getSelectionModel().select(BuiltInUiTheme.findFromConfigPropertyValue(configuration.getCssFile())
            .filter(theme -> theme.getLabelKey() != null)
            .orElse(BuiltInUiTheme.DEFAULT_THEME));
        showMainColors(colors, configuration, translator);

        colors.valueProperty().addListener((observable, oldValue, newValue) -> {
            configuration.setCssFile(newValue.getPreferredConfigPropertyValue());
            final GazePlay gazePlay = configurationContext.getGazePlay();
            CssUtil.setPreferredStylesheets(configuration, gazePlay.getPrimaryScene());
        });
        return colors;
    }

    /**
     * Shows the colors with the swatches of the current theme, light or dark (again after a change of theme).
     */
    static void showMainColors(ComboBox<BuiltInUiTheme> colors, Configuration configuration, Translator translator) {
        final boolean dark = configuration.isDarkThemeEnabled();
        colors.setCellFactory(list -> new MainColorCell(translator, dark));
        colors.setButtonCell(new MainColorCell(translator, dark));
    }

    /**
     * A main color: its swatch, then its name.
     */
    private static final class MainColorCell extends ListCell<BuiltInUiTheme> {

        private final Translator translator;

        private final boolean dark;

        MainColorCell(Translator translator, boolean dark) {
            this.translator = translator;
            this.dark = dark;
        }

        @Override
        protected void updateItem(BuiltInUiTheme color, boolean empty) {
            super.updateItem(color, empty);
            if (empty || color == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            setText(translator.translate(color.getLabelKey()));
            final Circle swatch = new Circle(9, Color.web(color.getAccentColor(dark)));
            swatch.getStyleClass().add("gp-color-swatch");
            setGraphic(swatch);
        }
    }

    /**
     * Folders that can be chosen in the settings.
     */
    enum DirectoryType {
        MUSIC, SHORTCUT
    }

    /**
     * @return the button opening the folder of the results in the file manager of the system
     */
    private Node buildResultFolder(Configuration configuration,
                                   ConfigurationContext configurationContext,
                                   Translator translator) {


        final I18NButton selectButton = new I18NButton(translator, "SeeFolder");

        selectButton.setOnAction(e -> {
            // The folder where Stats writes the results of the current profile (it used to be a hard-coded
            // C:\Users\<user.name> path, wrong when user.home is elsewhere)
            final File folder = GazePlayDirectories.getUserStatsFolder(configuration.getUserName());
            if (!folder.isDirectory() && !folder.mkdirs()) {
                log.warn("Cannot create the folder {}", folder);
            }
            SystemFileManager.openFolder(folder);
        });

        return selectButton;
    }

    /**
     * @return the button choosing a folder of a setting (music or shortcuts), showing the
     *   current folder, and a reset button going back to the default folder
     */
    Node buildDirectoryChooser(
        Configuration configuration,
        ConfigurationContext configurationContext,
        Translator translator,
        DirectoryType type
    ) {
        final HBox pane = new HBox(8);
        pane.setAlignment(Pos.CENTER_LEFT);
        final String fileDir;
        Button buttonLoad;

        switch (type) {
            case MUSIC:
                changeMusicFolder(configuration.getMusicDir(), configuration);
                fileDir = configuration.getMusicDir();
                break;
            default:
                fileDir = configuration.getShortcutDir();
        }

        buttonLoad = new Button(fileDir);
        // No folder chosen: "Select" instead of an empty button
        final Runnable showSelectWhenEmpty = () -> {
            if (buttonLoad.getText() == null || buttonLoad.getText().isBlank()) {
                buttonLoad.setText(translator.translate("Select"));
            }
        };
        showSelectWhenEmpty.run();
        buttonLoad.textProperty().addListener((observable, oldValue, newValue) -> showSelectWhenEmpty.run());
        // A long path keeps its end (the folder) and is whole in the tooltip: the card keeps its width
        buttonLoad.setMaxWidth(380);
        buttonLoad.setTextOverrun(OverrunStyle.LEADING_ELLIPSIS);
        final Tooltip pathTooltip = MenuStyle.tooltip(fileDir);
        pathTooltip.textProperty().bind(buttonLoad.textProperty());
        buttonLoad.setTooltip(pathTooltip);

        buttonLoad.setOnAction(arg0 -> {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            final File currentFolder;

            switch (type) {
                case MUSIC:
                    currentFolder = new File(configuration.getMusicDir());
                    break;
                default:
                    currentFolder = new File(configuration.getShortcutDir());
            }

            if (currentFolder.isDirectory()) {
                directoryChooser.setInitialDirectory(currentFolder);
            }
            final GazePlay gazePlay = configurationContext.getGazePlay();
            final Scene scene = gazePlay.getPrimaryScene();
            File file = directoryChooser.showDialog(scene.getWindow());
            if (file == null) {
                return;
            }

            String newPropertyValue = file.getAbsolutePath();

            if (Utils.isWindows()) {
                newPropertyValue = Utils.convertWindowsPath(newPropertyValue);
            }

            buttonLoad.textProperty().setValue(newPropertyValue);

            switch (type) {
                case MUSIC:
                    changeMusicFolder(newPropertyValue, configuration);
                    break;
                default:
                    configuration.setShortcutDir(newPropertyValue);
            }

        });

        final I18NButton resetButton = new I18NButton(translator, "Reset");

        switch (type) {
            case MUSIC:
                resetButton.setOnAction(
                    e -> {
                        changeMusicFolder(Configuration.DEFAULT_VALUE_MUSIC_DIR, configuration);
                        buttonLoad.textProperty().setValue(configuration.getMusicDir());
                    });
                break;
            default:
                resetButton.setOnAction(
                    e -> {
                        String defaultValue = GazePlayDirectories.getShortcutDirectory().getAbsolutePath();
                        configuration.setShortcutDir(defaultValue);
                        buttonLoad.textProperty().setValue(defaultValue);
                    });
        }

        pane.getChildren().addAll(buttonLoad, resetButton);

        return pane;
    }

    /**
     * @return the controls creating a shortcut that starts a game: the folder of the shortcuts (the Desktop by
     *   default), the game, and the "Create the shortcut" button; aligned on the right as the other settings, with the
     *   whole name of the game (it was cut). No variant is chosen here (review of 30/11/2026: the list of the variants
     *   repeated the same names, the choices of one variant being on several rows): the shortcut opens the window of the
     *   variants of its game, as in the menu, then starts the game ({@code GazePlayFxApp}, game without variant)
     */
    VBox buildGameShortcutMaker(
        Configuration configuration,
        ConfigurationContext configurationContext
    ) {
        final Translator translator = getGazePlay().getTranslator();
        final VBox shortCutBox = new VBox(8, buildDirectoryChooser(configuration, configurationContext, translator,
            DirectoryType.SHORTCUT));
        shortCutBox.setAlignment(Pos.CENTER_RIGHT);
        final MenuButton gameBox = new MenuButton(translator.translate("SelectGame"));
        final I18NButton generateButton = new I18NButton(translator, "Generate");
        generateButton.setDisable(true);
        generateButton.setOpacity(0.5);

        // Says that the shortcut is created, and where, or that it could not be (maintainer's request of 30/11/2026:
        // nothing was shown); hidden until the button is used, and again when another game is chosen
        final Label message = new Label();
        message.setWrapText(true);
        message.setMaxWidth(380);
        message.setVisible(false);
        message.setManaged(false);

        final GamesLocator gamesLocator = getGazePlay().getGamesLocator();
        if (gamesLocator != null) {
            // Shortcuts to the games only (decision of the maintainer: no shortcut to an evaluation)
            for (GameSpec game : AppMode.GAMES.filter(gamesLocator.listGames(translator))) {
                final MenuItem gameShortcutItem = new MenuItem(translator.translate(game.getGameSummary().getNameCode()));
                gameShortcutItem.setOnAction(event -> {
                    currentSelectedGame = game;
                    gameBox.setText(gameShortcutItem.getText());
                    generateButton.setDisable(false);
                    generateButton.setOpacity(1);
                    message.setVisible(false);
                    message.setManaged(false);
                });
                gameBox.getItems().add(gameShortcutItem);
            }
        }

        generateButton.setOnAction(event -> {
            if (currentSelectedGame != null) {
                final File folder = new File(configuration.getShortcutDir());
                final String label = GameShortcut.label(gameBox.getText());
                try {
                    GameShortcut.create(folder, label, configuration.getUserName(),
                        currentSelectedGame.getGameSummary().getNameCode(), null);
                    showShortcutMessage(message, shortcutCreatedMessage(translator, label, folder), false);
                } catch (IOException | RuntimeException e) {
                    log.warn("Cannot create the shortcut of the game", e);
                    showShortcutMessage(message, translator.translate("ShortcutFailed"), true);
                }
            }
        });

        // As wide as its text (a fixed width cut "Choisis un jeu")
        gameBox.setMinWidth(Region.USE_PREF_SIZE);
        gameBox.setPrefHeight(PREF_HEIGHT);
        generateButton.setMinWidth(Region.USE_PREF_SIZE);
        shortCutBox.getChildren().addAll(gameBox, generateButton, message);
        return shortCutBox;
    }

    /**
     * @return the message of a created shortcut: on the Desktop, or in the folder chosen in the settings
     */
    static String shortcutCreatedMessage(final Translator translator, final String label, final File folder) {
        final File desktop = GazePlayDirectories.getDesktopFolder();
        final boolean onTheDesktop = desktop != null
            && desktop.getAbsoluteFile().toPath().normalize().equals(folder.getAbsoluteFile().toPath().normalize());
        return onTheDesktop
            ? translator.translate("ShortcutCreatedOnDesktop").replace("{0}", label)
            : translator.translate("ShortcutCreatedInFolder").replace("{0}", label)
                .replace("{1}", folder.getAbsolutePath());
    }

    private static void showShortcutMessage(final Label message, final String text, final boolean error) {
        message.setText(text);
        message.getStyleClass().remove("gp-shortcut-error");
        if (error) {
            message.getStyleClass().add("gp-shortcut-error");
        }
        message.setVisible(true);
        message.setManaged(true);
    }

    /**
     * @return the menu of the languages, with their flags; choosing one translates the interface at once
     */
    MenuButton buildLanguageChooser(
        Configuration configuration,
        ConfigurationContext configurationContext
    ) {
        String currentCodeLanguage = configuration.getLanguage();
        String currentCodeCountry = configuration.getCountry();
        Locale currentLocale = Locale.of(currentCodeLanguage, currentCodeCountry);
        LanguageDetails currentLanguageDetails = Languages.getLocale(currentLocale);

        Image currentFlag = new Image(currentLanguageDetails.getFlags().get(0));
        ImageView currentFlagImageView = new ImageView(currentFlag);
        currentFlagImageView.setPreserveRatio(true);
        currentFlagImageView.setFitHeight(25);

        MenuButton languageBox = new MenuButton(currentLanguageDetails.getLabel(), currentFlagImageView);

        for (LanguageDetails language : Languages.getAllLanguageDetails()) {

            List<String> flags = language.getFlags();

            for (String flag : flags) {

                Image image = new Image(flag);
                ImageView imageView = new ImageView(image);
                imageView.setPreserveRatio(true);
                imageView.setFitHeight(25);

                MenuItem languagesItem = new MenuItem(language.getLabel(), imageView);

                languagesItem.setOnAction(eventMenuLanguages -> {

                    configuration.setLanguage(language.getLocale().getLanguage());
                    configuration.setCountry(language.getLocale().getCountry());
                    ActiveConfigurationContext.getInstance().setLanguage(language.getLocale().getLanguage());
                    ActiveConfigurationContext.getInstance().setCountry(language.getLocale().getCountry());

                    configurationContext.getGazePlay().getTranslator().notifyLanguageChanged();

                    languageBox.setText(language.getLabel());

                    ImageView newImage = new ImageView(image);
                    newImage.setPreserveRatio(true);
                    newImage.setFitHeight(25);
                    languageBox.setGraphic(newImage);

                    final Translator languageTranslator = configurationContext.getGazePlay().getTranslator();
                    final Stage owner = configurationContext.getGazePlay().getPrimaryStage();
                    if (language.isLeftAligned() != currentLanguageAlignmentIsLeftAligned) {
                        MenuMessageDialog.inform(owner, "Language information",
                            "Alignment settings have just changed for your language, please restart GazePlay for the new changes to take effect.",
                            false, languageTranslator.translate("OkButton"), languageTranslator.translate("Close"));
                    }
                    if (!language.isStableTranslationAvailable()) {
                        MenuMessageDialog.inform(owner, "Language information",
                            "Translation has just been performed for your language. If you think that some words sound odd in the games, it is maybe a problem of translation. \nPlease contact us to propose better ones at www.gazeplay.net and they will be in the next version.",
                            false, languageTranslator.translate("OkButton"), languageTranslator.translate("Close"));
                    }
                });

                languageBox.getItems().add(languagesItem);
            }
        }

        languageBox.setPrefWidth(PREF_WIDTH);
        languageBox.setPrefHeight(PREF_HEIGHT);

        return languageBox;
    }

    /**
     * @return the choice of the voice saying the questions of the games, a woman or a man, bound to the VOICE setting
     */
    static ChoiceBox<String> buildVoiceChooser(final Configuration configuration, final Translator translator) {
        final ChoiceBox<String> choiceBox = new ChoiceBox<>();
        choiceBox.getItems().addAll(Configuration.VOICE_FEMALE, Configuration.VOICE_MALE);
        choiceBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(final String voice) {
                if (voice == null) {
                    return "";
                }
                return translator.translate(Configuration.VOICE_MALE.equals(voice) ? "VoiceMale" : "VoiceFemale");
            }

            @Override
            public String fromString(final String text) {
                return null;
            }
        });
        choiceBox.setValue(configuration.getVoice());
        choiceBox.setPrefWidth(PREF_WIDTH);
        choiceBox.setPrefHeight(PREF_HEIGHT);
        choiceBox.valueProperty().addListener((observable, before, now) -> configuration.getVoiceProperty().set(now));
        return choiceBox;
    }

    /**
     * @return the choice of the buttons of the games, light or dark whatever the theme (maintainer's decision of
     * 24/11/2026), bound to the DARK_BUTTONS_ENABLED setting; the next game uses it
     */
    static ChoiceBox<Boolean> buildButtonsChooser(final Configuration configuration, final Translator translator) {
        return twoValuesChooser(configuration.getDarkButtonsEnabledProperty(), translator, "GameButtonsLight",
            "GameButtonsDark");
    }

    /**
     * @return the choice of the theme of the games, light or dark, apart from the theme of the menus (maintainer's
     * decision of 24/11/2026), bound to the GAME_DARK_THEME_ENABLED setting; the next game uses it
     */
    static ChoiceBox<Boolean> buildGameThemeChooser(final Configuration configuration, final Translator translator) {
        return twoValuesChooser(configuration.getGameDarkThemeEnabledProperty(), translator, "GameThemeLight",
            "GameThemeDark");
    }

    /**
     * @return the choice of the files of results written, the essential ones or all of them (users' feedback, maintainer's
     * decision of 17/12/2026), one setting for the games and one for the evaluations; its tooltip names the files
     */
    static ChoiceBox<Boolean> buildResultFilesChooser(final Configuration configuration, final Translator translator,
                                                      final boolean evaluations) {
        final ChoiceBox<Boolean> choiceBox = twoValuesChooser(evaluations
                ? configuration.getEvalFullResultsEnabledProperty() : configuration.getGameFullResultsEnabledProperty(),
            translator, "ResultFilesEssential", "ResultFilesFull");
        // Wider than the other choices: "Complets (recherche)" was cut
        choiceBox.setPrefWidth(PREF_WIDTH * 1.5);
        choiceBox.setTooltip(MenuStyle.tooltip(translator.translate(
            evaluations ? "ResultFilesEvalHint" : "ResultFilesGamesHint")));
        return choiceBox;
    }

    /**
     * @return a choice between two values (light or dark...) bound to a setting, the second one for true
     */
    private static ChoiceBox<Boolean> twoValuesChooser(final javafx.beans.property.BooleanProperty setting,
                                                       final Translator translator, final String falseKey,
                                                       final String trueKey) {
        final ChoiceBox<Boolean> choiceBox = new ChoiceBox<>();
        choiceBox.getItems().addAll(false, true);
        choiceBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(final Boolean value) {
                if (value == null) {
                    return "";
                }
                return translator.translate(value ? trueKey : falseKey);
            }

            @Override
            public Boolean fromString(final String text) {
                // Not used by a choice box; the second text gives true (a Boolean, never null: SpotBugs)
                return text != null && text.equals(translator.translate(trueKey));
            }
        });
        choiceBox.setValue(setting != null && setting.get());
        choiceBox.setPrefWidth(PREF_WIDTH);
        choiceBox.setPrefHeight(PREF_HEIGHT);
        choiceBox.valueProperty().addListener((observable, before, now) -> {
            if (setting != null) {
                setting.set(Boolean.TRUE.equals(now));
            }
        });
        return choiceBox;
    }

    /**
     * @return the choice of the input of the games (mouse only, Tobii only, both), bound to the EYE_TRACKER setting
     */
    static ChoiceBox<EyeTracker> buildEyeTrackerConfigChooser(Configuration configuration, Translator translator) {
        ChoiceBox<EyeTracker> choiceBox = new ChoiceBox<>();

        choiceBox.getItems().addAll(EyeTracker.values());
        // Readable names instead of the values of the setting: mouse only, gaze only, or both
        choiceBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(EyeTracker eyeTracker) {
                if (eyeTracker == null) {
                    return "";
                }
                return switch (eyeTracker) {
                    case mouse_control -> translator.translate("InputMouseOnly");
                    case tobii -> translator.translate("InputTobiiOnly");
                    case tobii_and_mouse -> translator.translate("InputTobiiAndMouse");
                };
            }

            @Override
            public EyeTracker fromString(String string) {
                return null;
            }
        });

        EyeTracker selectedEyeTracker = findSelectedEyeTracker(configuration);
        choiceBox.getSelectionModel().select(selectedEyeTracker);

        choiceBox.setPrefWidth(PREF_WIDTH);
        choiceBox.setPrefHeight(PREF_HEIGHT);

        choiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            final String newPropertyValue = newValue.name();
            configuration.setEyeTracker(newPropertyValue);
        });

        return choiceBox;
    }

    /**
     * @return the input of the settings, null for an unknown value
     */
    private static EyeTracker findSelectedEyeTracker(Configuration configuration) {
        for (EyeTracker currentEyeTracker : EyeTracker.values()) {
            if (currentEyeTracker.name().equals(configuration.getEyeTracker())) {
                return currentEyeTracker;
            }
        }
        return null;
    }

    /**
     * @return a check box bound to a boolean setting
     */
    static CheckBox buildCheckBox(BooleanProperty selectionProperty) {
        CheckBox checkBox = new CheckBox();
        checkBox.setSelected(selectionProperty.getValue());
        checkBox.selectedProperty().bindBidirectional(selectionProperty);
        return checkBox;
    }

    /**
     * @return the choice of the orientation of the buttons of the menu, bound to the MENU_BUTTONS_ORIENTATION setting
     */
    static ChoiceBox<GameButtonOrientation> buildGameButtonOrientationChooser(
        Configuration configuration
    ) {
        ChoiceBox<GameButtonOrientation> choiceBox = new ChoiceBox<>();
        choiceBox.getItems().addAll(GameButtonOrientation.values());
        GameButtonOrientation selectedValue = findSelectedGameButtonOrientation(configuration);
        choiceBox.getSelectionModel().select(selectedValue);
        choiceBox.setPrefWidth(PREF_WIDTH);
        choiceBox.setPrefHeight(PREF_HEIGHT);
        choiceBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            final String newPropertyValue = newValue.name();
            configuration.setMenuButtonsOrientation(newPropertyValue);
        });
        return choiceBox;
    }

    /**
     * @return the choice of the orientation of the cards of the menu, with readable names ("image beside the name",
     * "image above the name") instead of the values of the setting
     */
    static ChoiceBox<GameButtonOrientation> buildGameButtonOrientationChooser(
        Configuration configuration, Translator translator
    ) {
        final ChoiceBox<GameButtonOrientation> choiceBox = buildGameButtonOrientationChooser(configuration);
        choiceBox.setPrefWidth(280);
        choiceBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(GameButtonOrientation orientation) {
                if (orientation == null) {
                    return "";
                }
                return translator.translate(orientation == GameButtonOrientation.VERTICAL
                    ? "OrientationVertical" : "OrientationHorizontal");
            }

            @Override
            public GameButtonOrientation fromString(String string) {
                return null;
            }
        });
        return choiceBox;
    }

    /**
     * Sets the music folder and loads its music into the playlist; a blank folder gives the "music" folder of the
     * GazePlay folder, created with the default music.
     */
    static void changeMusicFolder(final String newMusicFolder, Configuration config) {

        String musicFolder = newMusicFolder;

        if (musicFolder.isBlank()) {
            File gazePlayFolder = GazePlayDirectories.getGazePlayFolder();
            File gazePlayMusicFolder = new File(gazePlayFolder, "music");

            String songName = Configuration.DEFAULT_VALUE_BACKGROUND_MUSIC;
            setupNewMusicFolder(gazePlayMusicFolder, songName);

            musicFolder = gazePlayMusicFolder.getAbsolutePath();
        }

        config.setMusicDir(musicFolder);

        BackgroundMusicManager musicManager = BackgroundMusicManager.getInstance();

        musicManager.emptyPlaylist();
        musicManager.getAudioFromFolder(musicFolder);

    }

    /**
     * Creates a music folder with the default music in it, if it does not exist.
     */
    static void setupNewMusicFolder(File gazePlayMusicFolder, String defaultSong) {
        // Copy resource into users root folder, and set that to be the new default music folder. Then the user
        // can easily add their own songs to it without having to change configurations.

        if (!gazePlayMusicFolder.exists()) {
            boolean musicFolderCreated = gazePlayMusicFolder.mkdir();
            log.debug("musicFolderCreated = " + musicFolderCreated);
        }

        String resourcePath = "data/home/sounds/" + defaultSong;

        // The stream is closed (it used to leak) and a missing resource is checked instead of a NullPointerException
        try (InputStream defaultMusicTrack = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourcePath)) {
            if (defaultMusicTrack == null) {
                log.debug("Could not find {}", resourcePath);
            } else if (gazePlayMusicFolder.exists()) {
                Files.copy(defaultMusicTrack,
                    Paths.get(new File(gazePlayMusicFolder, defaultSong).getAbsolutePath()),
                    StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ie) {
            log.debug(String.format("Could not copy file at %s to %s: %s", resourcePath, gazePlayMusicFolder, ie.toString()));
        }
    }

    /**
     * @return the orientation of the settings, null when unknown
     */
    private static GameButtonOrientation findSelectedGameButtonOrientation(Configuration configuration) {
        final String configValue = configuration.getMenuButtonsOrientation();
        if (configValue == null) {
            return null;
        }
        try {
            return GameButtonOrientation.valueOf(configValue);
        } catch (IllegalArgumentException e) {
            log.warn("IllegalArgumentException : unsupported GameButtonOrientation value : {}", configValue, e);
            return null;
        }
    }

    /**
     * @return the slider of the opacity of the heatmaps, from 0 to 1 by steps of 0.05, shown in percent next to it
     * (maintainer's decision of 30/11/2026, like the size of the elements; it was a list of decimal values) and
     * bound to the HEATMAP_OPACITY setting, which keeps its decimal value (0.7 for 70 %)
     */
    Slider buildHeatMapOpacitySlider(Configuration config) {
        final Slider slider = new Slider(0, 1, config.getHeatMapOpacity());
        slider.setMajorTickUnit(0.1);
        slider.setMinorTickCount(1);
        slider.setSnapToTicks(true);
        slider.setBlockIncrement(0.05);
        slider.valueProperty().addListener((observable, before, now) -> {
            // Rounded to the step, so that the file keeps 0.7 and not 0.7000000000000001
            final double opacity = Math.round(now.doubleValue() * 20) / 20d;
            if (Math.abs(opacity - config.getHeatMapOpacity()) > 1e-9) {
                config.setHeatMapOpacity(opacity);
            }
        });
        return slider;
    }

    /**
     * Adds one color picker per color of the heatmaps; a change saves the colors.
     */
    private void fillHBoxWithColorPickers(FlowPane hbox, Configuration config) {
        for (Color color : config.getHeatMapColors()) {
            hbox.getChildren().add(heatMapColorPicker(color, hbox, config));
        }
    }

    /**
     * @return the choice of one color of the heatmaps: its color only, without its name, which was cut ("…": review of
     * 30/11/2026); a change saves the colors
     */
    private ColorPicker heatMapColorPicker(Color color, FlowPane hbox, Configuration config) {
        final ColorPicker colorPicker = new ColorPicker(color);
        colorPicker.getStyleClass().add("gp-heatmap-color");
        colorPicker.setMinWidth(Region.USE_PREF_SIZE);
        colorPicker.valueProperty()
            .addListener((observableValue, color1, t1) -> updateHeatMapColorProperty(hbox, config));
        return colorPicker;
    }

    /**
     * @return the colors of the heatmaps, with buttons resetting them, adding a color and removing the last one; on
     *   several lines when the row is too narrow (a small screen), instead of cutting its texts
     */
    FlowPane buildHeatMapColorHBox(Configuration config, Translator translator) {
        FlowPane hbox = new FlowPane(5, 5);
        hbox.setAlignment(Pos.CENTER_RIGHT);
        hbox.setPrefWrapLength(900);

        final I18NButton resetButton = new I18NButton(translator, "Reset");
        Button plusButton = new Button("+");
        Button minusButton = new Button("−");

        hbox.getChildren().addAll(resetButton, plusButton, minusButton);

        // Whole texts (the reset button had a third of the row, "…" on a small screen), "+" and "−" as large as the
        // colors
        resetButton.setMinWidth(Region.USE_PREF_SIZE);
        for (Button button : List.of(plusButton, minusButton)) {
            button.getStyleClass().add("gp-heatmap-color-count");
            button.setMinWidth(Region.USE_PREF_SIZE);
        }

        resetButton.setOnAction((event) -> {
            config.setHeatMapColors(Configuration.DEFAULT_VALUE_HEATMAP_COLORS);
            hbox.getChildren().remove(3, hbox.getChildren().size());
            fillHBoxWithColorPickers(hbox, config);
            minusButton.setDisable(false);
        });

        minusButton.setOnAction(e -> {
            if (hbox.getChildren().size() > 5) {
                hbox.getChildren().remove(hbox.getChildren().size() - 1);
                plusButton.setDisable(false);
            }

            if (hbox.getChildren().size() == 5) {
                minusButton.setDisable(true);
            }
            updateHeatMapColorProperty(hbox, config);
        });

        plusButton.setOnAction(e -> {
            if (hbox.getChildren().size() < 10) {
                hbox.getChildren().add(heatMapColorPicker(Color.RED, hbox, config));
                updateHeatMapColorProperty(hbox, config);
                minusButton.setDisable(false);
            }

            if (hbox.getChildren().size() >= 10) {
                plusButton.setDisable(true);
            }
        });

        fillHBoxWithColorPickers(hbox, config);

        if (hbox.getChildren().size() >= 10) {
            plusButton.setDisable(true);
        } else if (hbox.getChildren().size() <= 5) {
            minusButton.setDisable(true);
        }

        return hbox;
    }

    /**
     * Saves the colors of the color pickers as the colors of the heatmaps.
     */
    private void updateHeatMapColorProperty(FlowPane hbox, Configuration config) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 3; i < hbox.getChildren().size(); i++) {
            stringBuilder.append(((ColorPicker) (hbox.getChildren().get(i))).getValue().toString());
            if (i != hbox.getChildren().size() - 1)
                stringBuilder.append(",");
        }
        log.info(stringBuilder.toString());
        config.setHeatMapColors(stringBuilder.toString());
    }
}
