package com.todolist.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.todolist.exception.DomainException;
import com.todolist.model.Priority;
import com.todolist.model.TaskStatus;
import com.todolist.model.Username;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.List;

class AccountServiceTest {

    private final ServiceFixture fixture = new ServiceFixture();
    private final AccountService service = fixture.accountService;

    @Test
    void registrationStoresOnlyTheHash() {
        service.register(" sara ", "secret123");

        String stored = fixture.users.findByUsername(new Username("sara")).orElseThrow().getPasswordHash();
        assertNotEquals("secret123", stored);
    }

    @Test
    void invalidRegistrationsAreRejected() {
        service.register("sara", "secret123");

        assertThrows(DomainException.class, () -> service.register(" ", "secret123"));
        assertThrows(DomainException.class, () -> service.register("reza", ""));
        assertThrows(DomainException.class, () -> service.register("reza", "1234567"));
        assertThrows(DomainException.class, () -> service.register(" sara ", "secret123"));
        assertTrue(fixture.users.findByUsername(new Username("reza")).isEmpty());
    }

    @Test
    void passwordWithEightCharactersIsAccepted() {
        service.register("sara", "12345678");
        service.login("sara", "12345678");

        assertEquals("sara", service.getCurrentUsername());
    }

    @Test
    void failedLoginKeepsTheGuestState() {
        service.register("sara", "secret123");

        assertThrows(DomainException.class, () -> service.login("sara", "wrong"));
        assertThrows(DomainException.class, () -> service.login("reza", "secret123"));
        assertFalse(service.isLoggedIn());
    }

    @Test
    void everyListAndTaskOperationNeedsALogin() {
        fixture.loginAs("sara");
        long listId = fixture.taskListService.createList("Course");
        long taskId = fixture.taskService.addTask(listId, "Report", Priority.LOW, null);
        service.logout();

        List<Executable> operations = List.of(
                () -> fixture.taskListService.createList("Home"),
                () -> fixture.taskListService.getLists(),
                () -> fixture.taskListService.deleteList(listId),
                () -> fixture.taskService.addTask(listId, "Review", Priority.LOW, null),
                () -> fixture.taskService.getTasks(listId),
                () -> fixture.taskService.editTask(taskId, "Review", Priority.LOW, null),
                () -> fixture.taskService.changeTaskStatus(taskId, TaskStatus.DONE),
                () -> fixture.taskService.deleteTask(taskId),
                () -> fixture.taskService.getOverdueTasks());

        for (Executable operation : operations) {
            assertThrows(DomainException.class, operation);
        }
        assertEquals(1, fixture.tasks.findByListId(listId).size());
        assertTrue(fixture.tasks.findById(taskId).orElseThrow().isPending());
    }
}
