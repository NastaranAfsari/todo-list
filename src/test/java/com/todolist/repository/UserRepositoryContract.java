package com.todolist.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.todolist.model.User;
import com.todolist.model.Username;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Behaviour that every {@link UserRepository} must have. */
public abstract class UserRepositoryContract {

    private UserRepository repository;

    protected abstract UserRepository createRepository();

    @BeforeEach
    void setUp() {
        repository = createRepository();
    }

    @Test
    void savedUserIsFoundByUsername() {
        User user = new User(repository.nextId(), new Username("sara"), "hash");

        repository.save(user);

        User found = repository.findByUsername(new Username("sara")).orElseThrow();
        assertEquals(user.getId(), found.getId());
        assertEquals("hash", found.getPasswordHash());
    }

    @Test
    void unknownUsernameGivesAnEmptyResult() {
        assertTrue(repository.findByUsername(new Username("sara")).isEmpty());
    }

    @Test
    void nextIdDiffersFromStoredIdentifiers() {
        long first = repository.nextId();
        repository.save(new User(first, new Username("sara"), "hash"));

        assertNotEquals(first, repository.nextId());
    }
}
