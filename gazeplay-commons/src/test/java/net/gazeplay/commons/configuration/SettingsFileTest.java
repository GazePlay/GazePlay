package net.gazeplay.commons.configuration;

import net.gazeplay.commons.configuration.SettingsFile.InvalidFileException;
import net.gazeplay.commons.configuration.SettingsFile.InvalidFileException.Reason;
import net.gazeplay.commons.configuration.SettingsFile.Kind;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The settings of a profile saved in a file and imported in another one (users' feedback of 17/12/2026).
 */
class SettingsFileTest {

    @TempDir
    File folder;

    private Configuration marie;
    private Configuration paul;
    private File paulFile;
    private File saved;

    @BeforeEach
    void setup() {
        marie = configuration(new File(folder, "marie.properties"));
        paulFile = new File(folder, "paul.properties");
        paul = configuration(paulFile);
        saved = new File(folder, "saved.properties");
    }

    private static Configuration configuration(final File file) {
        return ConfigurationSource.createFromPropertiesResource(file);
    }

    private static Properties load(final File file) throws IOException {
        final Properties properties = new Properties();
        try (InputStream in = Files.newInputStream(file.toPath())) {
            properties.load(in);
        }
        return properties;
    }

    private void write(final Map<String, String> values) throws IOException {
        final Properties properties = new Properties();
        properties.putAll(values);
        try (OutputStream out = Files.newOutputStream(saved.toPath())) {
            properties.store(out, null);
        }
    }

    private Reason refused(final Kind kind) {
        return assertThrows(InvalidFileException.class, () -> SettingsFile.read(saved, kind)).getReason();
    }

    @Test
    void shouldGiveTheSettingsOfTheGamesToAnotherProfile() throws Exception {
        marie.setUserName("Marie");
        marie.setUserPicture("marie.png");
        marie.setMusicDir("C:\\Marie");
        marie.setShortcutDir("C:\\Marie");
        marie.setLanguage("eng");
        marie.setEyeTracker("tobii");
        marie.setFixationLength(700);
        marie.getElementSizeProperty().set(150);
        marie.getAnimationSpeedRatioProperty().set(0.5);
        marie.getFavoriteGamesProperty().get().addAll(List.of("Memory", "Ninja"));
        marie.getEvalWaitForSoundEndProperty().set(true);
        marie.getGameFullResultsEnabledProperty().set(true);
        marie.getEvalFullResultsEnabledProperty().set(false);
        paul.setUserName("Paul");
        paul.setUserPicture("paul.png");
        paul.setMusicDir("C:\\Paul");
        paul.setShortcutDir("C:\\Paul");
        // Marie has the default value, not in her GazePlay.properties: it must replace the one of Paul
        paul.getRingThicknessProperty().set(180);

        SettingsFile.save(marie, Kind.LEARNING, saved);
        final SettingsFile.Content content = SettingsFile.read(saved, Kind.LEARNING);
        assertEquals(List.of(), content.ignored());
        SettingsFile.apply(content, paul);

        // In memory, and in the file read again by the JVM of a game
        for (final Configuration config : List.of(paul, configuration(paulFile))) {
            assertEquals("eng", config.getLanguage());
            assertEquals("tobii", config.getEyeTracker());
            assertEquals(700, config.getFixationLength());
            assertEquals(150, config.getElementSize());
            assertEquals(0.5, config.getAnimationSpeedRatio());
            assertEquals(java.util.Set.of("Memory", "Ninja"), config.getFavoriteGamesProperty().get());
            assertEquals(Configuration.DEFAULT_VALUE_RING_THICKNESS, config.getRingThickness());
            // The person, the computer and the evaluations are kept
            assertEquals("Paul", config.getUserName());
            assertEquals("paul.png", config.getUserPicture());
            assertEquals("C:\\Paul", config.getMusicDir());
            assertEquals("C:\\Paul", config.getShortcutDir());
            assertFalse(config.isEvalWaitForSoundEnd());
            assertTrue(config.isEvalFullResultsEnabled());
            assertTrue(config.isGameFullResultsEnabled());
        }
        final Properties file = load(saved);
        for (final String key : List.of("USER_NAME", "USER_PICTURE", "MUSIC_DIR", "SHORTCUT_DIR",
            "EVAL_WAIT_FOR_SOUND_END")) {
            assertFalse(file.containsKey(key), key);
        }
        // The keys of the saved file do not enter the profile
        assertFalse(load(paulFile).containsKey(SettingsFile.KIND_KEY));
    }

    @Test
    void shouldGiveTheSettingsOfTheEvaluationsWithTheSharedOnes() throws Exception {
        marie.setFixationLength(700);
        marie.getVideoRecordingEnabledProperty().set(true);
        marie.getEvalOptionsProperty().set(EvalOptions.Autonomie_Total.name());
        marie.getDelayBeforeSelectionTimeProperty().set(300);
        marie.getElementSizeProperty().set(150);

        SettingsFile.save(marie, Kind.EVAL, saved);
        SettingsFile.apply(SettingsFile.read(saved, Kind.EVAL), paul);

        assertEquals(700, paul.getFixationLength());
        assertTrue(paul.isVideoRecordingEnabled());
        assertEquals(EvalOptions.Autonomie_Total, paul.getEvalOptions());
        assertEquals(300, paul.getDelayBeforeSelectionTime());
        assertEquals(Configuration.DEFAULT_VALUE_ELEMENT_SIZE, paul.getElementSize());
    }

    /**
     * Every default value is accepted back: none is refused by the checks of the import.
     */
    @ParameterizedTest
    @EnumSource(Kind.class)
    void shouldReadBackTheDefaultSettings(final Kind kind) throws Exception {
        SettingsFile.save(marie, kind, saved);
        final SettingsFile.Content content = SettingsFile.read(saved, kind);
        assertEquals(List.of(), content.ignored());
        // All the keys but the kind and the version
        assertEquals(load(saved).size() - 2, content.values().size());
    }

    @Test
    void shouldRefuseTheFileOfTheOtherMode() throws Exception {
        SettingsFile.save(marie, Kind.EVAL, saved);
        assertEquals(Reason.OTHER_KIND, refused(Kind.LEARNING));
        SettingsFile.save(marie, Kind.LEARNING, saved);
        assertEquals(Reason.OTHER_KIND, refused(Kind.EVAL));
    }

    @Test
    void shouldRefuseWhatIsNotAFileOfSettings() throws Exception {
        Files.writeString(saved.toPath(), "");
        assertEquals(Reason.NOT_SETTINGS, refused(Kind.LEARNING));
        Files.writeString(saved.toPath(), "a wrong escape \\uZZZZ", StandardCharsets.ISO_8859_1);
        assertEquals(Reason.NOT_SETTINGS, refused(Kind.LEARNING));
        Files.write(saved.toPath(), new byte[2 * 1024 * 1024]);
        assertEquals(Reason.NOT_SETTINGS, refused(Kind.LEARNING));
        write(Map.of("FIXATION_LENGTH", "700"));
        assertEquals(Reason.NOT_SETTINGS, refused(Kind.LEARNING));
    }

    @Test
    void shouldRefuseTheFileOfALaterVersion() throws Exception {
        write(Map.of(SettingsFile.KIND_KEY, "LEARNING", SettingsFile.VERSION_KEY, "2"));
        assertEquals(Reason.NEWER_VERSION, refused(Kind.LEARNING));
    }

    /**
     * Read later without any check, these values would stop the menus or the games.
     */
    @ParameterizedTest
    @CsvSource({"FIXATION_LENGTH,abc", "FIXATION_LENGTH,-1", "FIXATION_LENGTH,10001", "MUSIC_VOLUME,NaN",
        "MUSIC_VOLUME,1.5", "HEATMAP_COLORS,blue", "HEATMAP_COLORS,'red,nothing'", "EYE_TRACKER,eyetribe",
        "CSS_FILE,other.css", "VOICE,x", "REWARD_SOUND_ENABLED,yes", "PROGRESS_BAR_COLOR,nothing"})
    void shouldKeepTheSettingOfAWrongValue(final String key, final String value) throws Exception {
        write(Map.of(SettingsFile.KIND_KEY, "LEARNING", SettingsFile.VERSION_KEY, "1", key, value,
            "ELEMENT_SIZE", "150", "USER_NAME", "Marie"));
        paul.setUserName("Paul");

        final SettingsFile.Content content = SettingsFile.read(saved, Kind.LEARNING);
        assertEquals(List.of(key), content.ignored());
        SettingsFile.apply(content, paul);

        assertEquals(150, paul.getElementSize());
        assertEquals("Paul", paul.getUserName());
        assertFalse(load(paulFile).containsKey(key));
    }

    @Test
    void shouldKeepAllTheSettingsWhenTheProfileCannotBeWritten() throws Exception {
        marie.setFixationLength(700);
        SettingsFile.save(marie, Kind.LEARNING, saved);
        final Configuration unwritable = configuration(new File(folder, "missing/GazePlay.properties"));

        final SettingsFile.Content content = SettingsFile.read(saved, Kind.LEARNING);
        assertThrows(IOException.class, () -> SettingsFile.apply(content, unwritable));

        assertEquals(Configuration.DEFAULT_VALUE_FIXATION_LENGTH, unwritable.getFixationLength());
    }

    @Test
    void shouldNameTheFileAfterTheProfile() {
        assertEquals("GazePlayLearning-Marie.properties", Kind.LEARNING.fileName("Marie"));
        assertEquals("GazePlayEval-Zoé _ 1_2_.properties", Kind.EVAL.fileName("Zoé : 1/2?"));
    }
}
