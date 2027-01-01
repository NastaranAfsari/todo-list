package com.todolist.repository;

import com.todolist.exception.DataAccessException;
import com.todolist.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Stores the tasks of all lists.
 *
 * <p>Every method throws {@link DataAccessException} when the storage cannot
 * complete the operation. In that case the stored data stays unchanged.
 */
public interface TaskRepository {

    /**
     * Returns the identifier for the next new task. It differs from the identifier
     * of every task stored so far, including those that were removed.
     */
    long nextId();

    /**
     * Stores a task. A stored task with the same identifier is replaced. A change
     * to a task that was read earlier is guaranteed to be stored only after this
     * method has been called.
     *
     * @param task the task to store, not {@code null}
     */
    void save(Task task);

    /**
     * Finds a task by its identifier.
     *
     * @return the task, or an empty result when the search was completed and no
     *         task has this identifier
     * @throws DataAccessException when the search could not be completed
     */
    Optional<Task> findById(long id);

    /**
     * Finds all tasks of one list, in both statuses.
     *
     * @return the tasks in ascending order of identifier; an empty list when the
     *         search was completed and the list has none; never {@code null}
     * @throws DataAccessException when the search could not be completed
     */
    List<Task> findByListId(long listId);

    /** Removes the task with this identifier. An unknown identifier has no effect. */
    void deleteById(long id);
}
