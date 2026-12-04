package net.gazeplay.commons.utils.multilinguism;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class I18NTest {

    private static final String FILESEPARATOR = File.separator;

    @Test
    void shouldLoadTranslationsFromResource() {
        final Map<I18N.Entry, String> translations = I18N.loadFromFile("data/multilinguism/translation.csv");
        assert translations.size() == 6;
    }

    @Test
    void shouldLoadTranslationsFromLocalFile() {
        final String file = System.getProperty("user.dir") +
            FILESEPARATOR + "src" +
            FILESEPARATOR + "test" +
            FILESEPARATOR + "resources" +
            FILESEPARATOR + "data" +
            FILESEPARATOR + "multilinguism" +
            FILESEPARATOR + "translation.csv";
        final Map<I18N.Entry, String> translations = I18N.loadFromFile(file);
        assert translations.size() == 6;
    }

    @Test
    void shouldThrowAnErrorWhenCantReadFromLocalFile() {
        final String file = System.getProperty("user.dir") +
            FILESEPARATOR + "src" +
            FILESEPARATOR + "test" +
            FILESEPARATOR + "resources" +
            FILESEPARATOR + "data" +
            FILESEPARATOR + "multilinguism" +
            FILESEPARATOR + "wrong.csv";
        assertThrows(RuntimeException.class, () -> {
            I18N.loadFromFile(file);
        });
    }

    @Test
    void shouldThrowErrorWhenCantReadFromFile() {
        assertThrows(RuntimeException.class, () -> {
            I18N.loadFromFile("some/path/to.csv");
        });
    }

    @Test
    void shouldGetTranslationForExistingKey() {
        final I18N translator = new I18N("data/multilinguism/translation.csv");
        assert translator.translate("item1", "eng").equals("English");
    }

    @Test
    void shouldThrowExceptionForNonExistingKey() {
        final I18N translator = new I18N("data/multilinguism/translation.csv");
        assert translator.translate("item9", "eng") == null;
    }

    /**
     * A line with more columns than the header used to throw an ArrayIndexOutOfBoundsException, which made the whole
     * game using the file crash (e.g. "Where is the shape?" in every language).
     */
    @Test
    void shouldIgnoreExtraColumnsOfAMalformedLine(@TempDir Path tempDir) throws IOException {
        final Path file = tempDir.resolve("malformed.csv");
        Files.writeString(file, ",eng,fra\nok,Yes,Oui\nshifted,One,Un,Extra\n", StandardCharsets.UTF_8);

        final I18N translator = new I18N(file.toString());

        assertEquals("Yes", translator.translate("ok", "eng"));
        assertEquals("Oui", translator.translate("ok", "fra"));
        assertEquals("One", translator.translate("shifted", "eng"));
        assertEquals("Un", translator.translate("shifted", "fra"));
    }

    /**
     * The instructions of GazePlayEmmanuel (4/12/2026): \n is a new line, \, a comma of the text; any other backslash
     * stays (a folder of Windows).
     */
    @Test
    void shouldReadNewLinesAndCommasWrittenWithABackslash(@TempDir Path tempDir) throws IOException {
        final Path file = tempDir.resolve("escapes.csv");
        Files.writeString(file, ",eng,fra\n"
            + "lines,First\\nSecond,Première\\, puis\\nseconde\n"
            + "folder,Documents\\GazePlay,Documents\\GazePlay\n", StandardCharsets.UTF_8);

        final I18N translator = new I18N(file.toString());

        assertEquals("First\nSecond", translator.translate("lines", "eng"));
        assertEquals("Première, puis\nseconde", translator.translate("lines", "fra"));
        assertEquals("Documents\\GazePlay", translator.translate("folder", "fra"));
    }
}
