package com.todolist.cli;

import java.util.List;

/**
 * Shows a list of commands and runs the chosen one. A new command is added by
 * registering another {@link MenuItem}; this class does not change.
 */
class Menu {

    private final Console console;
    private final List<MenuItem> items;

    Menu(Console console, List<MenuItem> items) {
        this.console = console;
        this.items = List.copyOf(items);
    }

    void show(String header) {
        console.print("");
        console.print(header);
        for (MenuItem item : items) {
            console.print(item.key() + ". " + item.title());
        }
        String choice = console.readText("انتخاب شما: ").strip();
        items.stream()
                .filter(item -> item.key().equals(choice))
                .findFirst()
                .orElseThrow(() -> new InvalidInputException("گزینهٔ واردشده معتبر نیست."))
                .action()
                .run();
    }
}
