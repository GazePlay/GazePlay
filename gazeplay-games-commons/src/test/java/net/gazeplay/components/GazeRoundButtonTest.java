package net.gazeplay.components;

import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import net.gazeplay.IGameContext;
import net.gazeplay.commons.configuration.Configuration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * The round button of the games: a fixation runs its action; the menu Esc opening counts as the gaze leaving it (D8,
 * maintainer's decision of 3/12/2026), so its fixation does not go on when the menu closes.
 */
@ExtendWith(ApplicationExtension.class)
class GazeRoundButtonTest {

    private static MouseEvent mouse(final javafx.event.EventType<MouseEvent> type) {
        return new MouseEvent(type, 1, 1, 1, 1, MouseButton.NONE, 0, false, false, false, false, false, false, false,
            false, false, false, null);
    }

    @Test
    void shouldStopItsFixationWhenTheMenuOpens() throws Exception {
        final IGameContext gameContext = mock(IGameContext.class, withSettings().defaultAnswer(Answers.RETURNS_DEEP_STUBS));
        final Configuration configuration = mock(Configuration.class);
        when(gameContext.getConfiguration()).thenReturn(configuration);
        when(configuration.getFixationLength()).thenReturn(300);
        final GamePause pause = new GamePause();
        when(gameContext.getPause()).thenReturn(pause);
        final AtomicInteger runs = new AtomicInteger();
        final GazeRoundButton button = WaitForAsyncUtils.asyncFx(
            () -> new GazeRoundButton(gameContext, 80, "arrow_forward", null, runs::incrementAndGet)).get();

        WaitForAsyncUtils.asyncFx(() -> button.fireEvent(mouse(MouseEvent.MOUSE_ENTERED))).get();
        WaitForAsyncUtils.sleep(100, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.asyncFx(() -> {
            pause.setPaused(true);
            pause.setPaused(false);
        }).get();
        WaitForAsyncUtils.sleep(500, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(0, runs.get(), "not run without being looked at again");

        // Looked at again: a whole fixation runs it
        WaitForAsyncUtils.asyncFx(() -> button.fireEvent(mouse(MouseEvent.MOUSE_ENTERED))).get();
        WaitForAsyncUtils.sleep(500, TimeUnit.MILLISECONDS);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(1, runs.get());
        WaitForAsyncUtils.asyncFx(button::dispose).get();
    }
}
