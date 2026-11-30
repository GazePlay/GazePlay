package net.gazeplay.commons.configuration.observableproperties;

import javafx.beans.property.SetPropertyBase;
import javafx.collections.FXCollections;
import javafx.collections.ObservableSet;
import javafx.collections.SetChangeListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * JavaFX set property backed by a key/value store, where the set is stored as one text: see {@link
 * PropertiesBooleanProperty}.
 */
@RequiredArgsConstructor
@Slf4j
public abstract class PropertiesStringSetProperty extends SetPropertyBase<String> {

    private final String propertyName;

    private final Set<String> defaultValue;

    private final PropertyChangeListener propertyChangeListener;

    private final String delimiter;

    private final Predicate<String> itemUnmarshallingFilter;

    private final Function<String, String> itemUnmarshallingMapper;

    private final Function<String, String> itemMarshallingMapper;

    @Override
    public Object getBean() {
        return null;
    }

    @Override
    public String getName() {
        return propertyName;
    }

    /**
     * Writes the values, joined in one text, in the settings under their name.
     */
    protected abstract void setProperty(String propertyName, String propertyValue);

    /**
     * @return the values written in the settings under their name, joined in one text, null if there are none
     */
    protected abstract String getProperty(String propertyName);

    /**
     * @return a new observable set read from the store; adding or removing an item of this set writes the whole set
     *   back to the store
     */
    @Override
    public ObservableSet<String> get() {
        final SetChangeListener<String> observer = new SetChangeListener<>() {
            // Safe: the observed set is the ObservableSet<String> this listener is added to
            @SuppressWarnings("unchecked")
            @Override
            public void onChanged(final Change<? extends String> change) {
                PropertiesStringSetProperty.this.set((ObservableSet<String>) change.getSet());
            }
        };
        final String propertyValue = getProperty(propertyName);
        if (propertyValue == null) {
            final ObservableSet<String> result = FXCollections.observableSet(new LinkedHashSet<>(defaultValue));
            result.addListener(observer);
            return result;
        }
        final Set<String> unmarshalledValue = Arrays.stream(propertyValue.split(delimiter)).filter(itemUnmarshallingFilter).map(itemUnmarshallingMapper).collect(Collectors.toCollection(LinkedHashSet::new));
        final ObservableSet<String> result = FXCollections.observableSet(unmarshalledValue);
        result.addListener(observer);
        return result;
    }

    @Override
    public void set(final ObservableSet<String> value) {
        final String marshalledValue = value.stream().map(itemMarshallingMapper).collect(Collectors.joining(delimiter));
        log.info("Set property {} to {}", propertyName, marshalledValue);
        setProperty(propertyName, marshalledValue);
        propertyChangeListener.propertyChange(new PropertyChangeEvent(this, propertyName, null, value));
        fireValueChangedEvent();
    }

}
