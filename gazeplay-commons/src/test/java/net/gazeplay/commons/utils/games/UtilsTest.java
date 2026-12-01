package net.gazeplay.commons.utils.games;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class UtilsTest {

    @Test
    void shouldGetInputStream() {
        assertNotNull(Utils.getInputStream("data/biboule/images/gazeplayClassicLogo.png"));
    }

    @Test
    void shouldConvertWindowsPath() {
        Map<String, String> answers = Map.of(
            "/this/is/already/a/path", "/this/is/already/a/path",
            "a\\windows\\path", "a/windows/path"
        );

        for (Map.Entry<String, String> entry : answers.entrySet()) {
            assertEquals(entry.getValue(), Utils.convertWindowsPath(entry.getKey()));
        }
    }

    @Test
    void shouldGetIsWindows() {
        assertEquals(
            System.getProperty("os.name").toLowerCase().contains("win"),
            Utils.isWindows()
        );
    }
}
