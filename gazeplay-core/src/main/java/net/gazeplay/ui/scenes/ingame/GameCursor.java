package net.gazeplay.ui.scenes.ingame;

import javafx.scene.Cursor;
import javafx.scene.Scene;

/**
 * The mouse pointer on a game screen with the eye tracker (EYE_TRACKER=tobii), so that it does not distract the
 * participant: always hidden on the game screen, even when the mouse moves (maintainer's decision of 1/12/2026,
 * GazePlayEmmanuel; it used to come back while the mouse moved). It is visible while the menu of the game (Esc) is open,
 * and out of the game screen (statistics, menus). With the mouse alone, there is no {@code GameCursor}: the pointer is
 * always visible. The mouse does not play with the eye tracker (see {@code GameContextFactory.applyInputMode}).
 */
final class GameCursor {

    private final Scene scene;
    private Cursor cursorBefore;
    private boolean running;
    private boolean menuOpen;

    /**
     * @param scene the scene of the game screen
     */
    GameCursor(final Scene scene) {
        this.scene = scene;
    }

    /**
     * The game screen is shown: the pointer is hidden, unless the menu is open.
     */
    void start() {
        if (running) {
            return;
        }
        running = true;
        cursorBefore = scene.getCursor();
        if (!menuOpen) {
            scene.setCursor(Cursor.NONE);
        }
    }

    /**
     * Another screen is shown: gives the pointer back.
     */
    void stop() {
        if (!running) {
            return;
        }
        running = false;
        scene.setCursor(cursorBefore);
    }

    /**
     * Follows the menu of the game: the pointer is visible while it is open, hidden again when it closes.
     */
    void setMenuOpen(final boolean open) {
        menuOpen = open;
        if (running) {
            scene.setCursor(open ? cursorBefore : Cursor.NONE);
        }
    }
}
