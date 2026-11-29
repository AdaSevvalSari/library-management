package com.library.util;

import com.library.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InputValidatorTest {

    @Test
    void requireText_validText_returnsSameText() {
        assertEquals("B1", InputValidator.requireText("B1", "Item id"));
    }

    @Test
    void requireText_nullText_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> InputValidator.requireText(null, "Item id"));
    }

    @Test
    void requireText_blankText_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> InputValidator.requireText("   ", "Item id"));
    }

    @Test
    void requireText_invalidText_messageContainsFieldName() {
        InvalidInputException exception = assertThrows(InvalidInputException.class,
                () -> InputValidator.requireText("", "Item id"));

        assertEquals("Item id must not be empty.", exception.getMessage());
    }

    @Test
    void requireNotNull_validObject_returnsSameObject() {
        LocalDate date = LocalDate.of(2026, 11, 2);

        assertSame(date, InputValidator.requireNotNull(date, "Borrow date"));
    }

    @Test
    void requireNotNull_nullObject_throwsInvalidInputException() {
        InvalidInputException exception = assertThrows(InvalidInputException.class,
                () -> InputValidator.requireNotNull(null, "Borrow date"));

        assertEquals("Borrow date must not be null.", exception.getMessage());
    }
}
