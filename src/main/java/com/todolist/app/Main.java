package com.todolist.app;

import com.todolist.cli.TodoCli;
import com.todolist.service.TodoService;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;

/** Entry point. Creates the objects of the application and starts the menu. */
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
        TodoService service = new TodoService(clock);
        if (args.contains(DEMO_OPTION)) {
            new DemoData(service, clock).load();
        }
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        new TodoCli(service, reader, out).start();
    }
}
