package com.todolist.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskStatus;
import com.todolist.model.TaskTitle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

/** Behaviour that every {@link TaskRepository} must have. */
public abstract class TaskRepositoryContract {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 1);

    private TaskRepository repository;

    protected abstract TaskRepository createRepository();

    @BeforeEach
    void setUp() {
        repository = createRepository();
    }

    @Test
    void savedTaskIsFoundByIdentifier() {
        long id = save(1, "Report");

        assertEquals("Report", repository.findById(id).orElseThrow().getTitle().value());
    }

    @Test
    void unknownSearchesGiveEmptyResults() {
        assertTrue(repository.findById(99).isEmpty());
        assertTrue(repository.findByListId(1).isEmpty());
    }

    @Test
    void tasksOfOneListAreOrderedByIdentifier() {
        long first = save(1, "Report");
        save(2, "Shopping");
        long second = save(1, "Review");

        List<Long> ids = repository.findByListId(1).stream().map(Task::getId).toList();

        assertEquals(List.of(first, second), ids);
    }

    @Test
    void savingAChangedTaskKeepsTheOthersUnchanged() {
        long changed = save(1, "Report");
        long other = save(1, "Review");
        Task task = repository.findById(changed).orElseThrow();

        task.changeStatus(TaskStatus.DONE);
        repository.save(task);

        assertFalse(repository.findById(changed).orElseThrow().isPending());
        assertTrue(repository.findById(other).orElseThrow().isPending());
        assertEquals(2, repository.findByListId(1).size());
    }

    @Test
    void deletingATaskKeepsTheOthersAndItsIdentifierIsNotReused() {
        long kept = save(1, "Report");
        long deleted = save(1, "Review");

        repository.deleteById(deleted);
        repository.deleteById(99);

        assertTrue(repository.findById(deleted).isEmpty());
        assertTrue(repository.findById(kept).isPresent());
        assertNotEquals(deleted, repository.nextId());
    }

    private long save(long listId, String title) {
        Task task = new Task(repository.nextId(), listId, new TaskTitle(title),
                Priority.MEDIUM, null, TODAY);
        repository.save(task);
        return task.getId();
    }
}
