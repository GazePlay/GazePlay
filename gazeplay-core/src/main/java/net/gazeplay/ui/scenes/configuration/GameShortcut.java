package net.gazeplay.ui.scenes.configuration;

import mslinks.ShellLink;
import net.gazeplay.GazePlayLauncher;
import net.gazeplay.commons.gamevariants.IGameVariant;
import net.gazeplay.commons.utils.games.GazePlayDirectories;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Windows shortcut that starts a game (and a variant) directly, created from the settings. It starts javaw, without a
 * terminal, like the shortcuts of the installer; it used to start a launch script, whose name had changed.
 */
public final class GameShortcut {

    private GameShortcut() {
    }

    /**
     * @param user the profile, empty for the default one
     * @return the shortcut created in the folder, which is created if missing
     */
    public static File create(File folder, String label, String user, String game, IGameVariant variant)
        throws IOException {
        Files.createDirectories(folder.toPath());
        File code = codeLocation();
        File bin = new File(code.getParentFile().getParentFile(), "bin");

        ShellLink link = ShellLink.createLink(
                System.getProperty("java.home") + File.separator + "bin" + File.separator + "javaw.exe")
            .setCMDArgs(arguments(classpath(code, System.getProperty("java.class.path")),
                jvmOptions(code), user, game, variant));
        link.setWorkingDir(bin.isDirectory() ? bin.getAbsolutePath() : new File("").getAbsolutePath());
        File icon = icon(bin);
        if (icon != null) {
            link.setIconLocation(icon.getAbsolutePath());
            link.getHeader().setIconIndex(0);
        }

        File shortcut = new File(folder, fileName(label));
        link.saveTo(shortcut.getAbsolutePath());
        return shortcut;
    }

    /**
     * Name of the loading screen of Java, in the folder lib of a distribution (gazeplay-dist/src/main/splash).
     */
    static final String SPLASH_NAME = "splash.png";

    /**
     * @return the options of the JVM of the shortcut: those of the JVM of a game, after the loading screen shown by Java
     *   while GazePlay starts (point A11 of 30/11/2026), when the distribution has it next to the jar of GazePlay
     */
    static List<String> jvmOptions(File code) {
        final List<String> options = new ArrayList<>();
        final File splash = new File(code.getParentFile(), SPLASH_NAME);
        if (splash.isFile()) {
            options.add("-splash:" + quoted(splash.getAbsolutePath()));
        }
        options.addAll(GazePlayLauncher.jvmOptions());
        return options;
    }

    /**
     * @return the name of the shortcut of a game, "GazePlay - " then the name of the game (maintainer's request of
     *   30/11/2026: the shortcuts of GazePlay are found together on the Desktop)
     */
    public static String label(String gameName) {
        return "GazePlay - " + gameName;
    }

    /**
     * @return the icon of the shortcut: the one of the installation (bin), else a copy of the icon of the application
     *   in the GazePlay folder (the distribution in .zip has no icon file; a shortcut had no icon), null if it
     *   cannot be written
     */
    static File icon(File bin) {
        final File installed = new File(bin, ICON_NAME);
        if (installed.isFile()) {
            return installed;
        }
        final File copy = new File(GazePlayDirectories.getGazePlayFolder(), ICON_NAME);
        try (InputStream resource = GameShortcut.class.getClassLoader()
            .getResourceAsStream("data/common/images/" + ICON_NAME)) {
            if (resource == null) {
                return null;
            }
            Files.createDirectories(copy.getParentFile().toPath());
            Files.copy(resource, copy.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return copy;
        } catch (IOException e) {
            // The shortcut is created without icon
            return copy.isFile() ? copy : null;
        }
    }

    private static final String ICON_NAME = "gazeplayicon.ico";

    /**
     * @return the jar of GazePlay in a distribution, the folder of the classes when running from the sources
     */
    private static File codeLocation() throws IOException {
        try {
            return new File(GazePlayLauncher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        } catch (URISyntaxException e) {
            throw new IOException("Cannot find the location of GazePlay", e);
        }
    }

    /**
     * @return the classpath of the shortcut: all the jars of the folder of GazePlay. The class path of this JVM is the
     *   list of these jars in full, too long for a shortcut; it is only used when running from the sources
     */
    static String classpath(File code, String currentClasspath) {
        return code.getName().endsWith(".jar") ? new File(code.getParentFile(), "*").getPath() : currentClasspath;
    }

    /**
     * @return the arguments of javaw: those of the JVM of a game started from the menu, in the quotes of a command line
     */
    static String arguments(String classpath, List<String> jvmOptions, String user, String game, IGameVariant variant) {
        List<String> arguments = new ArrayList<>(jvmOptions);
        arguments.addAll(List.of("-cp", quoted(classpath), GazePlayLauncher.class.getName()));
        arguments.addAll(user == null || user.isEmpty() ? List.of("--default-user") : List.of("--user", quoted(user)));
        arguments.addAll(List.of("--game", quoted(game)));
        if (variant != null) {
            arguments.addAll(List.of("--variant", quoted(variant.toString())));
        }
        return String.join(" ", arguments);
    }

    private static String quoted(String argument) {
        return '"' + argument + '"';
    }

    /**
     * @return the name of the shortcut, without the characters Windows refuses in a file name (a variant can have some)
     */
    static String fileName(String label) {
        return label.replaceAll("[\\\\/:*?\"<>|]", "-") + ".lnk";
    }
}
