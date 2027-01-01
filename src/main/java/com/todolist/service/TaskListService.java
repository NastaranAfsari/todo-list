package com.todolist.service;

import com.todolist.exception.DomainException;
import com.todolist.exception.NotFoundException;
import com.todolist.model.ListName;
import com.todolist.model.Task;
import com.todolist.model.TaskList;
import com.todolist.repository.TaskListRepository;
import com.todolist.repository.TaskRepository;

import java.util.List;

/** Runs the list use cases of the logged-in user (stories 4 to 6). */
public class TaskListService {

    private final TaskListRepository lists;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;

    public TaskListService(TaskListRepository lists, TaskRepository tasks, CurrentUser currentUser) {
        this.lists = lists;
        this.tasks = tasks;
        this.currentUser = currentUser;
    }

    public long createList(String rawName) {
        long ownerId = currentUser.requireId();
        ListName name = new ListName(rawName);
        boolean nameIsUsed = lists.findByOwnerId(ownerId).stream()
                .anyMatch(list -> list.getName().equals(name));
        if (nameIsUsed) {
            throw new DomainException("فهرستی با این نام از قبل وجود دارد.");
        }
        TaskList list = new TaskList(lists.nextId(), ownerId, name);
        lists.save(list);
        return list.getId();
    }

    public List<ListSummary> getLists() {
        return lists.findByOwnerId(currentUser.requireId()).stream()
                .map(this::summarize)
                .toList();
    }

    public void deleteList(long listId) {
        long userId = currentUser.requireId();
        TaskList list = lists.findById(listId)
                .filter(found -> found.isOwnedBy(userId))
                .orElseThrow(NotFoundException::new);
        if (!tasks.findByListId(list.getId()).isEmpty()) {
            throw new DomainException("فهرست خالی نیست؛ فقط فهرست بدون کار قابل حذف است.");
        }
        lists.deleteById(list.getId());
    }

    private ListSummary summarize(TaskList list) {
        long pendingCount = tasks.findByListId(list.getId()).stream()
                .filter(Task::isPending)
                .count();
        return new ListSummary(list.getId(), list.getName().value(), pendingCount);
    }
}
