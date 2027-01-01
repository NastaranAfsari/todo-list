package com.todolist.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.todolist.model.ListName;
import com.todolist.model.TaskList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

/** Behaviour that every {@link TaskListRepository} must have. */
public abstract class TaskListRepositoryContract {

    private static final long SARA = 1;
    private static final long REZA = 2;

    private TaskListRepository repository;

    protected abstract TaskListRepository createRepository();

    @BeforeEach
    void setUp() {
        repository = createRepository();
    }

    @Test
    void savedListIsFoundByIdentifier() {
        long id = save(SARA, "Course");

        assertEquals("Course", repository.findById(id).orElseThrow().getName().value());
    }

    @Test
    void unknownSearchesGiveEmptyResults() {
        assertTrue(repository.findById(99).isEmpty());
        assertTrue(repository.findByOwnerId(SARA).isEmpty());
    }

    @Test
    void listsOfOneOwnerAreOrderedByIdentifier() {
        long first = save(SARA, "Course");
        save(REZA, "Travel");
        long second = save(SARA, "Home");

        List<Long> ids = repository.findByOwnerId(SARA).stream().map(TaskList::getId).toList();

        assertEquals(List.of(first, second), ids);
    }

    @Test
    void deletingAListKeepsTheOthersAndItsIdentifierIsNotReused() {
        long kept = save(SARA, "Course");
        long deleted = save(SARA, "Home");

        repository.deleteById(deleted);
        repository.deleteById(99);

        assertTrue(repository.findById(deleted).isEmpty());
        assertTrue(repository.findById(kept).isPresent());
        assertNotEquals(deleted, repository.nextId());
    }

    private long save(long ownerId, String name) {
        TaskList list = new TaskList(repository.nextId(), ownerId, new ListName(name));
        repository.save(list);
        return list.getId();
    }
}
