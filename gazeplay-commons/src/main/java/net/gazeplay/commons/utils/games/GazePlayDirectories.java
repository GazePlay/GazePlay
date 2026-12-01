package net.gazeplay.commons.utils.games;

import javax.swing.filechooser.FileSystemView;
import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/**
 * Locations of the files of GazePlayEmmanuel: its folder (Documents\GazePlay_Emmanuel) and its subfolders, for the
 * default profile, the only one since 1/12/2026 (the methods of the other profiles, profiles/&lt;user&gt;/..., are
 * kept but unused).
 */
public class GazePlayDirectories {

    /**
     * System property giving the GazePlay folder. Set by the launcher once the folder is found (read by the logging
     * configuration, given to the JVM of each game), and by the tests and the CI, so that they never use the folder
     * of the user: no folder is then looked for, nor moved.
     */
    public static final String GAZEPLAY_FOLDER_PROPERTY = "gazeplay.folder";

    /**
     * Name of the folder of GazePlayEmmanuel in Documents (decision of the maintainer of 1/12/2026): apart from the
     * folder of GazePlay Learning (GazePlay_Learning), so that both can be installed on the same computer without
     * sharing their settings nor their results.
     */
    public static final String DOCUMENTS_FOLDER_NAME = "GazePlay_Emmanuel";

    /**
     * System property replacing the Documents folder, for the tests: the one of Windows does not depend on user.home.
     */
    public static final String DOCUMENTS_FOLDER_PROPERTY = "gazeplay.documents";

    private static final Object LOCK = new Object();

    private static File resolvedGazePlayFolder;

    /**
     * @return the folder of GazePlayEmmanuel: GazePlay_Emmanuel in the Documents folder of the user, in the home
     *   directory if there is no Documents folder. Nothing is ever moved into it: the former ~/GazePlay belongs to
     *   GazePlay and GazePlay Learning (the move of GazePlay Learning, GazePlayFolderMigration, removed on 1/12/2026)
     */
    public static File getGazePlayFolder() {
        final String folder = System.getProperty(GAZEPLAY_FOLDER_PROPERTY);
        if (folder != null && !folder.isBlank()) {
            return new File(folder);
        }
        synchronized (LOCK) {
            if (resolvedGazePlayFolder == null) {
                final File documents = getDocumentsGazePlayFolder();
                resolvedGazePlayFolder = documents != null ? documents
                    : new File(System.getProperty("user.home"), DOCUMENTS_FOLDER_NAME);
            }
            return resolvedGazePlayFolder;
        }
    }

    /**
     * Finds the folder of GazePlayEmmanuel and gives it to the logging configuration and to the JVMs of the games
     * ({@link #GAZEPLAY_FOLDER_PROPERTY}). To be called before anything is logged: the log file is in that folder.
     *
     * @return what was done to find the folder, to be logged (nothing since the move was removed)
     */
    public static List<String> initGazePlayFolder() {
        final File folder = getGazePlayFolder();
        synchronized (LOCK) {
            System.setProperty(GAZEPLAY_FOLDER_PROPERTY, folder.getAbsolutePath());
            return List.of();
        }
    }

    /**
     * @return the GazePlay folder in the Documents folder of the user, or null if there is none
     */
    static File getDocumentsGazePlayFolder() {
        final File documents = getDocumentsFolder();
        return documents == null ? null : new File(documents, DOCUMENTS_FOLDER_NAME);
    }

    /**
     * @return the Documents folder of the user (the one known to Windows, also when it is moved, else ~/Documents),
     *   or null if there is none
     */
    static File getDocumentsFolder() {
        File documents = null;
        final String documentsForTests = System.getProperty(DOCUMENTS_FOLDER_PROPERTY);
        if (documentsForTests != null && !documentsForTests.isBlank()) {
            documents = new File(documentsForTests);
        } else if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
            // The Documents folder known to Windows ("Mes documents"), also when it is moved, e.g. by OneDrive
            try {
                documents = FileSystemView.getFileSystemView().getDefaultDirectory();
            } catch (RuntimeException e) {
                documents = null;
            }
        }
        if (documents == null || !documents.isDirectory()) {
            documents = new File(System.getProperty("user.home"), "Documents");
        }
        return documents.isDirectory() ? documents : null;
    }

    /**
     * System property replacing the Desktop folder, for the tests: the one of Windows does not depend on user.home.
     */
    public static final String DESKTOP_FOLDER_PROPERTY = "gazeplay.desktop";

    /**
     * @return the default folder of the shortcuts of the games created from the settings: the Desktop of the user
     * (maintainer's decision of 30/11/2026; it was the folder "raccourcis" of the GazePlay folder, and before
     * 3/11/2026 the "files" folder), the "raccourcis" folder if there is no Desktop
     */
    public static File getShortcutDirectory() {
        final File desktop = getDesktopFolder();
        return desktop != null ? desktop : new File(getGazePlayFolder(), "raccourcis");
    }

    /**
     * @return the Desktop of the user (the one known to Windows, also when it is moved, e.g. by OneDrive, else
     *   ~/Desktop), or null if there is none
     */
    public static File getDesktopFolder() {
        File desktop = null;
        final String desktopForTests = System.getProperty(DESKTOP_FOLDER_PROPERTY);
        if (desktopForTests != null && !desktopForTests.isBlank()) {
            desktop = new File(desktopForTests);
        } else if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")) {
            // Under Windows, the "home directory" of FileSystemView is the Desktop of the shell
            try {
                desktop = FileSystemView.getFileSystemView().getHomeDirectory();
            } catch (RuntimeException e) {
                desktop = null;
            }
        }
        if (desktop == null || !desktop.isDirectory()) {
            desktop = new File(System.getProperty("user.home"), "Desktop");
        }
        return desktop.isDirectory() ? desktop : null;
    }

    /**
     * @return the folder of the user profiles
     */
    public static File getProfilesDirectory() {
        return new File(getGazePlayFolder(), "profiles");
    }

    /**
     * @return the folder of a user profile (its settings, statistics...)
     */
    public static File getUserProfileDirectory(String user) {
        return new File(getProfilesDirectory(), user);
    }

    /**
     * @return the folder of the results of the sessions of the games of GazePlayEmmanuel (1/12/2026): "resultats" in its
     *   folder, a folder per day in it, then one per session (see {@code net.gazeplay.games.session.SessionFolders})
     */
    public static File getResultsFolder() {
        return new File(getGazePlayFolder(), "resultats");
    }

    /**
     * @return statistics directory for GazePlay : in the default directory of GazePlay, in a folder called statistics
     */

    public static File getStatsFolder() {
        return new File(getGazePlayFolder(), "statistics");
    }

    /**
     * @return data directory for GazePlay : in the default directory of GazePlay, in a folder called data
     */
    public static File getDataFolder() {
        return new File(getGazePlayFolder(), "data");
    }

    /**
     * @return the statistics folder of a user, or of the default profile when {@code user} is empty
     */
    public static File getUserStatsFolder(String user) {
        if (!user.equals("")) {
            return new File(getUserProfileDirectory(user), "statistics");
        } else {
            return getStatsFolder();
        }
    }

    /**
     * @return the data folder of a user, or of the default profile when {@code user} is empty
     */
    public static File getUserDataFolder(String user) {
        if (!user.equals("")) {
            return new File(getUserProfileDirectory(user), "data");
        } else {
            return getDataFolder();
        }
    }

}
