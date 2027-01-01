package com.todolist.service;

import com.todolist.exception.NotFoundException;
import com.todolist.model.Priority;
import com.todolist.model.Task;
import com.todolist.model.TaskList;
import com.todolist.model.TaskStatus;
import com.todolist.model.TaskTitle;
import com.todolist.repository.TaskListRepository;
import com.todolist.repository.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Runs the task use cases of the logged-in user (stories 7 to 12). */
public class TaskService {

    private static final Comparator<OverdueTask> OLDEST_DUE_DATE_FIRST = Comparator
            .comparing((OverdueTask row) -> row.task().getDueDate().orElseThrow())
            .thenComparing(row -> row.task().getId());

    private final TaskRepository tasks;
    private final TaskListRepository lists;
    private final CurrentUser currentUser;
    private final Clock clock;

    public TaskService(TaskRepository tasks, TaskListRepository lists,
                       CurrentUser currentUser, Clock clock) {
        this.tasks = tasks;
        this.lists = lists;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    /** Adds a pending task; {@code dueDate} is {@code null} when the task has none. */
    public long addTask(long listId, String rawTitle, Priority priority, LocalDate dueDate) {
        requireOwnedList(listId);
        TaskTitle title = new TaskTitle(rawTitle);
        Task task = new Task(tasks.nextId(), listId, title, priority, dueDate, today());
        tasks.save(task);
        return task.getId();
    }

    public List<Task> getTasks(long listId) {
        requireOwnedList(listId);
        return tasks.findByListId(listId);
    }

    public Task getTask(long taskId) {
        long userId = currentUser.requireId();
        return tasks.findById(taskId)
                .filter(task -> isListOwnedBy(task.getListId(), userId))
                .orElseThrow(NotFoundException::new);
    }

    /** Replaces all editable values; {@code dueDate} is {@code null} to have none. */
    public void editTask(long taskId, String rawTitle, Priority priority, LocalDate dueDate) {
        Task task = getTask(taskId);
        task.edit(new TaskTitle(rawTitle), priority, dueDate, today());
        tasks.save(task);
    }

    public void changeTaskStatus(long taskId, TaskStatus status) {
        Task task = getTask(taskId);
        task.changeStatus(status);
        tasks.save(task);
    }

    public void deleteTask(long taskId) {
        tasks.deleteById(getTask(taskId).getId());
    }

    public List<OverdueTask> getOverdueTasks() {
        LocalDate today = today();
        List<OverdueTask> result = new ArrayList<>();
        for (TaskList list : lists.findByOwnerId(currentUser.requireId())) {
            for (Task task : tasks.findByListId(list.getId())) {
                if (task.isOverdue(today)) {
                    result.add(new OverdueTask(task, list.getName().value()));
                }
            }
        }
        result.sort(OLDEST_DUE_DATE_FIRST);
        return result;
    }

    private void requireOwnedList(long listId) {
        if (!isListOwnedBy(listId, currentUser.requireId())) {
            throw new NotFoundException();
        }
    }

    private boolean isListOwnedBy(long listId, long userId) {
        return lists.findById(listId).filter(list -> list.isOwnedBy(userId)).isPresent();
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
