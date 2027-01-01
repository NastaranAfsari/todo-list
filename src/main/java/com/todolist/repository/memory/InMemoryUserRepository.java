package com.todolist.repository.memory;

import com.todolist.model.User;
import com.todolist.model.Username;
import com.todolist.repository.UserRepository;

import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps users in memory until the program ends. */
public class InMemoryUserRepository implements UserRepository {

    private final Map<Long, User> users = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return lastId + 1;
    }

    @Override
    public void save(User user) {
        users.put(user.getId(), user);
        lastId = Math.max(lastId, user.getId());
    }

    @Override
    public Optional<User> findByUsername(Username username) {
        return users.values().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst();
    }
}
