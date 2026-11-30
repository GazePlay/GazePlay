package net.gazeplay.commons.configuration.observableproperties;

import javafx.beans.property.DoublePropertyBase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * JavaFX decimal property backed by a key/value store: see {@link PropertiesBooleanProperty}.
 */
@RequiredArgsConstructor
@Slf4j
public abstract class PropertiesDoubleProperty extends DoublePropertyBase {

    private final String propertyName;

    private final double defaultValue;

    private final PropertyChangeListener propertyChangeListener;

    @Override
    public Object getBean() {
        return null;
    }

    @Override
    public String getName() {
        return propertyName;
    }

    /**
     * Writes the value, as text, in the settings under its name.
     */
    protected abstract void setProperty(String propertyName, String propertyValue);

    /**
     * @return the value written in the settings under its name, as text, null if there is none
     */
    protected abstract String getProperty(String propertyName);

    @Override
    public double get() {
        final String propertyValue = getProperty(propertyName);
        if (propertyValue == null) {
            return defaultValue;
        }
        return Double.parseDouble(propertyValue);
    }

    @Override
    public void set(final double value) {
        log.info("Set property {} to {}", propertyName, value);
        setProperty(propertyName, Double.toString(value));
        propertyChangeListener.propertyChange(new PropertyChangeEvent(this, propertyName, null, value));
        fireValueChangedEvent();
    }

}
