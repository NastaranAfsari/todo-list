package com.todolist.repository;

import com.todolist.exception.DataAccessException;
import com.todolist.model.User;
import com.todolist.model.Username;

import java.util.Optional;

/**
 * Stores the registered users.
 *
 * <p>Every method throws {@link DataAccessException} when the storage cannot
 * complete the operation. In that case the stored data stays unchanged.
 */
public interface UserRepository {

    /**
     * Returns the identifier for the next new user. It differs from the identifier
     * of every user stored so far.
     */
    long nextId();

    /**
     * Stores a user. A stored user with the same identifier is replaced.
     *
     * @param user the user to store, not {@code null}
     */
    void save(User user);

    /**
     * Finds the user with exactly this username.
     *
     * @return the user, or an empty result when the search was completed and no
     *         user has this name
     * @throws DataAccessException when the search could not be completed
     */
    Optional<User> findByUsername(Username username);
}
