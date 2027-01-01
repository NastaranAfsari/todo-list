package com.todolist.service;

import com.todolist.exception.DomainException;
import com.todolist.model.User;

/** Login state of the running program. */
public class Session implements CurrentUser {

    private User user;

    void open(User loggedInUser) {
        user = loggedInUser;
    }

    void close() {
        user = null;
    }

    boolean isOpen() {
        return user != null;
    }

    User requireUser() {
        if (user == null) {
            throw new DomainException("ابتدا وارد حساب کاربری شوید.");
        }
        return user;
    }

    @Override
    public long requireId() {
        return requireUser().getId();
    }
}
