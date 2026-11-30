package net.gazeplay;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Started from the shortcuts of the Windows installer, GazePlay Learning has no terminal, and neither have its games.
 */
class GazePlayLauncherTest {

    @Test
    void shouldRecognizeJavaw() {
        assertTrue(GazePlayLauncher.isJavaw("C:\\Program Files\\GazePlay Learning\\lib\\jre\\bin\\javaw.exe"));
        assertTrue(GazePlayLauncher.isJavaw("C:\\JRE\\BIN\\JAVAW.EXE"));
        assertFalse(GazePlayLauncher.isJavaw("C:\\Program Files\\GazePlay Learning\\lib\\jre\\bin\\java.exe"));
        assertFalse(GazePlayLauncher.isJavaw("/usr/lib/jvm/bin/java"));
    }

    /**
     * Started by ./gradlew run, JavaFX is a module: the JVM of a game gets the module path too, or it stops at once
     * (30/11/2026). In a distribution there is no module path: nothing more.
     */
    @Test
    void shouldGiveTheModulesOfJavaFxToTheGame() {
        assertEquals(List.of("--module-path", "fx.jar", "--add-modules", "javafx.controls,javafx.media"),
            GazePlayLauncher.modulePathOptions("fx.jar", List.of("javafx.controls", "javafx.media")));
        assertEquals(List.of(), GazePlayLauncher.modulePathOptions(null, List.of("javafx.controls")));
        assertEquals(List.of(), GazePlayLauncher.modulePathOptions("", List.of("javafx.controls")));
        assertEquals(List.of(), GazePlayLauncher.modulePathOptions("other.jar", List.of()));
    }

    @Test
    void shouldStartTheGameWithTheSameKindOfJava() {
        String bin = "jre" + File.separator + "bin" + File.separator;
        assertEquals(bin + "javaw", GazePlayLauncher.javaProgram("jre", true));
        assertEquals(bin + "java", GazePlayLauncher.javaProgram("jre", false));
    }
}
