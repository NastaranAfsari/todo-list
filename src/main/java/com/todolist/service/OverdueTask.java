package com.todolist.service;

import com.todolist.model.Task;

/** Overdue task together with the name of the list that contains it. */
public record OverdueTask(Task task, String listName) {
}
