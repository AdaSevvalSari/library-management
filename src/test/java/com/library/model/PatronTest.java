package com.library.model;

import com.library.exception.InvalidInputException;
import com.library.exception.InvalidPaymentException;
import com.library.policy.FacultyPolicy;
import com.library.policy.StudentPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatronTest {

    private Patron student;

    @BeforeEach
    void setUp() {
        student = new Patron("P1", "Ada", new StudentPolicy());
    }

    @Test
    void constructor_validInput_keepsName() {
        assertEquals("Ada", student.getName());
    }

    @Test
    void constructor_nullPolicy_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Patron("P1", "Ada", null));
    }

    @Test
    void constructor_blankName_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Patron("P1", "", new StudentPolicy()));
    }

    @Test
    void getBorrowLimit_facultyPatron_usesFacultyPolicy() {
        Patron faculty = new Patron("P2", "Prof. Kaya", new FacultyPolicy());

        assertEquals(10, faculty.getBorrowLimit());
    }

    @Test
    void getDailyFine_studentPatron_usesStudentPolicy() {
        assertEquals(new BigDecimal("1.00"), student.getDailyFine());
    }

    @Test
    void newPatron_hasNoUnpaidFine() {
        assertFalse(student.hasUnpaidFine());
    }

    @Test
    void addFine_positiveAmount_increasesFineBalance() {
        student.addFine(new BigDecimal("3.00"));

        assertEquals(new BigDecimal("3.00"), student.getFineBalance());
    }

    @Test
    void addFine_positiveAmount_patronHasUnpaidFine() {
        student.addFine(new BigDecimal("3.00"));

        assertTrue(student.hasUnpaidFine());
    }

    @Test
    void addFine_zeroAmount_keepsBalanceZero() {
        student.addFine(new BigDecimal("0.00"));

        assertFalse(student.hasUnpaidFine());
    }

    @Test
    void addFine_negativeAmount_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> student.addFine(new BigDecimal("-1.00")));
    }

    @Test
    void payFine_partialAmount_decreasesFineBalance() {
        student.addFine(new BigDecimal("5.00"));

        student.payFine(new BigDecimal("2.00"));

        assertEquals(new BigDecimal("3.00"), student.getFineBalance());
    }

    @Test
    void payFine_fullAmount_clearsUnpaidFine() {
        student.addFine(new BigDecimal("5.00"));

        student.payFine(new BigDecimal("5.00"));

        assertFalse(student.hasUnpaidFine());
    }

    @Test
    void payFine_zeroAmount_throwsInvalidPaymentException() {
        student.addFine(new BigDecimal("5.00"));

        assertThrows(InvalidPaymentException.class, () -> student.payFine(BigDecimal.ZERO));
    }

    @Test
    void payFine_nullAmount_throwsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class, () -> student.payFine(null));
    }

    @Test
    void payFine_moreThanBalance_throwsInvalidPaymentException() {
        student.addFine(new BigDecimal("2.00"));

        InvalidPaymentException exception = assertThrows(InvalidPaymentException.class,
                () -> student.payFine(new BigDecimal("5.00")));

        assertEquals("Payment of 5.00 is more than the unpaid fine of 2.00.", exception.getMessage());
    }
}
