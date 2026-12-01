package net.gazeplay.commons.gaze;

/**
 * Values of the EYE_TRACKER setting: which input plays the games. Two modes only in GazePlayEmmanuel (maintainer's
 * decision of 1/12/2026): the gaze, for the sessions, or the mouse, for a quick try, never both.
 * <ul>
 * <li>{@link #mouse_control}: the mouse only, no eye tracker;</li>
 * <li>{@link #tobii}: the gaze of the Tobii eye tracker only. The mouse does not act in the games and its pointer is
 * hidden on the game screen; it still works in the menus and the menu Esc of the game screen.</li>
 * </ul>
 * The former value "tobii_and_mouse" (both, GazePlay Learning) is read as {@link #tobii}.
 * EyeTribe (no longer made) was removed in October 2026, when only the Tobii Eye Tracker 5 was in use: a setting still
 * saying "eyetribe" is read as the mouse (see Configuration).
 */
public enum EyeTracker {
    mouse_control, tobii;

    /**
     * Former value of the setting (gaze and mouse together), read as {@link #tobii}.
     */
    public static final String FORMER_TOBII_AND_MOUSE = "tobii_and_mouse";

    /**
     * @return whether the games receive the gaze of an eye tracker
     */
    public boolean usesGaze() {
        return this != mouse_control;
    }

    /**
     * @return whether the mouse acts in the games
     */
    public boolean acceptsMouse() {
        return this != tobii;
    }

    /**
     * @return the eye tracker of a value of the setting: the gaze for the former "tobii_and_mouse", the mouse for an
     * unknown value, e.g. of a removed eye tracker
     */
    public static EyeTracker fromConfigValue(final String value) {
        if (FORMER_TOBII_AND_MOUSE.equals(value)) {
            return tobii;
        }
        for (final EyeTracker eyeTracker : values()) {
            if (eyeTracker.name().equals(value)) {
                return eyeTracker;
            }
        }
        return mouse_control;
    }
}
