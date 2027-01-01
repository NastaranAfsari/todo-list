package com.todolist.cli;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Reads typed values and prints text. It checks only the form of a value. */
public class Console {

    private final BufferedReader in;
    private final PrintStream out;

    public Console(BufferedReader in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    void print(String line) {
        out.println(line);
    }

    String readText(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                throw new EndOfInputException();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    long readId(String prompt) {
        try {
            return Long.parseLong(readText(prompt).strip());
        } catch (NumberFormatException e) {
            throw new InvalidInputException("شناسه باید یک عدد صحیح باشد.");
        }
    }

    static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.strip());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("تاریخ واردشده معتبر نیست.");
        }
    }
}
