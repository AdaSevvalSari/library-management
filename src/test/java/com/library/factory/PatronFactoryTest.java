package com.library.factory;

import com.library.exception.InvalidInputException;
import com.library.model.Patron;
import com.library.model.PatronType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PatronFactoryTest {

    @Test
    void create_studentType_hasStudentBorrowLimit() {
        Patron patron = PatronFactory.create(PatronType.STUDENT, "P1", "Ada");

        assertEquals(3, patron.getBorrowLimit());
    }

    @Test
    void create_studentType_hasStudentDailyFine() {
        Patron patron = PatronFactory.create(PatronType.STUDENT, "P1", "Ada");

        assertEquals(new BigDecimal("1.00"), patron.getDailyFine());
    }

    @Test
    void create_facultyType_hasFacultyBorrowLimit() {
        Patron patron = PatronFactory.create(PatronType.FACULTY, "P2", "Prof. Kaya");

        assertEquals(10, patron.getBorrowLimit());
    }

    @Test
    void create_facultyType_hasFacultyDailyFine() {
        Patron patron = PatronFactory.create(PatronType.FACULTY, "P2", "Prof. Kaya");

        assertEquals(new BigDecimal("0.50"), patron.getDailyFine());
    }

    @Test
    void create_nullType_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> PatronFactory.create(null, "P1", "Ada"));
    }

    @Test
    void create_blankId_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> PatronFactory.create(PatronType.STUDENT, " ", "Ada"));
    }
}
