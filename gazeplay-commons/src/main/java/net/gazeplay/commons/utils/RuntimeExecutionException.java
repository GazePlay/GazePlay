package net.gazeplay.commons.utils;

import java.util.concurrent.ExecutionException;

/**
 * Unchecked wrapper of an {@link ExecutionException} (failure of a computation run elsewhere, e.g. in a cache).
 */
public class RuntimeExecutionException extends RuntimeException {

    /**
     * Wraps the failure of a task, with a message.
     */
    public RuntimeExecutionException(final String message, final ExecutionException cause) {
        super(message, cause);
    }

    /**
     * Wraps the failure of a task.
     */
    public RuntimeExecutionException(final ExecutionException cause) {
        super(cause);
    }

}
