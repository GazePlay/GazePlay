package net.gazeplay.ui.scenes.loading;

import net.gazeplay.GazePlay;
import net.gazeplay.commons.ui.Translator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The screen of the menu while a game starts (point A11 of 30/11/2026, screen D of the mockups).
 */
@ExtendWith(ApplicationExtension.class)
class LoadingContextTest {

    @Test
    void shouldShowTheNameOfTheGame() throws Exception {
        final GazePlay gazePlay = mock(GazePlay.class);
        final Translator translator = mock(Translator.class);
        when(translator.translate(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(gazePlay.getTranslator()).thenReturn(translator);

        WaitForAsyncUtils.asyncFx(() -> {
            final LoadingContext withName = new LoadingContext(gazePlay, "Memory");
            assertEquals("Memory", withName.getTitle().getText());
            assertTrue(withName.getTitle().isVisible());
            assertTrue(withName.getStyleClass().contains("gp-menu"), "the colors of the theme of the menus");
            withName.stopAnimation();

            final LoadingContext withoutName = new LoadingContext(gazePlay, null);
            assertFalse(withoutName.getTitle().isVisible());
            withoutName.stopAnimation();
        }).get();
    }

    /**
     * The Biboule goes from dot to dot as on the loading screen of Java (eased moves between keyframes).
     */
    @Test
    void shouldMoveBetweenTheKeyframes() {
        final double[] times = {0, 0.5, 1};
        final double[] values = {-1, 0, 1};
        assertEquals(-1, BibouleDots.between(0, times, values), 1e-9);
        assertEquals(-0.5, BibouleDots.between(0.25, times, values), 1e-9);
        assertEquals(0, BibouleDots.between(0.5, times, values), 1e-9);
        assertEquals(1, BibouleDots.between(1, times, values), 1e-9);
    }
}
