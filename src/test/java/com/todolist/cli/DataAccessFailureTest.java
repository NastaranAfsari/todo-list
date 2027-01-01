package com.todolist.cli;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.todolist.exception.DataAccessException;
import com.todolist.model.TaskList;
import com.todolist.repository.TaskRepository;
import com.todolist.repository.memory.InMemoryTaskListRepository;
import com.todolist.repository.memory.InMemoryTaskRepository;
import com.todolist.repository.memory.InMemoryUserRepository;
import com.todolist.security.Pbkdf2PasswordHasher;
import com.todolist.service.AccountService;
import com.todolist.service.Session;
import com.todolist.service.TaskListService;
import com.todolist.service.TaskService;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;

/** An unavailable storage must not look like an empty search result. */
class DataAccessFailureTest {

    private static final String REGISTER_LOG_IN_AND_SHOW_LISTS =
            "1\nsara\nsecret123\n2\nsara\nsecret123\n2\n0\n";

    @Test
    void failureHasItsOwnMessageAndTheProgramContinues() {
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        Console console = new Console(
                new BufferedReader(new StringReader(REGISTER_LOG_IN_AND_SHOW_LISTS)),
                new PrintStream(text, true, StandardCharsets.UTF_8));

        createCli(console).start();

        String output = text.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("دسترسی به داده‌ها ممکن نیست"));
        assertFalse(output.contains("هنوز فهرستی ندارید"));
        assertTrue(output.stripTrailing().endsWith("پایان برنامه."));
    }

    private static MainCli createCli(Console console) {
        Session session = new Session();
        UnavailableTaskListRepository lists = new UnavailableTaskListRepository();
        TaskRepository tasks = new InMemoryTaskRepository();
        AccountService accountService = new AccountService(
                new InMemoryUserRepository(), new Pbkdf2PasswordHasher(), session);
        return new MainCli(console,
                new AccountCli(accountService, console),
                new TaskListCli(new TaskListService(lists, tasks, session), console),
                new TaskCli(new TaskService(tasks, lists, session, Clock.systemUTC()), console));
    }

    private static final class UnavailableTaskListRepository extends InMemoryTaskListRepository {

        @Override
        public List<TaskList> findByOwnerId(long ownerId) {
            throw new DataAccessException("Storage is unavailable", null);
        }
    }
}
