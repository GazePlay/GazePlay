package net.gazeplay.commons.configuration.observableproperties;


import net.gazeplay.commons.configuration.ApplicationConfig;

import java.beans.PropertyChangeListener;

/**
 * A decimal setting, stored under a key of GazePlay.properties.
 */
public class ApplicationConfigBackedDoubleProperty extends PropertiesDoubleProperty {

    private final ApplicationConfig properties;

    /**
     * @param properties the settings holding the value, under {@code propertyName}; {@code defaultValue} when it is
     *   missing, {@code propertyChangeListener} told of each change
     */
    public ApplicationConfigBackedDoubleProperty(final ApplicationConfig properties, final String propertyName, final double defaultValue, final PropertyChangeListener propertyChangeListener) {
        super(propertyName, defaultValue, propertyChangeListener);
        this.properties = properties;
    }

    @Override
    protected void setProperty(final String propertyName, final String propertyValue) {
        properties.setProperty(propertyName, propertyValue);
    }

    @Override
    protected String getProperty(final String propertyName) {
        return properties.getProperty(propertyName);
    }

}
