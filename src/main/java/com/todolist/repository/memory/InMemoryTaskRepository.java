package com.todolist.repository.memory;

import com.todolist.model.Task;
import com.todolist.repository.TaskRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps tasks in memory until the program ends. */
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Long, Task> tasks = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return lastId + 1;
    }

    @Override
    public void save(Task task) {
        tasks.put(task.getId(), task);
        lastId = Math.max(lastId, task.getId());
    }

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findByListId(long listId) {
        return tasks.values().stream().filter(task -> task.getListId() == listId).toList();
    }

    @Override
    public void deleteById(long id) {
        tasks.remove(id);
    }
}
