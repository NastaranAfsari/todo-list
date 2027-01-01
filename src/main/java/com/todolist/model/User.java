package com.todolist.model;

import java.util.Objects;

/** Registered owner of task lists. Only the hash of the password is kept. */
public class User {

    private final long id;
    private final Username username;
    private final String passwordHash;

    public User(long id, Username username, String passwordHash) {
        this.id = id;
        this.username = Objects.requireNonNull(username);
        this.passwordHash = Objects.requireNonNull(passwordHash);
    }

    public long getId() {
        return id;
    }

    public Username getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
