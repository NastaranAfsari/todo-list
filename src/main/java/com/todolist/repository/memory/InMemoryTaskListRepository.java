package com.todolist.repository.memory;

import com.todolist.model.TaskList;
import com.todolist.repository.TaskListRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps task lists in memory until the program ends. */
public class InMemoryTaskListRepository implements TaskListRepository {

    private final Map<Long, TaskList> lists = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return lastId + 1;
    }

    @Override
    public void save(TaskList list) {
        lists.put(list.getId(), list);
        lastId = Math.max(lastId, list.getId());
    }

    @Override
    public Optional<TaskList> findById(long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TaskList> findByOwnerId(long ownerId) {
        return lists.values().stream().filter(list -> list.isOwnedBy(ownerId)).toList();
    }

    @Override
    public void deleteById(long id) {
        lists.remove(id);
    }
}
