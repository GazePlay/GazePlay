package net.gazeplay.ui;

import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import lombok.Getter;
import lombok.NoArgsConstructor;
import net.gazeplay.commons.configuration.Configuration;

/**
 * Control of the thickness of the rings of the fixations (their color is always orange since 7/12/2026, client's
 * request: the instructions name it; the squares of the colors are removed).
 */
@NoArgsConstructor
public class ProgressBarControl {

    @Getter
    private static final ProgressBarControl instance = new ProgressBarControl();

    /**
     * @return the slider of the thickness of the rings (width of their line, in percent of the width chosen by each
     * game; 18/11/2026: it used to be their diameter), bound to the RING_THICKNESS setting, its value shown in the label
     */
    public Slider createRingThicknessSlider(Configuration config, Label thicknessLabel) {
        final int initialValue = config.getRingThickness();
        Slider slider = new Slider();
        slider.setMinWidth(QuickControl.SLIDERS_MIN_WIDTH);
        slider.setMaxWidth(QuickControl.SLIDERS_PREF_WIDTH);
        slider.setPrefWidth(QuickControl.SLIDERS_MAX_WIDTH);
        slider.setMin(Configuration.MIN_RING_THICKNESS);
        slider.setMax(Configuration.MAX_RING_THICKNESS);
        slider.setMajorTickUnit(50);
        slider.setMinorTickCount(4);
        slider.setShowTickMarks(true);
        slider.setSnapToTicks(true);
        // Its buttons - and + by 1 % (tester's feedback of 2/12/2026)
        GameMenuControls.withStep(slider, 1);
        slider.setValue(initialValue);

        thicknessLabel.setText(formatValue(initialValue));

        // user can reset the thickness to the default just by clicking on the label
        thicknessLabel.setOnMouseClicked(event -> slider.setValue(Configuration.DEFAULT_VALUE_RING_THICKNESS));

        slider.valueProperty().addListener((observable) -> {
            int value = sliderValueToSizeRatio(slider.getValue());
            thicknessLabel.setText(formatValue(value));
            config.getRingThicknessProperty().set(value);
        });

        return slider;
    }

    /**
     * @return the size as shown, in percent
     */
    public String formatValue(int speedRatioValue) {
        return speedRatioValue + "%";
    }

    /**
     * @return the size of a value of the slider
     */
    public int sliderValueToSizeRatio(double value) {
        return (int)value;
    }
}
