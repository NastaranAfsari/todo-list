package com.todolist.exception;

/**
 * Signals that a repository could not complete an operation, for example
 * because its storage was unavailable. It never means "nothing was found".
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
