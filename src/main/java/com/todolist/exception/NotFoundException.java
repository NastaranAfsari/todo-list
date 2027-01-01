package com.todolist.exception;

/**
 * Signals that an identifier is unknown or belongs to another user. Both cases
 * have the same message, so the existence of foreign data is not revealed.
 */
public class NotFoundException extends DomainException {

    public NotFoundException() {
        super("مورد یافت نشد");
    }
}
