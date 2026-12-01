package net.gazeplay.ui.scenes.ingame;

import javafx.event.Event;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import net.gazeplay.commons.gaze.EyeTracker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * The mouse pointer of a game screen (maintainer's decision of 1/12/2026, GazePlayEmmanuel): always visible with the
 * mouse, always hidden with the eye tracker, even when the mouse moves, except while the menu of the game is open.
 */
@ExtendWith(ApplicationExtension.class)
class GameCursorTest {

    private Scene scene;
    private GameCursor cursor;

    private void onFxThread(Runnable action) {
        WaitForAsyncUtils.waitForAsyncFx(5000, action);
    }

    private void started() {
        onFxThread(() -> {
            scene = new Scene(new Pane());
            cursor = new GameCursor(scene);
            cursor.start();
        });
    }

    @Test
    void shouldHideThePointerOnTheGameScreen() {
        started();
        assertEquals(Cursor.NONE, scene.getCursor());
    }

    @Test
    void shouldKeepThePointerHiddenWhenTheMouseMoves() {
        started();
        onFxThread(() -> Event.fireEvent(scene.getRoot(), new MouseEvent(MouseEvent.MOUSE_MOVED, 10, 10, 10, 10,
            MouseButton.NONE, 0, false, false, false, false, false, false, false, false, false, false, null)));
        assertEquals(Cursor.NONE, scene.getCursor());
    }

    @Test
    void shouldShowThePointerWhileTheMenuIsOpen() {
        started();
        onFxThread(() -> cursor.setMenuOpen(true));
        assertNull(scene.getCursor(), "the pointer of before");
        onFxThread(() -> cursor.setMenuOpen(false));
        assertEquals(Cursor.NONE, scene.getCursor());
    }

    @Test
    void shouldGiveThePointerBackOutOfTheGameScreen() {
        started();
        onFxThread(() -> cursor.stop());
        assertNull(scene.getCursor());
    }

    @Test
    void shouldStartHiddenOnlyWhenTheMenuIsClosed() {
        onFxThread(() -> {
            scene = new Scene(new Pane());
            cursor = new GameCursor(scene);
            cursor.setMenuOpen(true);
            cursor.start();
        });
        assertNull(scene.getCursor());
    }

    /**
     * No {@code GameCursor} with the mouse alone (the pointer always visible) nor without scene.
     */
    @Test
    void shouldManageThePointerWithTheEyeTrackerOnly() {
        onFxThread(() -> scene = new Scene(new Pane()));
        assertNull(GameContextFactory.gameCursor(scene, EyeTracker.mouse_control));
        assertNotNull(GameContextFactory.gameCursor(scene, EyeTracker.tobii));
        assertNull(GameContextFactory.gameCursor(null, EyeTracker.tobii));
    }
}
