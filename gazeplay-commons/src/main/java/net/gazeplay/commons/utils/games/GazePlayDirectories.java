package net.gazeplay.commons.utils.games;

import javax.swing.filechooser.FileSystemView;
import java.io.File;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/**
 * Locations of the files of GazePlay: the GazePlay folder (Documents\GazePlay_Learning) and its subfolders, for the
 * default profile and for each user profile (profiles/&lt;user&gt;/...).
 */
public class GazePlayDirectories {

    /**
     * System property giving the GazePlay folder. Set by the launcher once the folder is found (read by the logging
     * configuration, given to the JVM of each game), and by the tests and the CI, so that they never use the folder
     * of the user: no folder is then looked for, nor moved.
     */
    public static final String GAZEPLAY_FOLDER_PROPERTY = "gazeplay.folder";

    /**
     * Name of the GazePlay folder in Documents (decision of the maintainer). Different from "Gazeplay", the folder of
     * Documents where old versions wrote their edition file, which is left as it is.
     */
    public static final String DOCUMENTS_FOLDER_NAME = "GazePlay_Learning";

    /**
     * System property replacing the Documents folder, for the tests (move of the GazePlay folder, results of GazePlay
     * Eval): the one of Windows does not depend on user.home.
     */
    public static final String DOCUMENTS_FOLDER_PROPERTY = "gazeplay.documents";

    private static final Object LOCK = new Object();

    private static File resolvedGazePlayFolder;

    private static List<String> resolutionMessages = List.of();

    /**
     * @return Directory for GazePlay: a folder called GazePlay_Learning in the Documents folder of the user. It used to
     *   be ~/GazePlay: a folder found there is moved at the first call (see {@link GazePlayFolderMigration})
     */
    public static File getGazePlayFolder() {
        final String folder = System.getProperty(GAZEPLAY_FOLDER_PROPERTY);
        if (folder != null && !folder.isBlank()) {
            return new File(folder);
        }
        synchronized (LOCK) {
            if (resolvedGazePlayFolder == null) {
                final GazePlayFolderMigration.Result result =
                    GazePlayFolderMigration.resolve(getLegacyGazePlayFolder(), getDocumentsGazePlayFolder());
                resolvedGazePlayFolder = result.folder();
                resolutionMessages = List.copyOf(result.messages());
            }
            return resolvedGazePlayFolder;
        }
    }

    /**
     * Finds the GazePlay folder, moving it from its former location if needed, and gives it to the logging
     * configuration and to the JVMs of the games ({@link #GAZEPLAY_FOLDER_PROPERTY}). To be called before anything is
     * logged: the log file is in that folder.
     *
     * @return what was done to find the folder, to be logged
     */
    public static List<String> initGazePlayFolder() {
        final File folder = getGazePlayFolder();
        synchronized (LOCK) {
            System.setProperty(GAZEPLAY_FOLDER_PROPERTY, folder.getAbsolutePath());
            return resolutionMessages;
        }
    }

    /**
     * @return the former location of the GazePlay folder, in the home directory
     */
    public static File getLegacyGazePlayFolder() {
        return new File(System.getProperty("user.home"), "GazePlay");
    }

    /**
     * @return the GazePlay folder in the Documents folder of the user, or null if there is none
     */
    static File getDocumentsGazePlayFolder() {
        final File documents = getDocumentsFolder();
        return documents == null ? null : new File(documents, DOCUMENTS_FOLDER_NAME);
    }

    /**
     * @return the folder of the results of the evaluations of GazePlay Eval: GazePlayLearning_Eval in the Documents
     *   folder of the user (decision of the maintainer), in the home directory if there is no Documents folder
     */
    public static File getEvaluationResultsFolder() {
        final File documents = getDocumentsFolder();
        return new File(documents == null ? new File(System.getProperty("user.home")) : documents,
            EVALUATION_RESULTS_FOLDER_NAME);
    }

    /**
     * Name of the folder of the results of the evaluations, in Documents.
     */
    public static final String EVALUATION_RESULTS_FOLDER_NAME = "GazePlayLearning_Eval";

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
     * Rewrites the paths of settings that were in the former location of the GazePlay folder, now moved.
     */
    public static void relocateMovedPaths(final Properties properties) {
        GazePlayFolderMigration.relocatePaths(properties, getLegacyGazePlayFolder(), getGazePlayFolder());
    }

    /**
     * Name of the folder of the images of the user, in the GazePlay folder.
     */
    public static final String IMAGES_FOLDER = "images";

    /**
     * Name of the folder of the drawings to color of the user (Coloring), in the GazePlay folder.
     */
    public static final String COLORING_FOLDER = "coloriages";

    /**
     * @return the folder of the images of the user, one for all the games and all the profiles, as the evaluations
     * (maintainer's decision of 3/11/2026: the user gives an image once for all the games; it replaces the "files"
     * folder of each profile, with its subfolders by game or by kind, e.g. images/portraits); created if missing
     */
    public static File getImagesDirectory() {
        return createdFolder(new File(getGazePlayFolder(), IMAGES_FOLDER));
    }

    /**
     * @return the folder of the drawings to color of the user (black outlines on white, cut into zones: not the
     * photos of the images folder; maintainer's decision of 3/11/2026); created if missing
     */
    public static File getColoringDirectory() {
        return createdFolder(new File(getGazePlayFolder(), COLORING_FOLDER));
    }

    /**
     * Name of the folder of the drawings made in "Gribouille" and kept by the user, in the GazePlay folder.
     */
    public static final String DRAWINGS_FOLDER = "dessins";

    /**
     * @return the folder of the drawings kept in "Gribouille" (maintainer's decision of 12/11/2026), next to the images
     * of the user; created if missing
     */
    public static File getDrawingsDirectory() {
        return createdFolder(new File(getGazePlayFolder(), DRAWINGS_FOLDER));
    }

    /**
     * @return the folder of the games made by the user for "Where is it?" (25/11/2026), shared by all the profiles as
     * the evaluations
     */
    public static File getWhereIsItFolder() {
        return new File(getGazePlayFolder(), "ou-est-ce");
    }

    /**
     * Creates a folder if missing (no log: this class is used by the launcher before the logs are set up; a folder
     * that cannot be created shows as empty).
     */
    private static File createdFolder(final File folder) {
        if (!folder.isDirectory()) {
            folder.mkdirs();
        }
        return folder;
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
     * @return statistics directory for GazePlay : in the default directory of GazePlay, in a folder called statistics
     */

    public static File getStatsFolder() {
        return new File(getGazePlayFolder(), "statistics");
    }

    /**
     * @return the folder of the evaluations imported from the GazePlay Eval website, shared by all the profiles
     */
    public static File getEvaluationsFolder() {
        return new File(getGazePlayFolder(), "evaluations");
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
