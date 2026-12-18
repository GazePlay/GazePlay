package net.gazeplay.commons.configuration;

import javafx.scene.paint.Color;
import lombok.Getter;
import net.gazeplay.commons.gaze.EyeTracker;
import net.gazeplay.commons.themes.BuiltInUiTheme;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * The settings of a profile saved in a file, to be imported in another profile or on another computer (users' feedback
 * of 17/12/2026): one file for the games (GazePlayLearning-&lt;profile&gt;.properties) and one for the evaluations
 * (GazePlayEval-&lt;profile&gt;.properties). The settings used by both modes are in both files, so that each one is
 * enough by itself.
 * <p>
 * Same format and same keys as GazePlay.properties, with {@link #KIND_KEY} and {@link #VERSION_KEY}. What belongs to the
 * person or to the computer is never saved nor imported: the name and the picture of the profile, the folders.
 */
public final class SettingsFile {

    static final String KIND_KEY = "SETTINGS_FILE_KIND";
    static final String VERSION_KEY = "SETTINGS_FILE_VERSION";
    static final int VERSION = 1;

    /**
     * A file of settings takes a few kilobytes: a larger one is not read.
     */
    private static final long MAX_SIZE = 1024 * 1024L;

    private SettingsFile() {
    }

    /**
     * The mode whose settings are in a file. The names are written in the files: they must not change.
     */
    public enum Kind {
        LEARNING("GazePlayLearning"), EVAL("GazePlayEval");

        private final String filePrefix;

        Kind(final String filePrefix) {
            this.filePrefix = filePrefix;
        }

        /**
         * @return the name offered for the file of a profile, without the characters that Windows refuses
         */
        public String fileName(final String profileName) {
            return filePrefix + "-" + profileName.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").strip() + ".properties";
        }
    }

    /**
     * The files a setting is in.
     */
    private enum Scope {
        BOTH, LEARNING, EVAL;

        boolean includes(final Kind kind) {
            return this == BOTH || name().equals(kind.name());
        }
    }

    /**
     * A setting: its key, its current value, and the values accepted from a file (a wrong one would stop the menus or
     * the games: the numbers are read without any check at each access). The limits are those of the settings page.
     */
    private record Setting(String key, Scope scope, Function<Configuration, Object> current, Predicate<String> valid) {
    }

    private static final List<Setting> SETTINGS = List.of(
        new Setting("LANGUAGE", Scope.BOTH, Configuration::getLanguage,
            oneOf(Configuration.LANGUAGE_FRENCH, Configuration.LANGUAGE_ENGLISH)),
        new Setting("COUNTRY", Scope.BOTH, Configuration::getCountry, oneOf("FR", "GB")),
        new Setting("EYE_TRACKER", Scope.BOTH, Configuration::getEyeTracker,
            oneOf(Arrays.stream(EyeTracker.values()).map(Enum::name).toArray())),
        new Setting("FIXATION_LENGTH", Scope.BOTH, Configuration::getFixationLength, integer(0, 10_000)),
        new Setting("EFFECTS_VOLUME", Scope.BOTH, Configuration::getEffectsVolume, decimal(0, 1)),
        new Setting("CSS_FILE", Scope.BOTH, Configuration::getCssFile,
            value -> BuiltInUiTheme.findFromConfigPropertyValue(value).isPresent()),
        new Setting("DARK_THEME_ENABLED", Scope.BOTH, Configuration::isDarkThemeEnabled, bool()),
        new Setting("HEATMAP_DISABLED", Scope.BOTH, Configuration::isHeatMapDisabled, bool()),
        new Setting("HEATMAP_OPACITY", Scope.BOTH, Configuration::getHeatMapOpacity, decimal(0, 1)),
        new Setting("HEATMAP_COLORS", Scope.BOTH, config -> config.getHeatMapColorsProperty().get(),
            SettingsFile::areColors),
        // Chosen in the settings of the games, but the evaluations are filmed too
        new Setting("VIDEO_RECORDING_ENABLED", Scope.BOTH, Configuration::isVideoRecordingEnabled, bool()),

        new Setting("VOICE", Scope.LEARNING, Configuration::getVoice,
            oneOf(Configuration.VOICE_FEMALE, Configuration.VOICE_MALE)),
        new Setting("QUESTION_LENGTH", Scope.LEARNING, Configuration::getQuestionLength, integer(500, 20_000)),
        new Setting("GAME_START_DELAY", Scope.LEARNING, Configuration::getGameStartDelay, integer(0, 5_000)),
        new Setting("QUESTION_REASKED_ON_FAIL", Scope.LEARNING, Configuration::isQuestionReaskedOnFail, bool()),
        new Setting("REWARD_SOUND_ENABLED", Scope.LEARNING, Configuration::isRewardSoundEnabled, bool()),
        new Setting("COLORING_PRINT_ENABLED", Scope.LEARNING, Configuration::isColoringPrintEnabled, bool()),
        new Setting("COLORING_SAVE_ENABLED", Scope.LEARNING, Configuration::isColoringSaveEnabled, bool()),
        new Setting("MUSIC_VOLUME", Scope.LEARNING, Configuration::getMusicVolume, decimal(0, 1)),
        new Setting("ANIMATION_SPEED_RATIO", Scope.LEARNING, Configuration::getAnimationSpeedRatio, decimal(0.1, 2)),
        new Setting("ELEMENT_SIZE", Scope.LEARNING, Configuration::getElementSize, integer(5, 200)),
        new Setting("MOVING_FIXATION_KEPT", Scope.LEARNING, Configuration::isMovingFixationKept, bool()),
        new Setting("RING_THICKNESS", Scope.LEARNING, Configuration::getRingThickness,
            integer(Configuration.MIN_RING_THICKNESS, Configuration.MAX_RING_THICKNESS)),
        new Setting("PROGRESS_BAR_COLOR", Scope.LEARNING, Configuration::getProgressBarColor,
            value -> Configuration.RING_COLOR_ACCENT.equals(value) || isColor(value)),
        new Setting("GAME_DARK_THEME_ENABLED", Scope.LEARNING, Configuration::isGameDarkThemeEnabled, bool()),
        new Setting("DARK_BUTTONS_ENABLED", Scope.LEARNING, Configuration::isDarkButtonsEnabled, bool()),
        new Setting("MENU_BUTTONS_ORIENTATION", Scope.LEARNING, Configuration::getMenuButtonsOrientation,
            oneOf("HORIZONTAL", "VERTICAL")),
        new Setting("BACKGROUND_ENABLED", Scope.LEARNING, Configuration::isBackgroundEnabled, bool()),
        new Setting("AREA_OF_INTEREST_DISABLED", Scope.LEARNING, Configuration::isAreaOfInterestDisabled, bool()),
        new Setting("FIXATION_SEQUENCE_DISABLED", Scope.LEARNING, Configuration::isFixationSequenceDisabled, bool()),
        new Setting("GAME_FULL_RESULTS_ENABLED", Scope.LEARNING, Configuration::isGameFullResultsEnabled, bool()),
        new Setting("FAVORITE_GAMES", Scope.LEARNING,
            config -> String.join(",", config.getFavoriteGamesProperty().get()), value -> true),
        new Setting("HIDDEN_CATEGORIES", Scope.LEARNING,
            config -> String.join(",", config.getHiddenCategoriesProperty().get()), value -> true),

        new Setting("EVAL_OPTIONS", Scope.EVAL, config -> config.getEvalOptions().name(),
            oneOf(Arrays.stream(EvalOptions.values()).map(Enum::name).toArray())),
        new Setting("DELAY_BEFORE_SELECTION_TIME", Scope.EVAL, Configuration::getDelayBeforeSelectionTime,
            integer(0, 5_000)),
        new Setting("EVAL_SOUND_BLOCKS_SELECTION", Scope.EVAL, Configuration::isEvalSoundBlocksSelection, bool()),
        new Setting("EVAL_WAIT_FOR_SOUND_END", Scope.EVAL, Configuration::isEvalWaitForSoundEnd, bool()),
        new Setting("EVAL_WAIT_FOR_VIDEO_END", Scope.EVAL, Configuration::isEvalWaitForVideoEnd, bool()),
        new Setting("EVAL_FULL_RESULTS_ENABLED", Scope.EVAL, Configuration::isEvalFullResultsEnabled, bool()),
        new Setting("EVAL_DARK_THEME_ENABLED", Scope.EVAL, Configuration::isEvalDarkThemeEnabled, bool()),
        new Setting("EVAL_DARK_BUTTONS_ENABLED", Scope.EVAL, Configuration::isEvalDarkButtonsEnabled, bool())
    );

    /**
     * The settings read in a file, not applied yet.
     *
     * @param values  the settings to apply, by key
     * @param ignored the keys whose value cannot be used: the profile keeps its own
     */
    public record Content(Map<String, String> values, List<String> ignored) {
    }

    /**
     * A file that cannot be imported; nothing was changed.
     */
    @Getter
    public static final class InvalidFileException extends Exception {

        /**
         * Why a file is refused: not a file of settings, the file of the other mode, or the file of a later version.
         */
        public enum Reason { NOT_SETTINGS, OTHER_KIND, NEWER_VERSION }

        private final Reason reason;

        InvalidFileException(final Reason reason, final File file) {
            super(reason + ": " + file);
            this.reason = reason;
        }
    }

    /**
     * Writes the settings of a mode, the default values included: importing the file gives the same settings whatever
     * those of the other profile.
     */
    public static void save(final Configuration config, final Kind kind, final File file) throws IOException {
        final Properties properties = new Properties();
        properties.setProperty(KIND_KEY, kind.name());
        properties.setProperty(VERSION_KEY, String.valueOf(VERSION));
        for (final Setting setting : SETTINGS) {
            if (setting.scope().includes(kind)) {
                properties.setProperty(setting.key(), String.valueOf(setting.current().apply(config)));
            }
        }
        final ByteArrayOutputStream content = new ByteArrayOutputStream();
        properties.store(content, "Settings saved by GazePlay Learning");
        Files.write(file.toPath(), content.toByteArray());
    }

    /**
     * Reads and checks a file, without changing any setting.
     */
    public static Content read(final File file, final Kind kind) throws IOException, InvalidFileException {
        if (Files.size(file.toPath()) > MAX_SIZE) {
            throw new InvalidFileException(InvalidFileException.Reason.NOT_SETTINGS, file);
        }
        final Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(file.toPath())) {
            properties.load(in);
        } catch (final IllegalArgumentException e) {
            // A wrong unicode escape: a damaged file, or another kind of file
            throw new InvalidFileException(InvalidFileException.Reason.NOT_SETTINGS, file);
        }
        final String fileKind = properties.getProperty(KIND_KEY, "").strip();
        final String version = properties.getProperty(VERSION_KEY, "").strip();
        if (Arrays.stream(Kind.values()).noneMatch(known -> known.name().equals(fileKind))
            || !integer(1, Integer.MAX_VALUE).test(version)) {
            throw new InvalidFileException(InvalidFileException.Reason.NOT_SETTINGS, file);
        }
        if (!kind.name().equals(fileKind)) {
            throw new InvalidFileException(InvalidFileException.Reason.OTHER_KIND, file);
        }
        if (Integer.parseInt(version) > VERSION) {
            throw new InvalidFileException(InvalidFileException.Reason.NEWER_VERSION, file);
        }
        final Map<String, String> values = new LinkedHashMap<>();
        final List<String> ignored = new ArrayList<>();
        for (final Setting setting : SETTINGS) {
            final String value = properties.getProperty(setting.key());
            if (value == null || !setting.scope().includes(kind)) {
                continue;
            }
            if (setting.valid().test(value.strip())) {
                values.put(setting.key(), value.strip());
            } else {
                ignored.add(setting.key());
            }
        }
        return new Content(values, ignored);
    }

    /**
     * Replaces the settings of a profile by those read in a file, and writes its GazePlay.properties once. The other
     * settings of the profile are kept. If the file cannot be written, the profile keeps all its settings.
     */
    public static void apply(final Content content, final Configuration config) throws IOException {
        config.replaceSettings(content.values());
    }

    private static Predicate<String> oneOf(final Object... values) {
        return value -> Arrays.asList(values).contains(value);
    }

    private static Predicate<String> bool() {
        return oneOf("true", "false");
    }

    private static Predicate<String> integer(final int min, final int max) {
        return value -> {
            try {
                final int number = Integer.parseInt(value);
                return number >= min && number <= max;
            } catch (final NumberFormatException e) {
                return false;
            }
        };
    }

    private static Predicate<String> decimal(final double min, final double max) {
        return value -> {
            try {
                final double number = Double.parseDouble(value);
                return number >= min && number <= max;
            } catch (final NumberFormatException e) {
                return false;
            }
        };
    }

    private static boolean isColor(final String value) {
        try {
            Color.web(value);
            return true;
        } catch (final IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * @return whether a text is the colors of a heatmap: at least two, separated by commas
     */
    private static boolean areColors(final String value) {
        final String[] colors = value.split(",");
        return colors.length >= 2 && Arrays.stream(colors).allMatch(SettingsFile::isColor);
    }
}
