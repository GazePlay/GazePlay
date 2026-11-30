package net.gazeplay;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The loading screen of Java at startup (point A11 of 30/11/2026): at least 5 seconds from the start of the JVM.
 */
@ExtendWith(ApplicationExtension.class)
class StartupSplashTest {

    @Test
    void shouldKeepTheLoadingScreenFiveSeconds() {
        final Instant start = Instant.parse("2026-11-30T15:00:00Z");
        assertEquals(5000, StartupSplash.remainingMillis(start, start));
        assertEquals(3200, StartupSplash.remainingMillis(start, start.plusMillis(1800)));
        assertEquals(0, StartupSplash.remainingMillis(start, start.plusSeconds(6)));
        assertEquals(0, StartupSplash.remainingMillis(null, start), "start of the JVM unknown: no wait");
    }

    /**
     * Without loading screen (no option -splash: the JVM of a game started from the menu, the tests), the window is shown
     * at once.
     */
    @Test
    void shouldShowTheWindowAtOnceWithoutLoadingScreen() throws Exception {
        final AtomicBoolean shown = new AtomicBoolean();
        WaitForAsyncUtils.asyncFx(() -> {
            StartupSplash.whenReady(() -> shown.set(true));
            assertTrue(shown.get());
        }).get();
    }
}
