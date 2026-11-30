package net.gazeplay.gameslocator;

import net.gazeplay.GameSpecSource;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Creates the declarations of the games from their classes, with their constructor without parameters.
 */
public class GameSpecSourceInstantiator {

    /**
     * A class of the catalog of the games that cannot be instantiated (no constructor without parameters, or a failure
     * in it).
     */
    static class GameSpecInstantiationException extends RuntimeException {
        GameSpecInstantiationException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * @return one instance per class
     * @throws GameSpecInstantiationException when a class is not a {@code GameSpecSource} or cannot be created
     */
    public List<GameSpecSource> instantiateGameSpecSources(List<Class> gamesClasses) {
        return gamesClasses
            .stream()
            .map(gameClass -> {
                try {
                    // asSubclass: a class that is not a GameSpecSource fails here (ClassCastException, caught below)
                    final Class<?> typedClass = gameClass;
                    Constructor<? extends GameSpecSource> defaultConstructor =
                        typedClass.asSubclass(GameSpecSource.class).getConstructor();
                    return (GameSpecSource) defaultConstructor.newInstance();
                } catch (
                    NoSuchMethodException |
                        IllegalAccessException |
                        InstantiationException |
                        InvocationTargetException |
                        ClassCastException e) {
                    throw new GameSpecInstantiationException("Failed to create new instance of class " + gameClass, e);
                }
            })
            .collect(Collectors.toList());
    }
}
