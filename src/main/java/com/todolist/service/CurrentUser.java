package com.todolist.service;

import com.todolist.exception.DomainException;

/** Read-only view of the login state for services that only need the user. */
public interface CurrentUser {

    /**
     * Returns the identifier of the logged-in user.
     *
     * @throws DomainException when nobody is logged in
     */
    long requireId();
}
