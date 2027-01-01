package com.todolist.model;

import com.todolist.exception.DomainException;

/** Name that identifies a user at login. Surrounding spaces are not part of it. */
public record Username(String value) {

    public Username {
        value = value == null ? "" : value.strip();
        if (value.isEmpty()) {
            throw new DomainException("نام کاربری الزامی است.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
