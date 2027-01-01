package com.todolist.service;

/** One-way protection of passwords, defined by the needs of {@link AccountService}. */
public interface PasswordHasher {

    /** Returns a text from which the password cannot be read. */
    String hash(String password);

    /** Tells whether the password belongs to a text returned by {@link #hash}. */
    boolean matches(String password, String hash);
}
