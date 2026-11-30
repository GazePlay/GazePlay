package net.gazeplay.commons.configuration.observableproperties;


import net.gazeplay.commons.configuration.ApplicationConfig;

import java.beans.PropertyChangeListener;
import java.util.function.Function;

/**
 * A setting of any type (e.g. an enum), stored under a key of GazePlay.properties as the text given by a marshaller,
 * and read back by an unmarshaller.
 */
public class ApplicationConfigBackedObjectProperty<T> extends PropertiesObjectProperty<T> {

    private final ApplicationConfig properties;

    private final Function<T, String> marshaller;

    private final Function<String, T> unmarshaller;

    /**
     * @param properties the settings holding the value as text, under {@code propertyName}; {@code defaultValue} when
     *   it is missing, {@code propertyChangeListener} told of each change; {@code marshaller} and {@code unmarshaller}
     *   turn the value into its text and back
     */
    public ApplicationConfigBackedObjectProperty(
        final ApplicationConfig properties,
        final String propertyName,
        final T defaultValue,
        final PropertyChangeListener propertyChangeListener,
        final Function<T, String> marshaller,
        final Function<String, T> unmarshaller
    ) {
        super(propertyName, defaultValue, propertyChangeListener);
        this.properties = properties;
        this.marshaller = marshaller;
        this.unmarshaller = unmarshaller;
    }

    @Override
    protected void setProperty(final String propertyName, final T propertyValue) {
        properties.setProperty(propertyName, marshaller.apply(propertyValue));
    }

    @Override
    protected T getProperty(final String propertyName) {
        return unmarshaller.apply(properties.getProperty(propertyName));
    }

}
