package net.gazeplay.commons.gaze.devicemanager;

import javafx.geometry.Dimension2D;
import javafx.geometry.Point2D;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.gazeplay.commons.configuration.ActiveConfigurationContext;
import net.gazeplay.commons.configuration.Configuration;
import net.gazeplay.commons.gaze.EyeTracker;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Creates the gaze device manager of the eye tracker chosen in the settings. Only one is active at a time: getting a
 * new one stops the previous one.
 */
@Slf4j
public class GazeDeviceManagerFactory {

    private final AtomicReference<GazeDeviceManager> currentInstanceReference = new AtomicReference<>();

    @Setter
    private Supplier<Dimension2D> currentScreenDimensionSupplier;

    @Setter
    private Supplier<Point2D> currentScreenPositionSupplier;

    /**
     * Creates a factory whose screen suppliers are given later (setters).
     */
    public GazeDeviceManagerFactory() {
    }

    public GazeDeviceManagerFactory(final Supplier<Dimension2D> currentScreenDimensionSupplier,
                                    final Supplier<Point2D> currentScreenPositionSupplier) {
        this.currentScreenDimensionSupplier = currentScreenDimensionSupplier;
        this.currentScreenPositionSupplier = currentScreenPositionSupplier;
    }

    /**
     * Stops the current gaze device manager, if any, and creates a new one for the current settings.
     */
    public synchronized GazeDeviceManager get() {
        GazeDeviceManager gazeDeviceManager = currentInstanceReference.get();
        if (gazeDeviceManager != null) {
            gazeDeviceManager.clear();
            gazeDeviceManager.destroy();
        }
        gazeDeviceManager = create();
        currentInstanceReference.set(gazeDeviceManager);
        return gazeDeviceManager;
    }

    /**
     * @return a new gaze device manager for the EYE_TRACKER setting: the Tobii eye tracker when the gaze is used, else
     *   a source giving no sample (mouse only), initialized with the screen suppliers
     */
    private GazeDeviceManager create() {
        final Configuration config = ActiveConfigurationContext.getInstance();

        final String eyetrackerConfigValue = config.getEyeTracker();
        final EyeTracker eyeTracker = EyeTracker.fromConfigValue(eyetrackerConfigValue);
        log.info("Eye-tracker = " + eyeTracker);

        // mouse_control: no gaze sample (the games use the mouse events directly). Whether the mouse also acts in the
        // games is decided by the game screen (GameContextFactory)
        final GazeDeviceManager gazeDeviceManager = eyeTracker.usesGaze()
            ? new GazeSourceDeviceManager(new TobiiGazeSource())
            : new GazeSourceDeviceManager(GazeSource.NONE);

        gazeDeviceManager.init(currentScreenDimensionSupplier, currentScreenPositionSupplier);
        return gazeDeviceManager;
    }

}
