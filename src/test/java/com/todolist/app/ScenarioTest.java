package com.todolist.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

/**
 * Runs the whole application with recorded user input and compares the complete
 * console text with the recorded result. The date is fixed at 2027-01-01.
 *
 * <p>In an input file, lines that start with {@code #} are comments. Running the
 * tests with {@code -Dscenarios.record=true} records the current behaviour.
 */
class ScenarioTest {

    private static final Path DIRECTORY = Path.of("src/test/resources/scenarios");
    private static final String ARGUMENTS_PREFIX = "#args: ";
    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2027-01-01T08:00:00Z"), ZoneId.of("Asia/Tehran"));

    @ParameterizedTest
    @ValueSource(strings = {
            "story-01-register",
            "story-02-login",
            "story-03-logout",
            "story-04-create-list",
            "story-05-view-lists",
            "story-06-delete-list",
            "story-07-add-task",
            "story-08-view-tasks",
            "story-09-edit-task",
            "story-10-change-status",
            "story-11-delete-task",
            "story-12-overdue-tasks",
            "ownership"
    })
    void consoleTextMatchesTheRecordedBehaviour(String scenario) throws IOException {
        List<String> input = Files.readAllLines(DIRECTORY.resolve(scenario + ".in.txt"));
        Path expectedFile = DIRECTORY.resolve(scenario + ".out.txt");

        String actual = runApplication(input);

        if (Boolean.getBoolean("scenarios.record")) {
            Files.writeString(expectedFile, actual);
        }
        assertEquals(normalize(Files.readString(expectedFile)), actual);
    }

    private static String runApplication(List<String> input) {
        List<String> arguments = input.stream()
                .filter(line -> line.startsWith(ARGUMENTS_PREFIX))
                .map(line -> line.substring(ARGUMENTS_PREFIX.length()))
                .toList();
        List<String> typedLines = input.stream().filter(line -> !line.startsWith("#")).toList();

        ByteArrayOutputStream console = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(console, true, StandardCharsets.UTF_8);
        Main.run(arguments, new EchoingInput(typedLines, out), out, FIXED_CLOCK);
        return normalize(console.toString(StandardCharsets.UTF_8));
    }

    private static String normalize(String text) {
        return text.replace("\r\n", "\n");
    }

    /** Supplies one line per read and copies it to the output, as a terminal does. */
    private static final class EchoingInput extends InputStream {

        private final Queue<String> lines;
        private final PrintStream out;

        private EchoingInput(List<String> lines, PrintStream out) {
            this.lines = new ArrayDeque<>(lines);
            this.out = out;
        }

        @Override
        public int read() {
            throw new UnsupportedOperationException("The application reads whole lines");
        }

        @Override
        public int read(byte[] buffer, int offset, int length) {
            String line = lines.poll();
            if (line == null) {
                return -1;
            }
            byte[] bytes = (line + "\n").getBytes(StandardCharsets.UTF_8);
            System.arraycopy(bytes, 0, buffer, offset, bytes.length);
            out.println(line);
            return bytes.length;
        }
    }
}
