package com.todolist.service;

/** Row of the list overview. */
public record ListSummary(long id, String name, long pendingCount) {
}
