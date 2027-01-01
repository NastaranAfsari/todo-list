package com.todolist.architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/** Checks the allowed direction of dependencies by reading the import statements. */
class LayerDependencyTest {

    private static final Path SOURCES = Path.of("src/main/java/com/todolist");

    @ParameterizedTest(name = "{0} does not depend on {1}")
    @CsvSource({
            "cli, repository",
            "cli, security",
            "service, repository.memory",
            "service, security",
            "service, cli",
            "repository, service",
            "repository, cli",
            "model, service",
            "model, repository",
            "model, cli"
    })
    void layerDoesNotDependOn(String layer, String forbidden) throws IOException {
        String forbiddenImport = "import com.todolist." + forbidden + ".";
        try (Stream<Path> files = Files.walk(SOURCES.resolve(layer))) {
            List<Path> violations = files
                    .filter(file -> file.toString().endsWith(".java"))
                    .filter(file -> contains(file, forbiddenImport))
                    .toList();
            assertEquals(List.of(), violations);
        }
    }

    private static boolean contains(Path file, String text) {
        try {
            return Files.readString(file).contains(text);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + file, e);
        }
    }
}
