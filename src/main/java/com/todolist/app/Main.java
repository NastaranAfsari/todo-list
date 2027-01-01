package com.todolist.app;

import com.todolist.cli.AccountCli;
import com.todolist.cli.Console;
import com.todolist.cli.MainCli;
import com.todolist.cli.TaskCli;
import com.todolist.cli.TaskListCli;
import com.todolist.repository.TaskListRepository;
import com.todolist.repository.TaskRepository;
import com.todolist.repository.UserRepository;
import com.todolist.repository.memory.InMemoryTaskListRepository;
import com.todolist.repository.memory.InMemoryTaskRepository;
import com.todolist.repository.memory.InMemoryUserRepository;
import com.todolist.security.Pbkdf2PasswordHasher;
import com.todolist.service.AccountService;
import com.todolist.service.Session;
import com.todolist.service.TaskListService;
import com.todolist.service.TaskService;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;

/**
 * Entry point and composition root. This is the only class that chooses the
 * implementations of the repository interfaces and the password hasher.
 */
public final class Main {

    private static final String DEMO_OPTION = "--demo";

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        run(List.of(args), System.in, out, Clock.systemDefaultZone());
    }

    static void run(List<String> args, InputStream in, PrintStream out, Clock systemClock) {
        AdjustableClock clock = new AdjustableClock(systemClock);
        Session session = new Session();
        UserRepository userRepository = new InMemoryUserRepository();
        TaskListRepository taskListRepository = new InMemoryTaskListRepository();
        TaskRepository taskRepository = new InMemoryTaskRepository();

        AccountService accountService =
                new AccountService(userRepository, new Pbkdf2PasswordHasher(), session);
        TaskListService taskListService =
                new TaskListService(taskListRepository, taskRepository, session);
        TaskService taskService =
                new TaskService(taskRepository, taskListRepository, session, clock);
        if (args.contains(DEMO_OPTION)) {
            new DemoData(accountService, taskListService, taskService, clock).load();
        }

        Console console = new Console(
                new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)), out);
        new MainCli(console,
                new AccountCli(accountService, console),
                new TaskListCli(taskListService, console),
                new TaskCli(taskService, console)).start();
    }
}
