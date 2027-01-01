package com.todolist.service;

import com.todolist.repository.memory.InMemoryTaskListRepository;
import com.todolist.repository.memory.InMemoryTaskRepository;
import com.todolist.repository.memory.InMemoryUserRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Services connected to empty in-memory repositories; the date is 2027-01-01. */
class ServiceFixture {

    static final LocalDate TODAY = LocalDate.of(2027, 1, 1);

    final InMemoryUserRepository users = new InMemoryUserRepository();
    final InMemoryTaskListRepository lists = new InMemoryTaskListRepository();
    final InMemoryTaskRepository tasks = new InMemoryTaskRepository();
    final Session session = new Session();

    final AccountService accountService =
            new AccountService(users, new ReversingPasswordHasher(), session);
    final TaskListService taskListService = new TaskListService(lists, tasks, session);
    final TaskService taskService = taskServiceOn(TODAY);

    TaskService taskServiceOn(LocalDate date) {
        Instant noon = date.atTime(12, 0).toInstant(ZoneOffset.UTC);
        return new TaskService(tasks, lists, session, Clock.fixed(noon, ZoneOffset.UTC));
    }

    void loginAs(String username) {
        accountService.register(username, "secret123");
        accountService.login(username, "secret123");
    }

    /** Fast replacement for the real algorithm, which is slow on purpose. */
    private static final class ReversingPasswordHasher implements PasswordHasher {

        @Override
        public String hash(String password) {
            return new StringBuilder(password).reverse().toString();
        }

        @Override
        public boolean matches(String password, String hash) {
            return hash(password).equals(hash);
        }
    }
}
