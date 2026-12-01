package net.gazeplay.ui.scenes.ingame;

import javafx.event.Event;
import javafx.event.EventDispatcher;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.GazePlay;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gaze.EyeTracker;
import net.gazeplay.commons.gaze.devicemanager.GazeDeviceManager;
import net.gazeplay.commons.gaze.devicemanager.GazeDeviceManagerFactory;
import net.gazeplay.commons.soundsmanager.SoundsManagerFactory;
import net.gazeplay.commons.ui.I18NButton;
import net.gazeplay.commons.ui.Translator;
import net.gazeplay.commons.utils.Bravo;
import net.gazeplay.commons.utils.ControlPanelConfigurator;
import net.gazeplay.commons.utils.stats.Stats;
import net.gazeplay.components.CssUtil;
import net.gazeplay.ui.menus.MenuStyle;

import java.util.Objects;
import java.util.function.Supplier;


/**
 * Creates a new {@link GameContext} (game scene with its menu, opened with Esc) each time a game is launched.
 */
@Slf4j
public class GameContextFactory implements Supplier<GameContext> {

    private final GazePlay gazePlay;

    private final Translator translator;

    private final GazeDeviceManagerFactory gazeDeviceManagerFactory;

    private final SoundsManagerFactory soundsManagerFactory;

    /**
     * @param gazeDeviceManagerFactory creates the manager of the gaze of each game, {@code soundsManagerFactory} the
     *   manager of its sounds
     */
    public GameContextFactory(final GazePlay gazePlay, final Translator translator,
                              final GazeDeviceManagerFactory gazeDeviceManagerFactory,
                              final SoundsManagerFactory soundsManagerFactory) {
        this.gazePlay = gazePlay;
        this.translator = translator;
        this.gazeDeviceManagerFactory = gazeDeviceManagerFactory;
        this.soundsManagerFactory = soundsManagerFactory;
    }

    /**
     * Gaze only (EYE_TRACKER=tobii): the mouse no longer reaches the game, e.g. its progress indicators. The
     * configuration panel, next to the game area, still works with the mouse, and the statistics, recorded on the root
     * of the scene, still record the mouse movements. Three games listen to the mouse on the whole scene and check the
     * setting themselves (CasseBrique, Follow, gazeRace.Player). A node marked with
     * {@link IGameContext#MOUSE_ALLOWED_PROPERTY} (e.g. the participant form of GazePlay Eval) still gets the mouse.
     */
    static void applyInputMode(final Pane gamingRoot, final EyeTracker eyeTracker) {
        if (!eyeTracker.acceptsMouse()) {
            gamingRoot.addEventFilter(MouseEvent.ANY, event -> {
                if (!allowsMouse(event.getTarget(), gamingRoot)) {
                    event.consume();
                }
            });
        }
    }

    /**
     * @return whether the target of a mouse event, or one of its parents in the game area, is marked with
     *   {@link IGameContext#MOUSE_ALLOWED_PROPERTY}
     */
    private static boolean allowsMouse(final Object target, final Pane gamingRoot) {
        Node node = target instanceof Node targetNode ? targetNode : null;
        while (node != null && node != gamingRoot) {
            if (Boolean.TRUE.equals(node.getProperties().get(IGameContext.MOUSE_ALLOWED_PROPERTY))) {
                return true;
            }
            node = node.getParent();
        }
        return false;
    }

    @Override
    public GameContext get() {
        final Stage primaryStage = Objects.requireNonNull(gazePlay.getPrimaryStage(), "primaryStage is required");

        Pane root = new Pane();

        root.prefWidthProperty().bind(primaryStage.widthProperty());
        root.prefHeightProperty().bind(primaryStage.heightProperty());
        root.minWidthProperty().bind(primaryStage.widthProperty());
        root.minHeightProperty().bind(primaryStage.heightProperty());

        Bravo bravo = new Bravo();

        Pane gamingRoot = new Pane();
        gamingRoot.prefWidthProperty().bind(primaryStage.widthProperty());
        gamingRoot.prefHeightProperty().bind(primaryStage.heightProperty());
        gamingRoot.minWidthProperty().bind(primaryStage.widthProperty());
        gamingRoot.minHeightProperty().bind(primaryStage.heightProperty());

        Configuration config = ActiveConfigurationContext.getInstance();

        applyInputMode(gamingRoot, EyeTracker.fromConfigValue(config.getEyeTracker()));

        // The background of the theme (24/11/2026, maintainer's decision: the setting "Background color" is removed):
        // in a game or an evaluation, -gp-bg in the style of the area (applyRingColor), which follows a change of theme
        // at once
        gamingRoot.setBackground(new Background(new BackgroundFill(
            Color.web(CssUtil.backgroundColor(CssUtil.isDarkTheme(config))), null, null)));
        // The color of the rings of the fixations (menu Esc, 17/11/2026), followed at once, even during a fixation
        applyRingColor(gamingRoot, config.getProgressBarColor());
        config.getProgressBarColorProperty().addListener(
            (observable, before, now) -> applyRingColor(gamingRoot, now));

        // The menu (Esc, refonte of 17/11/2026): a darkened layer over the whole game, its window in the middle
        // (GameMenuView, filled by GameContext.createControlPanel); nothing of it is on the screen while it is closed
        final Pane menuLayer = new Pane();
        menuLayer.setPickOnBounds(false);
        final StackPane menuOverlay = new StackPane();
        MenuStyle.applyTo(menuOverlay);
        menuOverlay.getStyleClass().add("gp-game-menu-backdrop");
        menuOverlay.prefWidthProperty().bind(primaryStage.widthProperty());
        menuOverlay.prefHeightProperty().bind(primaryStage.heightProperty());

        final GazeDeviceManager gazeDeviceManager = gazeDeviceManagerFactory.get();

        final Scene scene = gazePlay.getPrimaryScene();
        final GameCursor cursor = gameCursor(scene, EyeTracker.fromConfigValue(config.getEyeTracker()));

        final GameMenuPanel menu = new GameMenuPanel(menuLayer, menuOverlay, open -> {
            setMenuOpen(open, gazeDeviceManager);
            if (cursor != null) {
                cursor.setMenuOpen(open);
            }
        });

        if (scene != null) {
            connectMenuToScene(scene, root, menu, menuLayer);
        }
        if (cursor != null) {
            followTheScreen(scene, root, cursor);
        }

        setMenuOpen(false, gazeDeviceManager);

        root.getChildren().add(gamingRoot);
        root.getChildren().add(menuLayer);

        final GameContext gameContext = new GameContext(gazePlay, translator, root, gamingRoot, bravo, menuOverlay,
            gazeDeviceManager, soundsManagerFactory.get(), menuLayer);
        gameContext.setMenuCloser(menu::close);
        return gameContext;
    }

    /**
     * Gives the rings of the games (style {@code -gp-ring}) the color of the settings: the main color of the menus for
     * {@link Configuration#RING_COLOR_ACCENT} (by default) or an unknown value.
     */
    static void applyRingColor(final Pane gamingRoot, final String colorName) {
        Color ring = null;
        if (colorName != null && !Configuration.RING_COLOR_ACCENT.equals(colorName)) {
            try {
                ring = Color.web(colorName);
            } catch (final IllegalArgumentException e) {
                log.warn("Unknown color of the rings: {}", colorName);
            }
        }
        // In a game, the background of the theme in the style too (an inline style wins over setBackground, which an
        // evaluation still uses for its own color)
        final String background = CssUtil.usesTheThemeOfTheGames() ? GAME_AREA_BACKGROUND : "";
        gamingRoot.setStyle(background + (ring == null ? "" : "-gp-ring: " + toWeb(ring) + ";"));
    }

    /**
     * The background of the game area in a game: the one of the theme, followed when the theme changes (24/11/2026).
     */
    static final String GAME_AREA_BACKGROUND = "-fx-background-color: -gp-bg; ";

    /**
     * @return a color as a web color, e.g. "#2E8B47"
     */
    private static String toWeb(final Color color) {
        return String.format("#%02X%02X%02X", Math.round(color.getRed() * 255), Math.round(color.getGreen() * 255),
            Math.round(color.getBlue() * 255));
    }

    /**
     * @return what hides the pointer of the mouse with the eye tracker; null with the mouse alone, where it is always
     *   visible, or without scene
     */
    static GameCursor gameCursor(final Scene scene, final EyeTracker eyeTracker) {
        if (scene == null || !eyeTracker.usesGaze()) {
            return null;
        }
        return new GameCursor(scene);
    }

    /**
     * The pointer is hidden only on this game screen: the statistics screen, on the same scene, is used with the mouse.
     */
    static void followTheScreen(final Scene scene, final Pane root, final GameCursor cursor) {
        scene.rootProperty().addListener((observable, oldRoot, newRoot) -> {
            if (newRoot == root) {
                cursor.start();
            } else {
                cursor.stop();
            }
        });
    }

    /**
     * Follows the opening or closing of the menu of the game screen. While it is open, the game is left alone: the gaze
     * is no longer dispatched to the game (see {@link GazeDeviceManager#setPaused(boolean)}), the mouse and the keyboard
     * no longer reach it (see {@link #blocksGameInput}), and nothing is recorded in the statistics.
     */
    private static void setMenuOpen(final boolean open, final GazeDeviceManager gazeDeviceManager) {
        Stats.setConfigMenuOpen(open);
        gazeDeviceManager.setPaused(open);
    }

    /**
     * While this game screen is shown, gives the Esc key to the menu, and stops, at the entrance of the scene, the mouse
     * and keyboard events meant for the game while the menu is open. The scene is the only place where all the games are
     * covered: some of them listen to the mouse or the keyboard on the whole scene (GazeRace, SprintFinish), before any
     * filter of the game screen. The menu closes when another screen replaces this one (home and replay buttons, end of
     * the game), which used to be done by the mouse leaving the menu.
     */
    static void connectMenuToScene(final Scene scene, final Pane root, final GameMenuPanel menu,
                                   final Node menuHolder) {
        final EventDispatcher sceneDispatcher = scene.getEventDispatcher();
        scene.setEventDispatcher((event, tail) -> {
            // Only while this game screen is shown: the statistics screen, shown on the same scene, is not concerned
            if (scene.getRoot() == root
                && (menu.handleKey(event) || blocksGameInput(event, menu.isOpen(), menuHolder))) {
                return null;
            }
            return sceneDispatcher.dispatchEvent(event, tail);
        });
        scene.rootProperty().addListener((observable, oldRoot, newRoot) -> {
            if (newRoot != root) {
                menu.close();
            }
        });
    }

    /**
     * @param menuOpen whether the configuration menu is open
     * @param menu     the holder of the configuration menu
     * @return whether an event must be stopped: while the menu is open, the mouse events outside of the menu and all
     *   the keyboard events
     */
    static boolean blocksGameInput(final Event event, final boolean menuOpen, final Node menu) {
        if (!menuOpen) {
            return false;
        }
        if (event instanceof KeyEvent) {
            return true;
        }
        if (event instanceof MouseEvent || event instanceof ScrollEvent) {
            Node node = event.getTarget() instanceof Node target ? target : null;
            while (node != null) {
                if (node == menu) {
                    return false;
                }
                node = node.getParent();
            }
            return true;
        }
        return false;
    }

}
