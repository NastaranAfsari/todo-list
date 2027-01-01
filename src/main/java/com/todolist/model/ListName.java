package com.todolist.model;

import com.todolist.exception.DomainException;

/** Name of a task list: 1 to 40 characters after surrounding spaces are removed. */
public record ListName(String value) {

    public static final int MAX_LENGTH = 40;

    public ListName {
        value = value == null ? "" : value.strip();
        int length = value.codePointCount(0, value.length());
        if (length < 1 || length > MAX_LENGTH) {
            throw new DomainException("نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
