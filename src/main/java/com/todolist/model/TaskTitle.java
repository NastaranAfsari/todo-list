package com.todolist.model;

import com.todolist.exception.DomainException;

/** Title of a task: 1 to 80 characters after surrounding spaces are removed. */
public record TaskTitle(String value) {

    public static final int MAX_LENGTH = 80;

    public TaskTitle {
        value = value == null ? "" : value.strip();
        int length = value.codePointCount(0, value.length());
        if (length < 1 || length > MAX_LENGTH) {
            throw new DomainException("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
