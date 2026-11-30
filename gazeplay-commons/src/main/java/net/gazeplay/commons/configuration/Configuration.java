package net.gazeplay.commons.configuration;

import com.google.common.collect.Sets;
import javafx.beans.property.*;
import javafx.scene.paint.Color;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.configuration.observableproperties.*;
import net.gazeplay.commons.gaze.EyeTracker;
import net.gazeplay.commons.utils.games.GazePlayDirectories;

import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static net.gazeplay.commons.themes.BuiltInUiTheme.DEFAULT_THEME;

/**
 * The settings of a profile, stored in its GazePlay.properties file.
 * <p>
 * Each setting is a JavaFX property backed by a key of the file (see {@link ApplicationConfigBackedBooleanProperty} and
 * its siblings): the pages and the games bind to the property, and each change rewrites the whole file, atomically. The
 * names of the keys are a persistent format: they must not change (older names are migrated by {@code
 * LegacyConfigurationKeys}). The getters and setters below are shortcuts to the values of the properties.
 */
@Slf4j
public class Configuration {

    /* PROPERTY NAMES */
    /* Language settings */
    private static final String PROPERTY_NAME_LANGUAGE = "LANGUAGE";
    private static final String PROPERTY_NAME_COUNTRY = "COUNTRY";
    /* Games settings */
    private static final String PROPERTY_NAME_QUESTION_LENGTH = "QUESTION_LENGTH";
    private static final String PROPERTY_NAME_GAME_START_DELAY = "GAME_START_DELAY";
    private static final String PROPERTY_NAME_QUESTION_REASKED_ON_FAIL = "QUESTION_REASKED_ON_FAIL";
    private static final String PROPERTY_NAME_REWARD_SOUND_ENABLED = "REWARD_SOUND_ENABLED";
    // LIMITER_TIME_ENABLED, LIMITER_TIME, LIMITER_SCORE_ENABLED and LIMITER_SCORE (time and score limiters) removed on
    // 16/11/2026: ApplicationConfig keeps the unknown keys, an older file is read and saved with them, unused
    /* Settings of the evaluations (GazePlay Eval) */
    private static final String PROPERTY_NAME_TRANSITION_TIME = "TRANSITION_TIME";
    private static final String PROPERTY_NAME_DELAY_BEFORE_SELECTION_TIME = "DELAY_BEFORE_SELECTION_TIME";
    private static final String PROPERTY_NAME_QUESTION_TIME_ENABLED = "QUESTION_TIME_ENABLED";
    private static final String PROPERTY_NAME_QUESTION_TIME = "QUESTION_TIME";
    private static final String PROPERTY_NAME_COLUMNAR_IMAGES_ENABLED = "COLUMNAR_IMAGES_ENABLED";
    private static final String PROPERTY_NAME_SOUND_ENABLED = "SOUND_ENABLED";
    private static final String PROPERTY_NAME_FEEDBACK = "FEEDBACK";
    private static final String PROPERTY_NAME_EVAL_OPTIONS = "EVAL_OPTIONS";
    private static final String PROPERTY_NAME_EVAL_SOUND_BLOCKS_SELECTION = "EVAL_SOUND_BLOCKS_SELECTION";
    /* Eye-tracking settings */
    private static final String PROPERTY_NAME_EYE_TRACKER = "EYE_TRACKER";
    private static final String PROPERTY_NAME_FIXATION_LENGTH = "FIXATION_LENGTH";
    /* Graphics settings */
    private static final String PROPERTY_NAME_CSS_FILE = "CSS_FILE";
    // BACKGROUND_STYLE (light or dark background of the games), shown by no page, removed on 24/11/2026: only Race read
    // it; kept in the files as it is
    private static final String PROPERTY_NAME_BACKGROUND_ENABLED = "BACKGROUND_ENABLED";
    private static final String PROPERTY_NAME_DARK_THEME_ENABLED = "DARK_THEME_ENABLED";
    private static final String PROPERTY_NAME_MENU_BUTTONS_ORIENTATION = "MENU_BUTTONS_ORIENTATION";
    // BACKGROUND_COLOR, the background of the games and of the evaluations, no longer read since 24/11/2026 (the
    // background of their theme); kept in the files as it is
    private static final String PROPERTY_NAME_DARK_BUTTONS_ENABLED = "DARK_BUTTONS_ENABLED";
    private static final String PROPERTY_NAME_GAME_DARK_THEME_ENABLED = "GAME_DARK_THEME_ENABLED";
    private static final String PROPERTY_NAME_EVAL_DARK_THEME_ENABLED = "EVAL_DARK_THEME_ENABLED";
    private static final String PROPERTY_NAME_EVAL_DARK_BUTTONS_ENABLED = "EVAL_DARK_BUTTONS_ENABLED";
    /* Directories settings */
    // FILE_DIR, the files folder of a profile, no longer read (3/11/2026: the images of the user are in one folder,
    // GazePlayDirectories.getImagesDirectory); kept in the files as it is
    private static final String PROPERTY_NAME_MUSIC_DIR = "MUSIC_DIR";
    private static final String PROPERTY_NAME_WHERE_IS_IT_DIR = "WHERE_IS_IT_DIR";
    /* Stats settings */
    private static final String PROPERTY_NAME_HEATMAP_DISABLED = "HEATMAP_DISABLED";
    private static final String PROPERTY_NAME_HEATMAP_OPACITY = "HEATMAP_OPACITY";
    private static final String PROPERTY_NAME_HEATMAP_COLORS = "HEATMAP_COLORS";
    private static final String PROPERTY_NAME_TILE_COLORS = "TILE_COLORS";
    private static final String PROPERTY_NAME_AREA_OF_INTEREST_DISABLED = "AREA_OF_INTEREST_DISABLED";
    private static final String PROPERTY_NAME_VIDEO_RECORDING_ENABLED = "VIDEO_RECORDING_ENABLED";
    private static final String PROPERTY_NAME_FIXATION_SEQUENCE_DISABLED = "FIXATION_SEQUENCE_DISABLED";
    /* In game settings */
    private static final String PROPERTY_NAME_MUSIC_VOLUME = "MUSIC_VOLUME";
    private static final String PROPERTY_NAME_EFFECTS_VOLUME = "EFFECTS_VOLUME";
    private static final String PROPERTY_NAME_ANIMATION_SPEED_RATIO = "ANIMATION_SPEED_RATIO";
    private static final String PROPERTY_NAME_ELEMENT_SIZE = "ELEMENT_SIZE";
    private static final String PROPERTY_NAME_PROGRESS_BAR_SIZE = "PROGRESS_BAR_SIZE";
    private static final String PROPERTY_NAME_PROGRESS_BAR_COLOR = "PROGRESS_BAR_COLOR";
    private static final String PROPERTY_NAME_RING_THICKNESS = "RING_THICKNESS";
    private static final String PROPERTY_NAME_VOICE = "VOICE";
    private static final String PROPERTY_NAME_MOVING_FIXATION_KEPT = "MOVING_FIXATION_KEPT";
    private static final String PROPERTY_NAME_COLORING_PRINT_ENABLED = "COLORING_PRINT_ENABLED";
    private static final String PROPERTY_NAME_COLORING_SAVE_ENABLED = "COLORING_SAVE_ENABLED";
    /* Menu settings */
    private static final String PROPERTY_NAME_USER_NAME = "USER_NAME";
    private static final String PROPERTY_NAME_USER_PICTURE = "USER_PICTURE";
    private static final String PROPERTY_NAME_LATEST_NEWS_POPUP_LAST_SHOWN_TIME = "LATEST_NEWS_POPUP_LAST_SHOWN_TIME";
    private static final String PROPERTY_NAME_DISPLAY_NEWS_FORCED = "DISPLAY_NEWS_FORCED";
    private static final String PROPERTY_NAME_SHORTCUT_DIR = "SHORTCUT_DIR";
    private static final String PROPERTY_NAME_COLORS_DEFAULT_IMAGE = "COLORS_DEFAULT_IMAGE";
    private static final String PROPERTY_NAME_FAVORITE_GAMES = "FAVORITE_GAMES";
    private static final String PROPERTY_NAME_HIDDEN_CATEGORIES = "HIDDEN_CATEGORIES";

    /* DEFAULT VALUES */
    /* Games settings */
    private static final long DEFAULT_VALUE_QUESTION_LENGTH = 5000;
    private static final boolean DEFAULT_VALUE_QUESTION_REASKED_ON_FAIL = true;
    private static final boolean DEFAULT_VALUE_REWARD_SOUND_ENABLED = true;
    /* Settings of the evaluations (GazePlay Eval) */
    private static final int DEFAULT_VALUE_TRANSITION_TIME = 2000;
    private static final int DEFAULT_VALUE_DELAY_BEFORE_SELECTION_TIME = 1000;
    private static final boolean DEFAULT_VALUE_QUESTION_TIME_ENABLED = false;
    private static final int DEFAULT_VALUE_QUESTION_TIME = 5000;
    private static final boolean DEFAULT_VALUE_COLUMNAR_IMAGES_ENABLED = false;
    private static final boolean DEFAULT_VALUE_SOUND_ENABLED = true;
    private static final String DEFAULT_VALUE_FEEDBACK = Feedback.standard.toString();
    private static final String DEFAULT_VALUE_EVAL_OPTIONS = EvalOptions.Classique.name();
    private static final boolean DEFAULT_VALUE_EVAL_SOUND_BLOCKS_SELECTION = true;
    /* Eye-tracking settings */
    private static final String DEFAULT_VALUE_EYE_TRACKER = EyeTracker.tobii_and_mouse.toString();
    public static final int DEFAULT_VALUE_FIXATION_LENGTH = 2000;
    private static final int DEFAULT_VALUE_GAME_START_DELAY = 1000;
    /* Graphics settings */
    private static final String DEFAULT_VALUE_CSS_FILE = DEFAULT_THEME.getPreferredConfigPropertyValue();
    private static final boolean DEFAULT_VALUE_BACKGROUND_ENABLED = true;
    private static final boolean DEFAULT_VALUE_DARK_THEME_ENABLED = false;
    private static final String DEFAULT_VALUE_MENU_BUTTONS_ORIENTATION = "HORIZONTAL";
    /**
     * The buttons of the games, light or dark whatever the theme (maintainer's decision of 24/11/2026: 4 looks, light
     * or dark theme with light or dark buttons): light by default, well seen in both themes.
     */
    private static final boolean DEFAULT_VALUE_DARK_BUTTONS_ENABLED = false;
    /**
     * The theme of the games, apart from the theme of the menus (DARK_THEME_ENABLED, maintainer's decision of
     * 24/11/2026): chosen in the settings and in the menu Esc of a game; light by default.
     */
    private static final boolean DEFAULT_VALUE_GAME_DARK_THEME_ENABLED = false;
    /**
     * The theme and the buttons of the evaluations (GazePlay Eval and Eval Test), apart from those of the games
     * (maintainer's decision of 24/11/2026): chosen in the settings of the mode Evaluations only, never during an
     * evaluation (its menu Esc offers nothing more, so as not to disturb the results); light by default.
     */
    private static final boolean DEFAULT_VALUE_EVAL_DARK_THEME_ENABLED = false;
    private static final boolean DEFAULT_VALUE_EVAL_DARK_BUTTONS_ENABLED = false;
    /* Directories settings */
    public static final String DEFAULT_VALUE_MUSIC_DIR = "";
    public static final String DEFAULT_VALUE_WHERE_IS_IT_DIR = "";
    /* Stats settings */
    private static final boolean DEFAULT_VALUE_HEATMAP_DISABLED = false;
    private static final double DEFAULT_VALUE_HEATMAP_OPACITY = 0.7;
    public static final String DEFAULT_VALUE_HEATMAP_COLORS = "0000FF,00FF00,FFFF00,FF0000";
    public static final String DEFAULT_VALUE_TILE_COLORS = "FFA500";
    private static final boolean DEFAULT_VALUE_AREA_OF_INTEREST_DISABLED = false;
    private static final boolean DEFAULT_VALUE_VIDEO_RECORDING_ENABLED = false;
    private static final boolean DEFAULT_VALUE_FIXATION_SEQUENCE_DISABLED = false;
    /* In game settings */
    public static final String DEFAULT_VALUE_BACKGROUND_MUSIC = "songidea(copycat)_0.mp3";
    public static final double DEFAULT_VALUE_MUSIC_VOLUME = 0.25d;
    public static final double DEFAULT_VALUE_EFFECTS_VOLUME = DEFAULT_VALUE_MUSIC_VOLUME;
    public static final double DEFAULT_VALUE_ANIMATION_SPEED_RATIO = 1;
    public static final int DEFAULT_VALUE_ELEMENT_SIZE = 100;
    private static final int DEFAULT_VALUE_PROGRESS_BAR_SIZE = 100;
    /**
     * Color of the rings of the fixations meaning the main color of the menus (17/11/2026: the rings of the reviewed
     * games are in that color; the other values are color names).
     */
    public static final String RING_COLOR_ACCENT = "ACCENT";

    private static final String DEFAULT_VALUE_PROGRESS_BAR_COLOR = RING_COLOR_ACCENT;
    /**
     * Thickness of the rings of the fixations, in percent of the width chosen by each game (18/11/2026, maintainer's
     * request: the setting changes the width of the line of the ring, never its diameter). A new key, so that a value
     * of the former PROGRESS_BAR_SIZE (a diameter, from 15 to 100) is not read as a thickness.
     */
    public static final int DEFAULT_VALUE_RING_THICKNESS = 100;
    public static final int MIN_RING_THICKNESS = 50;
    public static final int MAX_RING_THICKNESS = 200;
    /**
     * The voice saying the questions of the games, chosen in the settings of the main menu, not in the menu Esc
     * (maintainer's request of 18/11/2026; it used to be drawn at random at each game): a woman ("w") or a man ("m"),
     * the letters of the names of the sound files.
     */
    public static final String VOICE_FEMALE = "w";
    public static final String VOICE_MALE = "m";
    public static final String DEFAULT_VALUE_VOICE = VOICE_FEMALE;
    /**
     * When the gaze leaves a moving target during its fixation (maintainer's decision of 20/11/2026, after a tester's
     * feedback): false, the fixation starts again from zero (the base rule of the games, by default); true, it keeps its
     * progress and goes on when the gaze comes back on the same target. Only for the fixations of moving targets
     * (Ninja, Bubbles, Cream pie with moving targets, Divisor).
     */
    public static final boolean DEFAULT_VALUE_MOVING_FIXATION_KEPT = false;
    /**
     * Whether the coloring game shows its buttons "Print" and "Keep my drawing" (tester's feedback of 24/11/2026,
     * points 74 and 75: a child alone could print many times; maintainer's choice of 26/11/2026: both shown by default).
     */
    public static final boolean DEFAULT_VALUE_COLORING_PRINT_ENABLED = true;
    public static final boolean DEFAULT_VALUE_COLORING_SAVE_ENABLED = true;
    /* Menu settings */
    private static final String DEFAULT_VALUE_USER_NAME = "";
    private static final String DEFAULT_VALUE_USER_PICTURE = "";
    private static final boolean DEFAULT_VALUE_DISPLAY_NEWS_FORCED = false;
    public static final String DEFAULT_VALUE_COLORS_DEFAULT_IMAGE = "data/colors/images/draw-flower.png";

    /* PROPERTIES */
    /* Language settings */
    @Getter
    private final StringProperty languageProperty;
    @Getter
    private final StringProperty countryProperty;
    /* Games settings */
    @Getter
    private final LongProperty questionLengthProperty;
    @Getter
    private final BooleanProperty questionReaskedOnFailProperty;
    @Getter
    private final BooleanProperty rewardSoundEnabledProperty;
    /* Settings of the evaluations (GazePlay Eval) */
    @Getter
    private final IntegerProperty transitionTimeProperty;
    @Getter
    private final IntegerProperty delayBeforeSelectionTimeProperty;
    @Getter
    private final BooleanProperty questionTimeEnabledProperty;
    @Getter
    private final IntegerProperty questionTimeProperty;
    @Getter
    private final BooleanProperty columnarImagesEnabledProperty;
    @Getter
    private final BooleanProperty soundEnabledProperty;
    @Getter
    private final StringProperty feedbackProperty;
    @Getter
    private final StringProperty evalOptionsProperty;
    @Getter
    private final BooleanProperty evalSoundBlocksSelectionProperty;
    /* Eye-tracking settings */
    @Getter
    private final StringProperty eyeTrackerProperty;
    @Getter
    private final IntegerProperty fixationLengthProperty;
    /**
     * The milliseconds during which nothing can be selected when a game or a round appears.
     */
    @Getter
    private final IntegerProperty gameStartDelayProperty;
    /* Graphics settings */
    @Getter
    private final StringProperty cssFileProperty;
    @Getter
    private final BooleanProperty backgroundEnabledProperty;
    @Getter
    private final BooleanProperty darkThemeEnabledProperty;
    @Getter
    private final BooleanProperty darkButtonsEnabledProperty;
    @Getter
    private final BooleanProperty gameDarkThemeEnabledProperty;
    @Getter
    private final BooleanProperty evalDarkThemeEnabledProperty;
    @Getter
    private final BooleanProperty evalDarkButtonsEnabledProperty;
    @Getter
    private final StringProperty menuButtonsOrientationProperty;
    /* Directories settings */
    @Getter
    private final StringProperty musicDirProperty;
    @Getter
    private final StringProperty whereIsItDirProperty;
    /* Stats settings */
    @Getter
    private final BooleanProperty heatMapDisabledProperty;
    @Getter
    private final DoubleProperty heatMapOpacityProperty;
    @Getter
    private final StringProperty heatMapColorsProperty;
    @Getter
    private final StringProperty tileColorsProperty;
    @Getter
    private final BooleanProperty areaOfInterestDisabledProperty;
    @Getter
    private final BooleanProperty fixationSequenceDisabledProperty;
    @Getter
    private final BooleanProperty videoRecordingEnabledProperty;
    /* In game settings */
    @Getter
    private final DoubleProperty musicVolumeProperty;
    @Getter
    private final DoubleProperty effectsVolumeProperty;
    @Getter
    private final DoubleProperty animationSpeedRatioProperty;
    @Getter
    private final IntegerProperty elementSizeProperty;
    @Getter
    private final IntegerProperty progressBarSizeProperty;
    @Getter
    private final StringProperty progressBarColorProperty;
    @Getter
    private final IntegerProperty ringThicknessProperty;
    @Getter
    private final StringProperty voiceProperty;
    @Getter
    private final BooleanProperty movingFixationKeptProperty;
    @Getter
    private final BooleanProperty coloringPrintEnabledProperty;
    @Getter
    private final BooleanProperty coloringSaveEnabledProperty;
    /* Menu settings */
    @Getter
    private final StringProperty userNameProperty;
    @Getter
    private final StringProperty userPictureProperty;
    @Getter
    private final LongProperty latestNewsPopupShownTime;
    @Getter
    private final BooleanProperty latestNewsDisplayForcedProperty;
    @Getter
    private final StringProperty colorsDefaultImageProperty;
    @Getter
    private final StringProperty shortcutDirProperty;
    @Getter
    private final SetProperty<String> favoriteGamesProperty;
    @Getter
    private final SetProperty<String> hiddenCategoriesProperty;

    private final File configFile;
    private final ApplicationConfig applicationConfig;

    /**
     * @param configFile        the GazePlay.properties file written at each change
     * @param applicationConfig the values read from it (empty for a new profile)
     */
    protected Configuration(final File configFile, final ApplicationConfig applicationConfig) {
        this.configFile = configFile;
        this.applicationConfig = applicationConfig;
        final PropertyChangeListener propertyChangeListener = evt -> saveConfigIgnoringExceptions();

        /* Language settings */
        languageProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_LANGUAGE, Locale.getDefault().getISO3Language(), propertyChangeListener);
        countryProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_COUNTRY, Locale.getDefault().getCountry(), propertyChangeListener);

        /* Games settings */
        questionLengthProperty = new ApplicationConfigBackedLongProperty(applicationConfig, PROPERTY_NAME_QUESTION_LENGTH, DEFAULT_VALUE_QUESTION_LENGTH, propertyChangeListener);
        questionReaskedOnFailProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_QUESTION_REASKED_ON_FAIL, DEFAULT_VALUE_QUESTION_REASKED_ON_FAIL, propertyChangeListener);
        rewardSoundEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_REWARD_SOUND_ENABLED, DEFAULT_VALUE_REWARD_SOUND_ENABLED, propertyChangeListener);
        tileColorsProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_TILE_COLORS, DEFAULT_VALUE_TILE_COLORS, propertyChangeListener);

        /* Settings of the evaluations (GazePlay Eval) */
        transitionTimeProperty = new ApplicationConfigBackedIntegerProperty(applicationConfig, PROPERTY_NAME_TRANSITION_TIME, DEFAULT_VALUE_TRANSITION_TIME, propertyChangeListener);
        delayBeforeSelectionTimeProperty = new ApplicationConfigBackedIntegerProperty(applicationConfig, PROPERTY_NAME_DELAY_BEFORE_SELECTION_TIME, DEFAULT_VALUE_DELAY_BEFORE_SELECTION_TIME, propertyChangeListener);
        questionTimeEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_QUESTION_TIME_ENABLED, DEFAULT_VALUE_QUESTION_TIME_ENABLED, propertyChangeListener);
        questionTimeProperty = new ApplicationConfigBackedIntegerProperty(applicationConfig, PROPERTY_NAME_QUESTION_TIME, DEFAULT_VALUE_QUESTION_TIME, propertyChangeListener);
        columnarImagesEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_COLUMNAR_IMAGES_ENABLED, DEFAULT_VALUE_COLUMNAR_IMAGES_ENABLED, propertyChangeListener);
        soundEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_SOUND_ENABLED, DEFAULT_VALUE_SOUND_ENABLED, propertyChangeListener);
        feedbackProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_FEEDBACK, DEFAULT_VALUE_FEEDBACK, propertyChangeListener);
        evalOptionsProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_EVAL_OPTIONS, DEFAULT_VALUE_EVAL_OPTIONS, propertyChangeListener);
        evalSoundBlocksSelectionProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_EVAL_SOUND_BLOCKS_SELECTION, DEFAULT_VALUE_EVAL_SOUND_BLOCKS_SELECTION, propertyChangeListener);

        /* Eye-tracking settings */
        eyeTrackerProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_EYE_TRACKER, DEFAULT_VALUE_EYE_TRACKER, propertyChangeListener);
        fixationLengthProperty = new ApplicationConfigBackedIntegerProperty(applicationConfig, PROPERTY_NAME_FIXATION_LENGTH, DEFAULT_VALUE_FIXATION_LENGTH, propertyChangeListener);
        gameStartDelayProperty = new ApplicationConfigBackedIntegerProperty(applicationConfig, PROPERTY_NAME_GAME_START_DELAY, DEFAULT_VALUE_GAME_START_DELAY, propertyChangeListener);

        /* Graphics settings */
        cssFileProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_CSS_FILE, DEFAULT_VALUE_CSS_FILE, propertyChangeListener);
        backgroundEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_BACKGROUND_ENABLED, DEFAULT_VALUE_BACKGROUND_ENABLED, propertyChangeListener);
        darkThemeEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_DARK_THEME_ENABLED, DEFAULT_VALUE_DARK_THEME_ENABLED, propertyChangeListener);
        menuButtonsOrientationProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_MENU_BUTTONS_ORIENTATION, DEFAULT_VALUE_MENU_BUTTONS_ORIENTATION, propertyChangeListener);
        darkButtonsEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_DARK_BUTTONS_ENABLED, DEFAULT_VALUE_DARK_BUTTONS_ENABLED, propertyChangeListener);
        gameDarkThemeEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_GAME_DARK_THEME_ENABLED, DEFAULT_VALUE_GAME_DARK_THEME_ENABLED, propertyChangeListener);
        evalDarkThemeEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_EVAL_DARK_THEME_ENABLED, DEFAULT_VALUE_EVAL_DARK_THEME_ENABLED, propertyChangeListener);
        evalDarkButtonsEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_EVAL_DARK_BUTTONS_ENABLED, DEFAULT_VALUE_EVAL_DARK_BUTTONS_ENABLED, propertyChangeListener);

        /* Directories settings */
        musicDirProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_MUSIC_DIR, DEFAULT_VALUE_MUSIC_DIR, propertyChangeListener);
        whereIsItDirProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_WHERE_IS_IT_DIR, DEFAULT_VALUE_WHERE_IS_IT_DIR, propertyChangeListener);

        /* Stats settings */
        heatMapOpacityProperty = new ApplicationConfigBackedDoubleProperty(applicationConfig, PROPERTY_NAME_HEATMAP_OPACITY, DEFAULT_VALUE_HEATMAP_OPACITY, propertyChangeListener);
        heatMapColorsProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_HEATMAP_COLORS, DEFAULT_VALUE_HEATMAP_COLORS, propertyChangeListener);
        heatMapDisabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_HEATMAP_DISABLED, DEFAULT_VALUE_HEATMAP_DISABLED, propertyChangeListener);
        areaOfInterestDisabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_AREA_OF_INTEREST_DISABLED, DEFAULT_VALUE_AREA_OF_INTEREST_DISABLED, propertyChangeListener);
        fixationSequenceDisabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_FIXATION_SEQUENCE_DISABLED, DEFAULT_VALUE_FIXATION_SEQUENCE_DISABLED, propertyChangeListener);
        videoRecordingEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_VIDEO_RECORDING_ENABLED, DEFAULT_VALUE_VIDEO_RECORDING_ENABLED, propertyChangeListener);

        /* In game settings */
        musicVolumeProperty = new ApplicationConfigBackedDoubleProperty(applicationConfig, PROPERTY_NAME_MUSIC_VOLUME, DEFAULT_VALUE_MUSIC_VOLUME, propertyChangeListener);
        effectsVolumeProperty = new ApplicationConfigBackedDoubleProperty(applicationConfig, PROPERTY_NAME_EFFECTS_VOLUME, DEFAULT_VALUE_EFFECTS_VOLUME, propertyChangeListener);
        animationSpeedRatioProperty = new ApplicationConfigBackedDoubleProperty(applicationConfig, PROPERTY_NAME_ANIMATION_SPEED_RATIO, DEFAULT_VALUE_ANIMATION_SPEED_RATIO, propertyChangeListener);
        elementSizeProperty = new ApplicationConfigBackedIntegerProperty(applicationConfig, PROPERTY_NAME_ELEMENT_SIZE, DEFAULT_VALUE_ELEMENT_SIZE, propertyChangeListener);
        progressBarSizeProperty = new ApplicationConfigBackedIntegerProperty(applicationConfig, PROPERTY_NAME_PROGRESS_BAR_SIZE, DEFAULT_VALUE_PROGRESS_BAR_SIZE, propertyChangeListener);
        progressBarColorProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_PROGRESS_BAR_COLOR, DEFAULT_VALUE_PROGRESS_BAR_COLOR, propertyChangeListener);
        ringThicknessProperty = new ApplicationConfigBackedIntegerProperty(applicationConfig, PROPERTY_NAME_RING_THICKNESS, DEFAULT_VALUE_RING_THICKNESS, propertyChangeListener);
        voiceProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_VOICE, DEFAULT_VALUE_VOICE, propertyChangeListener);
        movingFixationKeptProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_MOVING_FIXATION_KEPT, DEFAULT_VALUE_MOVING_FIXATION_KEPT, propertyChangeListener);
        coloringPrintEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_COLORING_PRINT_ENABLED, DEFAULT_VALUE_COLORING_PRINT_ENABLED, propertyChangeListener);
        coloringSaveEnabledProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_COLORING_SAVE_ENABLED, DEFAULT_VALUE_COLORING_SAVE_ENABLED, propertyChangeListener);

        /* Menu settings */
        userNameProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_USER_NAME, DEFAULT_VALUE_USER_NAME, propertyChangeListener);
        userPictureProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_USER_PICTURE, DEFAULT_VALUE_USER_PICTURE, propertyChangeListener);
        latestNewsPopupShownTime = new ApplicationConfigBackedLongProperty(applicationConfig, PROPERTY_NAME_LATEST_NEWS_POPUP_LAST_SHOWN_TIME, 0, propertyChangeListener);
        latestNewsDisplayForcedProperty = new ApplicationConfigBackedBooleanProperty(applicationConfig, PROPERTY_NAME_DISPLAY_NEWS_FORCED, DEFAULT_VALUE_DISPLAY_NEWS_FORCED, propertyChangeListener);
        shortcutDirProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_SHORTCUT_DIR, GazePlayDirectories.getShortcutDirectory().getAbsolutePath(), propertyChangeListener);
        colorsDefaultImageProperty = new ApplicationConfigBackedStringProperty(applicationConfig, PROPERTY_NAME_COLORS_DEFAULT_IMAGE, DEFAULT_VALUE_COLORS_DEFAULT_IMAGE, propertyChangeListener);
        favoriteGamesProperty = new ApplicationConfigBackedStringSetProperty(applicationConfig, PROPERTY_NAME_FAVORITE_GAMES, Sets.newLinkedHashSet(), propertyChangeListener);
        hiddenCategoriesProperty = new ApplicationConfigBackedStringSetProperty(applicationConfig, PROPERTY_NAME_HIDDEN_CATEGORIES, Sets.newLinkedHashSet(), propertyChangeListener);

        if (eyeTrackerProperty.getValue().equals("tobii_eyeX_4C")) {
            eyeTrackerProperty.setValue("tobii");
        }
        // EyeTribe was removed (October 2026): the mouse, as without eye tracker
        if (eyeTrackerProperty.getValue().equals("eyetribe")) {
            eyeTrackerProperty.setValue("mouse_control");
        }
        musicVolumeProperty.addListener(new RatioChangeListener(musicVolumeProperty));
        effectsVolumeProperty.addListener(new RatioChangeListener(effectsVolumeProperty));
    }

    /**
     * Writes the whole configuration into a temporary file, then replaces the configuration file with it. Readers
     * (e.g. the JVM launched for a game) and crashes during the write can therefore never see a partially written
     * file, which would silently bring back default values. The content and format of the file are unchanged.
     */
    private synchronized void saveConfig() throws IOException {
        log.info("Saving Config {} ...", configFile);
        final Path target = configFile.toPath().toAbsolutePath();
        final Path directory = target.getParent();
        final Path fileName = target.getFileName();
        if (directory == null || fileName == null) {
            throw new IOException("Invalid configuration file path: " + target);
        }
        final Path temporaryFile = Files.createTempFile(directory, fileName.toString(), ".tmp");
        try {
            if (Files.exists(target) && Files.getFileStore(target).supportsFileAttributeView(PosixFileAttributeView.class)) {
                // Temporary files are private (rw-------) on POSIX systems: keep the permissions of the replaced file
                Files.setPosixFilePermissions(temporaryFile, Files.getPosixFilePermissions(target));
            }
            try (final OutputStream fileOutputStream = Files.newOutputStream(temporaryFile)) {
                final String fileComment = "Automatically generated by GazePlay";
                applicationConfig.store(fileOutputStream, fileComment);
            }
            try {
                Files.move(temporaryFile, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (final AtomicMoveNotSupportedException e) {
                Files.move(temporaryFile, target, StandardCopyOption.REPLACE_EXISTING);
            } catch (final IOException e) {
                // e.g. on Windows, the file is held open by another process (antivirus, indexer...) without delete
                // sharing: fall back to the former in-place rewrite rather than losing the change
                log.warn("Could not replace {} atomically, rewriting it in place", target, e);
                Files.write(target, Files.readAllBytes(temporaryFile));
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    /**
     * Reads the file again, e.g. when a game ends: a game runs in its own JVM, which writes the settings changed in its
     * menu (Esc) in the same file. Without this, the menus kept their former values in memory, showed them in the
     * settings, and wrote them back at their next change of a setting, erasing those of the game (seen on 24/11/2026).
     * The values are read from the file at each access: nothing else to update. A missing or unreadable file keeps the
     * values in memory.
     */
    public void reloadFromFile() {
        final java.util.Properties properties = ConfigurationSource.readProperties(configFile);
        if (properties != null) {
            applicationConfig.replaceAll(properties);
        }
    }

    /**
     * When everything is using an ApplicationConfigBacked...Property, there is no need to call this method anymore,
     * it should be called by the ApplicationConfigBacked...Property itself.
     */
    @Deprecated
    public void saveConfigIgnoringExceptions() {
        try {
            saveConfig();
        } catch (final IOException e) {
            log.error("Exception while writing configuration to file {}", configFile, e);
        }
    }

    /* GETTERS */

    /* Language settings */

    /**
     * French, the language of a French profile (or of a new profile on a French system).
     */
    public static final String LANGUAGE_FRENCH = "fra";

    /**
     * English, the language of every other profile.
     */
    public static final String LANGUAGE_ENGLISH = "eng";

    /**
     * @return the language of the interface: French or English, the only languages of GazePlay Learning since
     * 18/11/2026 (maintainer's decision: the 19 other languages were translated for 12 to 20 % of the texts). A profile
     * saved in another language, or a new profile on a system in another language, is read in English; the file is not
     * rewritten until the language is chosen again.
     */
    public String getLanguage() {
        return LANGUAGE_FRENCH.equals(languageProperty.getValue()) ? LANGUAGE_FRENCH : LANGUAGE_ENGLISH;
    }

    /**
     * @return the voice saying the questions of the games: {@link #VOICE_MALE} ("m") or {@link #VOICE_FEMALE} ("w"),
     * a woman for any other value
     */
    public String getVoice() {
        return VOICE_MALE.equals(voiceProperty.getValue()) ? VOICE_MALE : VOICE_FEMALE;
    }

    /**
     * @return the country of the language: France for French, the United Kingdom for English (one variant of each
     * since 18/11/2026)
     */
    public String getCountry() {
        return LANGUAGE_FRENCH.equals(getLanguage()) ? "FR" : "GB";
    }

    /* Games settings */

    /**
     * @return the time a question of a game is shown, in milliseconds (QUESTION_LENGTH)
     */
    public long getQuestionLength() {
        return questionLengthProperty.getValue();
    }

    /**
     * @return whether a game asks its question again after a wrong answer
     */
    public Boolean isQuestionReaskedOnFail() {
        return questionReaskedOnFailProperty.getValue();
    }

    /**
     * @return whether the games play the sound of the "Bravo" screen
     */
    public Boolean isRewardSoundEnabled() {
        return rewardSoundEnabledProperty.getValue();
    }

    /* Settings of the evaluations (GazePlay Eval) */

    /**
     * @return the former time between two screens of an evaluation, in milliseconds. Read by no code any more; the key
     * stays in the files.
     */
    public Integer getTransitionTime() {
        return transitionTimeProperty.getValue();
    }

    /**
     * @return the delay before a selection is possible on a screen of an evaluation, in milliseconds
     */
    public Integer getDelayBeforeSelectionTime() {
        return delayBeforeSelectionTimeProperty.getValue();
    }

    /**
     * @return whether the former evaluations limited the time of a question. Read by no code any more; the key stays
     * in the files.
     */
    public Boolean isQuestionTimeEnabled() {
        return questionTimeEnabledProperty.getValue();
    }

    /**
     * @return the former time limit of a question of an evaluation. Read by no code any more; the key stays in the
     * files.
     */
    public Integer getQuestionTime() {
        return questionTimeProperty.getValue();
    }

    /**
     * @return whether the former evaluations showed their images in columns. Read by no code any more; the key stays
     * in the files.
     */
    public Boolean isColumnarImagesEnabled() {
        return columnarImagesEnabledProperty.getValue();
    }

    /**
     * @return whether the former evaluations played their sounds. Read by no code any more; the key stays in the files.
     */
    public Boolean isSoundEnabled() {
        return soundEnabledProperty.getValue();
    }

    /**
     * @return the former feedback of the evaluations after an answer. Read by no code any more; the key stays in the
     * files.
     */
    public String getFeedback() {
        return feedbackProperty.getValue();
    }

    /**
     * @return how the evaluations are taken (EVAL_OPTIONS); the classic mode for an unknown value
     */
    public EvalOptions getEvalOptions() {
        return EvalOptions.fromConfigValue(evalOptionsProperty.getValue());
    }

    /**
     * @return whether, in an evaluation, the sound of a selected cell blocks the other selections until its end
     */
    public boolean isEvalSoundBlocksSelection() {
        return evalSoundBlocksSelectionProperty.getValue();
    }

    /* Eye-tracking settings */

    /**
     * @return the input of the games (EYE_TRACKER): "mouse_control", "tobii" or "tobii_and_mouse"
     */
    public String getEyeTracker() {
        return eyeTrackerProperty.getValue();
    }

    /**
     * @return the length of a fixation selecting a target, in milliseconds
     */
    public Integer getFixationLength() {
        return fixationLengthProperty.getValue();
    }

    /**
     * @return the delay before new choices of a game can be selected, in milliseconds (GAME_START_DELAY)
     */
    public int getGameStartDelay() {
        return gameStartDelayProperty.getValue();
    }

    /* Graphics settings */

    /**
     * @return the main color of the menus (CSS_FILE, e.g. "builtin:GREEN"; the key kept its former name)
     */
    public String getCssFile() {
        return cssFileProperty.getValue();
    }

    /**
     * @return whether the games show their background images
     */
    public Boolean isBackgroundEnabled() {
        return backgroundEnabledProperty.getValue();
    }

    /**
     * @return whether the menus are in the dark theme (else light)
     */
    public Boolean isDarkThemeEnabled() {
        return darkThemeEnabledProperty.getValue();
    }

    /**
     * @return whether the buttons of the games are dark (else light), whatever the theme
     */
    public Boolean isDarkButtonsEnabled() {
        return darkButtonsEnabledProperty.getValue();
    }

    /**
     * @return whether the games are in the dark theme (else light), apart from the theme of the menus
     */
    public Boolean isGameDarkThemeEnabled() {
        return gameDarkThemeEnabledProperty.getValue();
    }

    /**
     * @return whether the evaluations are in the dark theme (else light), apart from the games and the menus
     */
    public Boolean isEvalDarkThemeEnabled() {
        return evalDarkThemeEnabledProperty.getValue();
    }

    /**
     * @return whether the buttons of the evaluations are dark (else light), whatever their theme
     */
    public Boolean isEvalDarkButtonsEnabled() {
        return evalDarkButtonsEnabledProperty.getValue();
    }

    /**
     * @return the orientation of the cards of the games in the menu (a value of GameButtonOrientation)
     */
    public String getMenuButtonsOrientation() {
        return menuButtonsOrientationProperty.getValue();
    }

    /* Directories settings */

    /**
     * @return the folder of the music played in the menus and the games
     */
    public String getMusicDir() {
        return musicDirProperty.getValue();
    }

    /**
     * @return the former folder of the games "Where is it?" made by the user (now in the folder ou-est-ce of the
     * GazePlay folder). Read by no code any more; the key stays in the files.
     */
    public String getWhereIsItDir() {
        return whereIsItDirProperty.getValue();
    }

    /* Stats settings */

    /**
     * @return whether the statistics screen hides its heatmaps
     */
    public Boolean isHeatMapDisabled() {
        return heatMapDisabledProperty.getValue();
    }

    /**
     * @return the opacity of the heatmaps over the screenshot of the game, from 0 to 1
     */
    public Double getHeatMapOpacity() {
        return heatMapOpacityProperty.getValue();
    }

    /**
     * @return the colors of the heatmaps, from the coldest to the hottest
     */
    public List<Color> getHeatMapColors() {
        final String colorsString = heatMapColorsProperty.getValue();
        final List<Color> colors = new ArrayList<>();
        for (final String colorString : colorsString.split(",")) {
            colors.add(Color.web(colorString));
        }
        return colors;
    }

    /**
     * @return the color of the lit tile of the former Piano; read by no game since the review of the Piano
     * (13/11/2026: its keys have their own colors), the key stays in the files
     */
    public Color getTileColors(){
        return Color.web(tileColorsProperty.getValue());
    }

    /**
     * Despite its name, kept because it is the key of the file (AREA_OF_INTEREST_DISABLED): true means that the areas
     * of interest are ENABLED (button shown on the statistics screen).
     */
    public Boolean isAreaOfInterestDisabled() {
        return areaOfInterestDisabledProperty.getValue();
    }

    /**
     * @return whether the statistics screen hides the sequence of the fixations
     */
    public Boolean isFixationSequenceDisabled() {
        return fixationSequenceDisabledProperty.getValue();
    }

    /**
     * @return whether the games are filmed (off by default)
     */
    public Boolean isVideoRecordingEnabled() {
        return videoRecordingEnabledProperty.getValue();
    }

    /* In game settings */

    /**
     * @return the volume of the music, from 0 to 1
     */
    public Double getMusicVolume() {
        return musicVolumeProperty.getValue();
    }

    /**
     * @return the volume of the sounds of the games, from 0 to 1
     */
    public Double getEffectsVolume() {
        return effectsVolumeProperty.getValue();
    }

    /**
     * @return the speed of the moving elements of the games, as a factor of their normal speed
     */
    public Double getAnimationSpeedRatio() {
        return animationSpeedRatioProperty.getValue();
    }

    /**
     * @return the size of the elements of the games, in percent of their normal size
     */
    public Integer getElementSize() {
        return elementSizeProperty.getValue();
    }

    /**
     * @return the size of the progress indicators of the games, in percent
     */
    public Integer getProgressBarSize() {
        return progressBarSizeProperty.getValue();
    }

    /**
     * @return the color of the rings of the fixations (a name of color, or the main color of the menus)
     */
    public String getProgressBarColor() {
        return progressBarColorProperty.getValue();
    }

    /**
     * Puts back the default values of the settings of the games, those of the menu Esc of a game (maintainer's request
     * of 18/11/2026): the volumes, the fixation length, the speed and the size of the elements, the thickness and the
     * color of the rings, the fixation of the moving targets. The other settings (language, folders, profile,
     * statistics...) are kept.
     */
    public void resetGameSettings() {
        movingFixationKeptProperty.set(DEFAULT_VALUE_MOVING_FIXATION_KEPT);
        musicVolumeProperty.set(DEFAULT_VALUE_MUSIC_VOLUME);
        effectsVolumeProperty.set(DEFAULT_VALUE_EFFECTS_VOLUME);
        fixationLengthProperty.set(DEFAULT_VALUE_FIXATION_LENGTH);
        animationSpeedRatioProperty.set(DEFAULT_VALUE_ANIMATION_SPEED_RATIO);
        elementSizeProperty.set(DEFAULT_VALUE_ELEMENT_SIZE);
        ringThicknessProperty.set(DEFAULT_VALUE_RING_THICKNESS);
        progressBarColorProperty.set(DEFAULT_VALUE_PROGRESS_BAR_COLOR);
    }

    /**
     * @return the thickness of the rings of the fixations, in percent of the width chosen by each game, within
     * {@link #MIN_RING_THICKNESS} and {@link #MAX_RING_THICKNESS}
     */
    public int getRingThickness() {
        final Integer value = ringThicknessProperty.getValue();
        if (value == null) {
            return DEFAULT_VALUE_RING_THICKNESS;
        }
        return Math.max(MIN_RING_THICKNESS, Math.min(MAX_RING_THICKNESS, value));
    }

    /**
     * @return whether the fixation of a moving target keeps its progress when the gaze leaves it (see
     *   {@link #DEFAULT_VALUE_MOVING_FIXATION_KEPT}); read at each step by the games, so that the menu Esc acts at once
     */
    public boolean isMovingFixationKept() {
        return Boolean.TRUE.equals(movingFixationKeptProperty.getValue());
    }

    /**
     * @return whether the coloring game shows its button "Print" (see {@link #DEFAULT_VALUE_COLORING_PRINT_ENABLED})
     */
    public boolean isColoringPrintEnabled() {
        return !Boolean.FALSE.equals(coloringPrintEnabledProperty.getValue());
    }

    /**
     * @return whether the coloring game shows its button "Keep my drawing" (see
     *   {@link #DEFAULT_VALUE_COLORING_SAVE_ENABLED})
     */
    public boolean isColoringSaveEnabled() {
        return !Boolean.FALSE.equals(coloringSaveEnabledProperty.getValue());
    }

    /* Menu settings */

    /**
     * @return the name of the current profile, empty for the default profile
     */
    public String getUserName() {
        return userNameProperty.getValue();
    }

    /**
     * @return the path of the picture of the current profile, empty for none
     */
    public String getUserPicture() {
        return userPictureProperty.getValue();
    }

    /**
     * @return whether the former window of the news was always shown. Read by no code any more; the key stays in the
     * files.
     */
    public Boolean isLatestNewsDisplayForced() {
        return latestNewsDisplayForcedProperty.getValue();
    }

    /**
     * @return the folder of the shortcuts of the games created from the settings (the Desktop by default)
     */
    public String getShortcutDir() {
        return shortcutDirProperty.getValue();
    }

    /**
     * @return the former drawing of the coloring game shown first. Read by no code any more; the key stays in the
     * files.
     */
    public String getColorsDefaultImage() {
        return colorsDefaultImageProperty.getValue();
    }

    /* SETTERS */

    /* Language settings */

    /**
     * Sets the language of the interface (three letters, e.g. "fra").
     */
    public void setLanguage(final String language) {
        languageProperty.setValue(language);
    }

    /**
     * Sets the country of the language (e.g. "FR").
     */
    public void setCountry(final String country) {
        countryProperty.setValue(country);
    }

    /* Eye-tracking settings */

    /**
     * Sets the input of the games (see {@link #getEyeTracker()}).
     */
    public void setEyeTracker(final String eyeTracker) {
        eyeTrackerProperty.setValue(eyeTracker);
    }

    /**
     * Sets the length of a fixation, in milliseconds.
     */
    public void setFixationLength(final int fixationLength) {
        fixationLengthProperty.setValue(fixationLength);
    }

    /* Graphics settings */

    /**
     * Sets the main color of the menus (see {@link #getCssFile()}).
     */
    public void setCssFile(final String cssFile) {
        cssFileProperty.setValue(cssFile);
    }

    /**
     * Sets the theme of the menus. Called by no code (the theme button sets the property).
     */
    public void setDarkThemeEnabled(final boolean darkThemeEnabled) {
        darkThemeEnabledProperty.setValue(darkThemeEnabled);
    }

    /**
     * Sets the orientation of the cards of the games in the menu.
     */
    public void setMenuButtonsOrientation(final String menuButtonsOrientation) {
        menuButtonsOrientationProperty.setValue(menuButtonsOrientation);
    }

    /* Directories settings */

    /**
     * Sets the folder of the music.
     */
    public void setMusicDir(final String musicDir) {
        musicDirProperty.setValue(musicDir);
    }

    /**
     * Sets the former folder of the games "Where is it?". Called by no code.
     */
    public void setWhereIsItDir(final String whereIsItDir) {
        whereIsItDirProperty.setValue(whereIsItDir);
    }

    /* Stats settings */

    /**
     * Sets the opacity of the heatmaps, from 0 to 1.
     */
    public void setHeatMapOpacity(final double heatMapOpacity) {
        heatMapOpacityProperty.setValue(heatMapOpacity);
    }

    /**
     * Sets the colors of the heatmaps: web colors separated by commas, from the coldest to the hottest.
     */
    public void setHeatMapColors(final String heatMapColors) {
        heatMapColorsProperty.setValue(heatMapColors);
    }

    /* In game settings */

    /**
     * Sets the speed of the moving elements of the games. Called by no code (the slider sets the property).
     */
    public void setAnimationSpeedRatio(double animationSpeedRatio) {
        animationSpeedRatioProperty.setValue(animationSpeedRatio);
    }

    /* Menu settings */

    /**
     * Sets the name of the current profile.
     */
    public void setUserName(final String newName) {
        userNameProperty.setValue(newName);
    }

    /**
     * Sets the path of the picture of the current profile.
     */
    public void setUserPicture(final String newPicture) {
        userPictureProperty.setValue(newPicture);
    }

    /**
     * Sets the folder of the shortcuts of the games.
     */
    public void setShortcutDir(final String shortcutDir) {
        shortcutDirProperty.setValue(shortcutDir);
    }

    /**
     * Sets the former first drawing of the coloring game. Called by no code.
     */
    public void setColorsDefaultImage(final String colorsDefaultImage) {
        colorsDefaultImageProperty.setValue(colorsDefaultImage);
    }
}
