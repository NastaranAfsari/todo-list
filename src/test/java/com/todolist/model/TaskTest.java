package com.todolist.model;

import com.todolist.exception.DomainException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

class TaskTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 1);
    private static final TaskTitle TITLE = new TaskTitle("Report");

    @Test
    void newTaskIsPending() {
        assertEquals(TaskStatus.PENDING, taskDue(null).getStatus());
    }

    @Test
    void dueDateMayBeTodayButNotEarlier() {
        assertEquals(Optional.of(TODAY), taskDue(TODAY).getDueDate());
        assertThrows(DomainException.class, () -> taskDue(TODAY.minusDays(1)));
    }

    @Test
    void rejectedEditChangesNothing() {
        Task task = taskDue(TODAY);

        assertThrows(DomainException.class, () ->
                task.edit(new TaskTitle("Other"), Priority.HIGH, TODAY.minusDays(1), TODAY));

        assertEquals(TITLE, task.getTitle());
        assertEquals(Priority.LOW, task.getPriority());
        assertEquals(Optional.of(TODAY), task.getDueDate());
    }

    @Test
    void overdueTaskKeepsItsDueDateWhenOnlyTheTitleChanges() {
        Task task = taskDue(TODAY);
        LocalDate nextWeek = TODAY.plusDays(7);

        task.edit(new TaskTitle("Other"), Priority.LOW, TODAY, nextWeek);

        assertEquals("Other", task.getTitle().value());
        assertEquals(Optional.of(TODAY), task.getDueDate());
    }

    @Test
    void completedTaskCannotBeEdited() {
        Task task = taskDue(null);
        task.changeStatus(TaskStatus.DONE);

        assertThrows(DomainException.class, () -> task.edit(TITLE, Priority.HIGH, null, TODAY));
        assertEquals(Priority.LOW, task.getPriority());
    }

    @Test
    void statusChangesInBothDirectionsButNotToTheCurrentOne() {
        Task task = taskDue(null);

        assertThrows(DomainException.class, () -> task.changeStatus(TaskStatus.PENDING));
        task.changeStatus(TaskStatus.DONE);
        assertThrows(DomainException.class, () -> task.changeStatus(TaskStatus.DONE));
        task.changeStatus(TaskStatus.PENDING);

        assertTrue(task.isPending());
    }

    @Test
    void onlyPendingTasksWithAnEarlierDueDateAreOverdue() {
        Task task = taskDue(TODAY);

        assertFalse(task.isOverdue(TODAY));
        assertTrue(task.isOverdue(TODAY.plusDays(1)));
        assertFalse(taskDue(null).isOverdue(TODAY.plusDays(1)));
        task.changeStatus(TaskStatus.DONE);
        assertFalse(task.isOverdue(TODAY.plusDays(1)));
    }

    private static Task taskDue(LocalDate dueDate) {
        return new Task(1, 1, TITLE, Priority.LOW, dueDate, TODAY);
    }
}
