package net.gazeplay.commons.gaze;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EyeTrackerTest {

    /**
     * Which input plays the games: the mouse or the gaze, never both (GazePlayEmmanuel, 1/12/2026).
     */
    @Test
    void shouldTellWhichInputsPlayTheGames() {
        assertTrue(EyeTracker.mouse_control.acceptsMouse());
        assertFalse(EyeTracker.mouse_control.usesGaze());

        assertFalse(EyeTracker.tobii.acceptsMouse());
        assertTrue(EyeTracker.tobii.usesGaze());
        assertEquals(2, EyeTracker.values().length);
    }

    @Test
    void shouldReadAnUnknownSettingAsTheMouse() {
        assertEquals(EyeTracker.tobii, EyeTracker.fromConfigValue("tobii"));
        // The former gaze and mouse together: the gaze only
        assertEquals(EyeTracker.tobii, EyeTracker.fromConfigValue("tobii_and_mouse"));
        assertEquals(EyeTracker.mouse_control, EyeTracker.fromConfigValue("eyetribe"));
        assertEquals(EyeTracker.mouse_control, EyeTracker.fromConfigValue(null));
    }
}
