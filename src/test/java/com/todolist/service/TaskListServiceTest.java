package com.todolist.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.todolist.exception.DomainException;
import com.todolist.exception.NotFoundException;
import com.todolist.model.Priority;
import com.todolist.model.TaskStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

class TaskListServiceTest {

    private final ServiceFixture fixture = new ServiceFixture();
    private final TaskListService service = fixture.taskListService;

    @BeforeEach
    void logIn() {
        fixture.loginAs("sara");
    }

    @Test
    void listNameIsUniquePerUser() {
        service.createList("Course");
        assertThrows(DomainException.class, () -> service.createList(" Course "));

        fixture.loginAs("reza");
        service.createList("Course");

        assertEquals(1, service.getLists().size());
    }

    @Test
    void summaryCountsOnlyPendingTasks() {
        long course = service.createList("Course");
        long home = service.createList("Home");
        long done = fixture.taskService.addTask(course, "Report", Priority.LOW, null);
        fixture.taskService.addTask(course, "Review", Priority.LOW, null);
        fixture.taskService.changeTaskStatus(done, TaskStatus.DONE);

        assertEquals(
                List.of(new ListSummary(course, "Course", 1), new ListSummary(home, "Home", 0)),
                service.getLists());
    }

    @Test
    void onlyAnEmptyListCanBeDeleted() {
        long listId = service.createList("Course");
        long taskId = fixture.taskService.addTask(listId, "Report", Priority.LOW, null);

        assertThrows(DomainException.class, () -> service.deleteList(listId));
        fixture.taskService.changeTaskStatus(taskId, TaskStatus.DONE);
        assertThrows(DomainException.class, () -> service.deleteList(listId));
        fixture.taskService.deleteTask(taskId);
        service.deleteList(listId);

        assertTrue(service.getLists().isEmpty());
    }

    @Test
    void unknownAndForeignListsAreNotFound() {
        long listId = service.createList("Course");
        fixture.loginAs("reza");

        assertThrows(NotFoundException.class, () -> service.deleteList(99));
        assertThrows(NotFoundException.class, () -> service.deleteList(listId));
        assertTrue(fixture.lists.findById(listId).isPresent());
    }
}
