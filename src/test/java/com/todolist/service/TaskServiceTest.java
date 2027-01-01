package com.todolist.service;

import static com.todolist.service.ServiceFixture.TODAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.todolist.exception.DomainException;
import com.todolist.exception.NotFoundException;
import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.util.List;
import java.util.Optional;

class TaskServiceTest {

    private final ServiceFixture fixture = new ServiceFixture();
    private final TaskService service = fixture.taskService;
    private long listId;

    @BeforeEach
    void createListOfSara() {
        fixture.loginAs("sara");
        listId = fixture.taskListService.createList("Course");
    }

    @Test
    void rejectedTaskIsNotStored() {
        assertThrows(DomainException.class, () -> service.addTask(listId, " ", Priority.LOW, null));
        assertThrows(DomainException.class,
                () -> service.addTask(listId, "Report", Priority.LOW, TODAY.minusDays(1)));

        assertTrue(service.getTasks(listId).isEmpty());
    }

    @Test
    void equalTitlesAreAllowed() {
        service.addTask(listId, "Report", Priority.LOW, null);
        service.addTask(listId, "Report", Priority.LOW, null);

        assertEquals(2, service.getTasks(listId).size());
    }

    @Test
    void editStoresAllNewValuesAndCanRemoveTheDueDate() {
        long taskId = service.addTask(listId, "Report", Priority.LOW, TODAY);

        service.editTask(taskId, " Final report ", Priority.HIGH, null);

        Task task = service.getTask(taskId);
        assertEquals("Final report", task.getTitle().value());
        assertEquals(Priority.HIGH, task.getPriority());
        assertEquals(Optional.empty(), task.getDueDate());
    }

    @Test
    void completedTaskCanBeDeleted() {
        long taskId = service.addTask(listId, "Report", Priority.LOW, null);
        service.changeTaskStatus(taskId, TaskStatus.DONE);

        service.deleteTask(taskId);

        assertTrue(service.getTasks(listId).isEmpty());
    }

    @Test
    void unknownAndForeignIdentifiersAreNotFound() {
        long taskId = service.addTask(listId, "Report", Priority.LOW, null);
        fixture.loginAs("reza");

        List<Executable> operations = List.of(
                () -> service.addTask(listId, "Review", Priority.LOW, null),
                () -> service.addTask(99, "Review", Priority.LOW, null),
                () -> service.getTasks(listId),
                () -> service.getTasks(99),
                () -> service.editTask(taskId, "Review", Priority.LOW, null),
                () -> service.changeTaskStatus(taskId, TaskStatus.DONE),
                () -> service.deleteTask(taskId),
                () -> service.deleteTask(99));

        for (Executable operation : operations) {
            assertThrows(NotFoundException.class, operation);
        }
        Task task = fixture.tasks.findById(taskId).orElseThrow();
        assertEquals("Report", task.getTitle().value());
        assertTrue(task.isPending());
        assertEquals(1, fixture.tasks.findByListId(listId).size());
    }

    @Test
    void overdueTasksAreOrderedByDueDateAndThenByIdentifier() {
        long home = fixture.taskListService.createList("Home");
        long inHome = service.addTask(home, "Bill", Priority.LOW, TODAY.plusDays(2));
        long inCourse = service.addTask(listId, "Report", Priority.LOW, TODAY.plusDays(2));
        long oldest = service.addTask(listId, "Exercise", Priority.LOW, TODAY.plusDays(1));
        long done = service.addTask(listId, "Reading", Priority.LOW, TODAY.plusDays(1));
        service.changeTaskStatus(done, TaskStatus.DONE);
        service.addTask(listId, "Due today", Priority.LOW, TODAY.plusDays(3));
        service.addTask(listId, "No due date", Priority.LOW, null);

        List<OverdueTask> overdue = fixture.taskServiceOn(TODAY.plusDays(3)).getOverdueTasks();

        assertEquals(List.of(oldest, inHome, inCourse),
                overdue.stream().map(row -> row.task().getId()).toList());
        assertEquals(List.of("Course", "Home", "Course"),
                overdue.stream().map(OverdueTask::listName).toList());
    }

    @Test
    void overdueTasksOfOtherUsersAreHidden() {
        service.addTask(listId, "Report", Priority.LOW, TODAY);
        fixture.loginAs("reza");

        assertTrue(fixture.taskServiceOn(TODAY.plusDays(1)).getOverdueTasks().isEmpty());
    }
}
