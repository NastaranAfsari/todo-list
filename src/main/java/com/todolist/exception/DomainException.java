package com.todolist.exception;

/**
 * Signals that a request was rejected by a rule of the to-do domain.
 * The message is written for the end user.
 */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }
}
