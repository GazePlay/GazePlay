package net.gazeplay;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.geometry.Dimension2D;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.games.BackgroundMusicManager;
import net.gazeplay.commons.utils.stats.Stats;
import net.gazeplay.components.CssUtil;
import net.gazeplay.gameslocator.GamesLocator;
import net.gazeplay.ui.scenes.configuration.ConfigurationContext;
import net.gazeplay.ui.scenes.evalmenu.EvalMenuScreen;
import net.gazeplay.ui.scenes.gamemenu.HomeMenuScreen;
import net.gazeplay.ui.scenes.ingame.GameContext;
import net.gazeplay.ui.scenes.modeselect.ModeSelectionContext;
import net.gazeplay.ui.scenes.stats.AreaOfInterest;
import net.gazeplay.ui.scenes.stats.ScanpathView;
import net.gazeplay.ui.scenes.stats.StatsContext;
import net.gazeplay.ui.scenes.userselect.UserProfileContext;
import java.util.function.Supplier;

/**
 * The application seen by its screens: the window, its scene, and the navigation between the screens (mode selection,
 * user selection, menu, settings, game, statistics, areas of interest, scan path). Each screen is put on the same scene
 * with its setUpOnStage method. The mode of the session ({@link AppMode}: games or evaluations) chooses the menu and the
 * settings shown.
 */
@Slf4j
public class GazePlay {

    /**
     * Creates the screens of the application, each time they are displayed (see {@link CompositionRoot}).
     */
    public interface Screens {
        HomeMenuScreen newHomeMenuScreen();

        ConfigurationContext newConfigurationContext();

        UserProfileContext newUserProfileContext();

        ModeSelectionContext newModeSelectionContext();

        EvalMenuScreen newEvalMenuScreen();
    }

    @Setter
    @Getter
    private Stage primaryStage;

    @Setter
    @Getter
    private Scene primaryScene;

    @Getter
    private final Translator translator;

    @Getter
    private final GamesLocator gamesLocator;

    /**
     * Set after construction: the supplier itself depends on the stage of this object.
     */
    @Getter
    @Setter
    private Supplier<Dimension2D> currentScreenDimensionSupplier;

    private final Screens screens;

    /**
     * The mode of the session: the games until another one is chosen (e.g. started with --user or --default-user).
     */
    @Getter
    private AppMode mode = AppMode.GAMES;

    HomeMenuScreen homeMenuScreen;
    EvalMenuScreen evalMenuScreen;
    ConfigurationContext configurationContext;
    UserProfileContext userProfileScreen;

    Boolean loadedHomePage = false;
    Boolean loadedSettingsPage = false;
    /**
     * What the user set in the menu of the games, for the menu built again (see {@link #keepMenuState()}).
     */
    private HomeMenuScreen.State keptMenuState;

    /**
     * @param translator translates the texts of the interface, {@code gamesLocator} gives the games of the catalog,
     *   {@code screens} creates the pages of the menus
     */
    public GazePlay(final Translator translator, final GamesLocator gamesLocator, final Screens screens) {
        this.translator = translator;
        this.gamesLocator = gamesLocator;
        this.screens = screens;
    }

    /**
     * Shows the game screen.
     */
    public void onGameLaunch(GameContext gameContext) {
        gameContext.setUpOnStage(primaryScene);
    }

    /**
     * Shows the menu of the mode (the games or the evaluations); the background music of the menu comes back.
     */
    public void onReturnToMenu() {
        this.loadHomePage();
        if (mode == AppMode.EVALUATIONS) {
            evalMenuScreen.setUpOnStage(primaryScene);
        } else {
            homeMenuScreen.setUpOnStage(primaryScene);
        }
        BackgroundMusicManager.getInstance().onEndGame();
    }

    /**
     * Shows the page choosing the mode (games or evaluations), at startup and from the profile page.
     */
    public void goToModePage() {
        // The choice of the mode says "vous", as GazePlay Eval (maintainer's decision of 30/11/2026)
        translator.setFormalAddress(true);
        ModeSelectionContext modeSelectionContext = screens.newModeSelectionContext();
        modeSelectionContext.setUpOnStage(primaryScene);
        // After the loading screen of Java, kept at least 5 s at startup (point A11)
        StartupSplash.whenReady(primaryStage::show);
    }

    /**
     * Chooses the mode of the session, then shows the profile page. The menus and the settings page are built again for
     * this mode.
     */
    public void chooseMode(AppMode mode) {
        log.info("Mode = {}", mode);
        this.mode = mode;
        // The screens shared by the two modes (profiles, quit) say "tu" in the games and "vous" in the evaluations
        translator.setFormalAddress(mode == AppMode.EVALUATIONS);
        goToUserPage();
    }

    /**
     * Shows the statistics screen of a game.
     */
    public void onDisplayStats(StatsContext statsContext) {
        statsContext.setUpOnStage(primaryScene);
    }

    /**
     * Shows the areas of interest of a game, of the gaze if it has any, else of the mouse.
     */
    public void onDisplayAOI(Stats stats) {
        onDisplayAOI(stats, AreaOfInterest.defaultSource(stats));
    }

    /**
     * Shows the areas of interest of a game for one source.
     */
    public void onDisplayAOI(Stats stats, AreaOfInterest.Source source) {
        AreaOfInterest areaOfInterest = new AreaOfInterest(this, stats, source);
        areaOfInterest.setUpOnStage(primaryScene);
    }

    /**
     * Shows the scan path (fixation sequence) of a game.
     */
    public void onDisplayScanpath(ScanpathView scanPath) {
        scanPath.setUpOnStage(primaryScene);
    }

    /**
     * Shows the settings page.
     */
    public void onDisplayConfigurationManagement() {
        this.loadSettingsPage();
        configurationContext.setUpOnStage(primaryScene);
    }

    /**
     * Goes back to the user selection page: the default profile becomes the active one again, with its language and
     * theme.
     */
    public void goToUserPage() {
        ActiveConfigurationContext.switchToDefaultUser();

        Configuration config = ActiveConfigurationContext.getInstance();

        translator.notifyLanguageChanged();

        CssUtil.setPreferredStylesheets(config, getPrimaryScene());

        BackgroundMusicManager.onConfigurationChanged();

        // Another profile: its menu starts empty
        this.keptMenuState = null;
        this.loadedHomePage = false;
        this.loadedSettingsPage = false;

        userProfileScreen = screens.newUserProfileContext();
        userProfileScreen.setUpOnStage(primaryScene);
        StartupSplash.whenReady(primaryStage::show);
    }

    /**
     * Quits GazePlay (exit buttons of the menus).
     */
    public void quit() {
        System.exit(0);
    }

    /**
     * Switches the window between full screen and windowed. Only a windowed window is centered: centerOnScreen places
     * a window in the visual bounds of the screen (without the taskbar), a third of the way down, so a window of the size
     * of the screen moved up, its top cut and the taskbar seen below it.
     */
    public void toggleFullScreen() {

        boolean fullScreen = !primaryStage.isFullScreen();
        log.info("fullScreen = {}", fullScreen);
        primaryStage.setFullScreen(fullScreen);
        if (!fullScreen) {
            primaryStage.centerOnScreen();
        }
        primaryStage.show();
    }

    /**
     * @return whether the window is in full screen
     */
    public boolean isFullScreen() {
        return primaryStage.isFullScreen();
    }

    /**
     * @return the full screen state of the window, followed by the full screen buttons
     */
    public ReadOnlyBooleanProperty getFullScreenProperty() {
        return primaryStage.fullScreenProperty();
    }

    /**
     * Creates the menu of the mode (and the settings page) at the first call; creates the "music" folder with the
     * default music if needed.
     */
    public void loadHomePage() {
        if (!this.loadedHomePage) {
            this.loadedHomePage = true;
            BackgroundMusicManager.getInstance().checkDefaultMusic();
            this.loadSettingsPage();
            if (mode == AppMode.EVALUATIONS) {
                evalMenuScreen = screens.newEvalMenuScreen();
            } else {
                homeMenuScreen = screens.newHomeMenuScreen();
                if (keptMenuState != null) {
                    homeMenuScreen.restore(keptMenuState);
                }
            }
            keptMenuState = null;
        }
    }

    /**
     * Keeps the search, the "Favorites" switch and the scrolling of the menu of the games for the menu built again
     * (after a game, or a change of the orientation of the cards); not after a change of profile.
     */
    private void keepMenuState() {
        if (homeMenuScreen != null && loadedHomePage) {
            keptMenuState = homeMenuScreen.state();
        }
    }

    /**
     * When the JVM of a game ends: the settings it changed (menu Esc, theme of the games, buttons...) are read again
     * from the file of the profile, the menu and the settings page are built again with them, and the menu shown again
     * if it is on the screen (24/11/2026).
     */
    public void onGameProcessEnded() {
        final Configuration config = ActiveConfigurationContext.getInstance();
        config.reloadFromFile();
        CssUtil.setPreferredStylesheets(config, primaryScene);
        // The music of the menu follows the volume chosen in the game: read again, the setting does not notify the
        // players bound to it; set to its own value, it does (all the players of the playlist follow, none playing too)
        config.getMusicVolumeProperty().set(config.getMusicVolume());
        final boolean menuShown = primaryScene != null && (homeMenuScreen != null
            && primaryScene.getRoot() == homeMenuScreen.getRoot()
            || evalMenuScreen != null && primaryScene.getRoot() == evalMenuScreen.getRoot());
        keepMenuState();
        this.loadedHomePage = false;
        this.loadedSettingsPage = false;
        if (menuShown) {
            // Not onReturnToMenu: the music of the menu already came back when the menu was shown after the start
            this.loadHomePage();
            if (mode == AppMode.EVALUATIONS) {
                evalMenuScreen.setUpOnStage(primaryScene);
            } else {
                homeMenuScreen.setUpOnStage(primaryScene);
            }
        }
    }

    /**
     * After the import of a file of settings in the active profile (17/12/2026): its language, theme and music volume
     * are applied, and the settings page is built and shown again; the menu is built again when it is shown next.
     */
    public void onSettingsImported() {
        final Configuration config = ActiveConfigurationContext.getInstance();
        translator.notifyLanguageChanged();
        CssUtil.setPreferredStylesheets(config, primaryScene);
        // Set to its own value, the volume notifies the players bound to it (see onGameProcessEnded)
        config.getMusicVolumeProperty().set(config.getMusicVolume());
        refreshMenu();
        refreshSettingsPage();
        onDisplayConfigurationManagement();
    }

    /**
     * Builds the menu again when it is shown next, e.g. after a change of the orientation of its cards in the settings.
     */
    public void refreshMenu() {
        keepMenuState();
        this.loadedHomePage = false;
    }

    /**
     * Builds the settings page again when it is shown next, e.g. after an evaluation imported from the menu of the
     * evaluations: its list of the imported evaluations is read when the page is built (4/12/2026).
     */
    public void refreshSettingsPage() {
        this.loadedSettingsPage = false;
    }

    /**
     * Creates the settings page at the first call.
     */
    public void loadSettingsPage() {
        if (!this.loadedSettingsPage) {
            this.loadedSettingsPage = true;
            configurationContext = screens.newConfigurationContext();
        }
    }
}
