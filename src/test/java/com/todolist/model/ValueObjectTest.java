package com.todolist.model;

import com.todolist.exception.DomainException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ValueObjectTest {

    @Test
    void surroundingSpacesAreRemoved() {
        assertEquals("sara", new Username("  sara ").value());
        assertEquals("درس", new ListName(" درس  ").value());
        assertEquals("تمرین", new TaskTitle("  تمرین ").value());
    }

    @Test
    void equalityDependsOnlyOnTheValue() {
        assertEquals(new Username("sara"), new Username(" sara "));
        assertEquals(new ListName("درس"), new ListName(" درس "));
        assertEquals(new TaskTitle("تمرین"), new TaskTitle(" تمرین "));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void blankValuesAreRejected(String value) {
        assertThrows(DomainException.class, () -> new Username(value));
        assertThrows(DomainException.class, () -> new ListName(value));
        assertThrows(DomainException.class, () -> new TaskTitle(value));
    }

    @Test
    void lengthLimitsAreInclusive() {
        assertEquals(40, new ListName("a".repeat(40)).value().length());
        assertEquals(80, new TaskTitle("a".repeat(80)).value().length());
        assertThrows(DomainException.class, () -> new ListName("a".repeat(41)));
        assertThrows(DomainException.class, () -> new TaskTitle("a".repeat(81)));
    }
}
