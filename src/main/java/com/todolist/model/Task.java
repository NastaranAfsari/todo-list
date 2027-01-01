package com.todolist.model;

import com.todolist.exception.DomainException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** Piece of work that belongs to exactly one task list. */
public class Task {

    private final long id;
    private final long listId;
    private TaskTitle title;
    private Priority priority;
    private LocalDate dueDate;
    private TaskStatus status;

    /**
     * Creates a pending task.
     *
     * @param dueDate the due date, or {@code null} when the task has none
     * @param today   the current date; a due date before it is rejected
     */
    public Task(long id, long listId, TaskTitle title, Priority priority,
                LocalDate dueDate, LocalDate today) {
        requireNotPast(dueDate, today);
        this.id = id;
        this.listId = listId;
        this.title = Objects.requireNonNull(title);
        this.priority = Objects.requireNonNull(priority);
        this.dueDate = dueDate;
        this.status = TaskStatus.PENDING;
    }

    /**
     * Replaces the editable values of a pending task. Every rule is checked
     * before the first assignment, so a rejected edit changes nothing. A due
     * date that stays the same is accepted even if it has already passed.
     */
    public void edit(TaskTitle newTitle, Priority newPriority,
                     LocalDate newDueDate, LocalDate today) {
        if (status == TaskStatus.DONE) {
            throw new DomainException("کار انجام‌شده قابل ویرایش نیست.");
        }
        Objects.requireNonNull(newTitle);
        Objects.requireNonNull(newPriority);
        if (!Objects.equals(newDueDate, dueDate)) {
            requireNotPast(newDueDate, today);
        }
        title = newTitle;
        priority = newPriority;
        dueDate = newDueDate;
    }

    /** Moves the task to the other status; the current status is rejected. */
    public void changeStatus(TaskStatus newStatus) {
        if (Objects.requireNonNull(newStatus) == status) {
            throw new DomainException("کار از قبل در همین وضعیت قرار دارد.");
        }
        status = newStatus;
    }

    public boolean isPending() {
        return status == TaskStatus.PENDING;
    }

    public boolean isOverdue(LocalDate today) {
        return isPending() && dueDate != null && dueDate.isBefore(today);
    }

    public long getId() {
        return id;
    }

    public long getListId() {
        return listId;
    }

    public TaskTitle getTitle() {
        return title;
    }

    public Priority getPriority() {
        return priority;
    }

    public Optional<LocalDate> getDueDate() {
        return Optional.ofNullable(dueDate);
    }

    public TaskStatus getStatus() {
        return status;
    }

    private static void requireNotPast(LocalDate dueDate, LocalDate today) {
        if (dueDate != null && dueDate.isBefore(today)) {
            throw new DomainException("مهلت نمی‌تواند پیش از امروز باشد.");
        }
    }
}
