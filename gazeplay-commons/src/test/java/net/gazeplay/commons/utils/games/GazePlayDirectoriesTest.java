package net.gazeplay.commons.utils.games;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The default folder of the shortcuts of the games: the Desktop (maintainer's decision of 30/11/2026). The tests
 * replace the Desktop (gazeplay.desktop, set by build.gradle): they never write on the one of the user.
 */
class GazePlayDirectoriesTest {

    private String desktopBefore;

    @BeforeEach
    void keepTheDesktopOfTheTests() {
        desktopBefore = System.getProperty(GazePlayDirectories.DESKTOP_FOLDER_PROPERTY);
    }

    @AfterEach
    void restoreTheDesktopOfTheTests() {
        if (desktopBefore == null) {
            System.clearProperty(GazePlayDirectories.DESKTOP_FOLDER_PROPERTY);
        } else {
            System.setProperty(GazePlayDirectories.DESKTOP_FOLDER_PROPERTY, desktopBefore);
        }
    }

    @Test
    void shouldCreateTheShortcutsOnTheDesktop(@TempDir File desktop) {
        System.setProperty(GazePlayDirectories.DESKTOP_FOLDER_PROPERTY, desktop.getAbsolutePath());

        assertEquals(desktop, GazePlayDirectories.getShortcutDirectory());
    }

    @Test
    void shouldCreateTheShortcutsInTheGazePlayFolderWithoutDesktop(@TempDir File folder) {
        // Neither this Desktop nor the one of the home folder of the tests exists
        System.setProperty(GazePlayDirectories.DESKTOP_FOLDER_PROPERTY, new File(folder, "missing").getAbsolutePath());
        final File homeDesktop = new File(System.getProperty("user.home"), "Desktop");

        final File expected = homeDesktop.isDirectory() ? homeDesktop
            : new File(GazePlayDirectories.getGazePlayFolder(), "raccourcis");
        assertEquals(expected, GazePlayDirectories.getShortcutDirectory());
    }
}
