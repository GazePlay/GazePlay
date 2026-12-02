package net.gazeplay.ui;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import net.gazeplay.commons.configuration.Configuration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.Callable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Tester's feedback of 2/12/2026 (D6): the buttons - and + on each side of every slider, a step adapted to each: 0.10 s
 * for the fixation, 5 % for the volumes and the opacity, 1 % for the thickness of the ring, 5 % for the size, the own
 * steps of the speed.
 */
@ExtendWith(ApplicationExtension.class)
class SliderStepButtonsTest {

    private static <T> T fx(final Callable<T> action) throws Exception {
        return WaitForAsyncUtils.asyncFx(action).get();
    }

    /**
     * @return the buttons - and + put around the slider in a row, then pressed: the values reached
     */
    private static double[] press(final Slider slider, final int minus, final int plus) throws Exception {
        return fx(() -> {
            final HBox row = GameMenuControls.withStepButtons(new HBox(slider), slider);
            assertEquals(3, row.getChildren().size());
            assertSame(slider, row.getChildren().get(1));
            final Button less = (Button) row.getChildren().get(0);
            final Button more = (Button) row.getChildren().get(2);
            assertEquals("−", less.getText());
            assertEquals("+", more.getText());
            for (int i = 0; i < plus; i++) {
                more.fire();
            }
            final double up = slider.getValue();
            for (int i = 0; i < minus; i++) {
                less.fire();
            }
            return new double[] {up, slider.getValue()};
        });
    }

    @Test
    void shouldMoveTheFixationBySteps() throws Exception {
        final Configuration config = mock(Configuration.class);
        when(config.getFixationLength()).thenReturn(2000);
        final Slider slider = fx(() -> FixationLengthControl.getInstance().createFixationLengthSlider(config,
            new Label()));
        final double[] values = press(slider, 3, 1);
        assertEquals(2100, values[0], 1e-9);
        assertEquals(1800, values[1], 1e-9);
    }

    @Test
    void shouldMoveTheVolumeByFivePercentFromAnyValue() throws Exception {
        final double[] heard = new double[1];
        final Slider slider = fx(() -> GameMenuControls.volumeSlider(0.52, value -> heard[0] = value));
        // From 0.52, the next step up is 0.55, then down 0.50 and 0.45
        final double[] values = press(slider, 2, 1);
        assertEquals(0.55, values[0], 1e-9);
        assertEquals(0.45, values[1], 1e-9);
        assertEquals(0.45, heard[0], 1e-9);
    }

    @Test
    void shouldStopAndGreyTheButtonAtEachEnd() throws Exception {
        final Slider slider = fx(() -> GameMenuControls.volumeSlider(0.95, value -> { }));
        fx(() -> {
            final HBox row = GameMenuControls.withStepButtons(new HBox(slider), slider);
            final Button less = (Button) row.getChildren().get(0);
            final Button more = (Button) row.getChildren().get(2);
            assertFalse(more.isDisabled());
            more.fire();
            assertEquals(1, slider.getValue(), 1e-9);
            assertTrue(more.isDisabled());
            more.fire();
            assertEquals(1, slider.getValue(), 1e-9);
            slider.setValue(0);
            assertTrue(less.isDisabled());
            assertFalse(more.isDisabled());
            return null;
        });
    }

    @Test
    void shouldMoveTheThicknessByOneAndTheSizeByFive() throws Exception {
        final Configuration config = mock(Configuration.class);
        when(config.getRingThickness()).thenReturn(100);
        when(config.getRingThicknessProperty()).thenReturn(new SimpleIntegerProperty(100));
        when(config.getElementSize()).thenReturn(100);
        when(config.getElementSizeProperty()).thenReturn(new SimpleIntegerProperty(100));
        final Slider thickness = fx(() -> ProgressBarControl.getInstance().createRingThicknessSlider(config,
            new Label()));
        assertEquals(101, press(thickness, 0, 1)[0], 1e-9);
        final Slider size = fx(() -> ElementSizeControl.getInstance().createElementSizeSlider(config, new Label()));
        assertEquals(105, press(size, 0, 1)[0], 1e-9);
    }

    @Test
    void shouldMoveTheSpeedByItsOwnSteps() throws Exception {
        final SimpleDoubleProperty speed = new SimpleDoubleProperty(1);
        final Configuration config = mock(Configuration.class);
        when(config.getAnimationSpeedRatio()).thenAnswer(invocation -> speed.get());
        when(config.getAnimationSpeedRatioProperty()).thenReturn(speed);
        final Slider slider = fx(() -> AnimationSpeedRatioControl.getInstance().createSpeedEffectSlider(config,
            new Label()));
        // × 1, then + : × 1.5, × 2
        press(slider, 0, 2);
        assertEquals(2, speed.get(), 1e-9);
        // - four times: × 1.5, × 1, × 0.9, × 0.8
        press(slider, 4, 0);
        assertEquals(0.8, speed.get(), 1e-9);
        // + twice: × 0.9, × 1
        press(slider, 0, 2);
        assertEquals(1, speed.get(), 1e-9);
    }
}
