package net.gazeplay.commons.configuration.observableproperties;

import javafx.beans.property.StringPropertyBase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * JavaFX text property backed by a key/value store: see {@link PropertiesBooleanProperty}.
 */
@RequiredArgsConstructor
@Slf4j
public abstract class PropertiesStringProperty extends StringPropertyBase {

    private final String propertyName;

    private final String defaultValue;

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
     * Writes the value in the settings under its name.
     */
    protected abstract void setProperty(String propertyName, String propertyValue);

    /**
     * @return the value written in the settings under its name, null if there is none
     */
    protected abstract String getProperty(String propertyName);

    @Override
    public String get() {
        final String propertyValue = getProperty(propertyName);
        if (propertyValue == null) {
            return defaultValue;
        }
        return propertyValue;
    }

    @Override
    public void set(final String value) {
        log.info("Set property {} to {}", propertyName, value);
        setProperty(propertyName, value);
        propertyChangeListener.propertyChange(new PropertyChangeEvent(this, propertyName, null, value));
        fireValueChangedEvent();
    }

}
