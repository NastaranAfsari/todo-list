package com.todolist.cli;

/** Signals that typed text does not have the expected form, such as a date. */
class InvalidInputException extends RuntimeException {

    InvalidInputException(String message) {
        super(message);
    }
}
