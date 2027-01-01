package com.todolist.model;

import java.util.Objects;

/** Named group of tasks that belongs to exactly one user. */
public class TaskList {

    private final long id;
    private final long ownerId;
    private final ListName name;

    public TaskList(long id, long ownerId, ListName name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = Objects.requireNonNull(name);
    }

    public boolean isOwnedBy(long userId) {
        return ownerId == userId;
    }

    public long getId() {
        return id;
    }

    public long getOwnerId() {
        return ownerId;
    }

    public ListName getName() {
        return name;
    }
}
