package com.todolist.repository;

import com.todolist.exception.DataAccessException;
import com.todolist.model.TaskList;

import java.util.List;
import java.util.Optional;

/**
 * Stores the task lists of all users. Ownership is a business rule and is
 * checked by the caller.
 *
 * <p>Every method throws {@link DataAccessException} when the storage cannot
 * complete the operation. In that case the stored data stays unchanged.
 */
public interface TaskListRepository {

    /**
     * Returns the identifier for the next new list. It differs from the identifier
     * of every list stored so far, including those that were removed.
     */
    long nextId();

    /**
     * Stores a list. A stored list with the same identifier is replaced.
     *
     * @param list the list to store, not {@code null}
     */
    void save(TaskList list);

    /**
     * Finds a list by its identifier.
     *
     * @return the list, or an empty result when the search was completed and no
     *         list has this identifier
     * @throws DataAccessException when the search could not be completed
     */
    Optional<TaskList> findById(long id);

    /**
     * Finds all lists of one user.
     *
     * @return the lists in ascending order of identifier; an empty list when the
     *         search was completed and the user has none; never {@code null}
     * @throws DataAccessException when the search could not be completed
     */
    List<TaskList> findByOwnerId(long ownerId);

    /** Removes the list with this identifier. An unknown identifier has no effect. */
    void deleteById(long id);
}
