package com.library.policy;

import com.library.exception.InvalidDateException;
import com.library.exception.InvalidInputException;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Patron;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DailyFineCalculatorTest {

    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 11, 2);

    private final FineCalculator calculator = new DailyFineCalculator();

    private Loan bookLoanFor(PatronPolicy policy) {
        Patron patron = new Patron("P1", "Ada", policy);
        return new Loan(new Book("B1", "Clean Code"), patron, BORROW_DATE);
    }

    @Test
    void calculateFine_returnedOnTime_returnsZero() {
        Loan loan = bookLoanFor(new StudentPolicy());

        assertEquals(new BigDecimal("0.00"), calculator.calculateFine(loan, loan.getDueDate()));
    }

    @Test
    void calculateFine_studentThreeDaysLate_returnsThree() {
        Loan loan = bookLoanFor(new StudentPolicy());

        assertEquals(new BigDecimal("3.00"), calculator.calculateFine(loan, loan.getDueDate().plusDays(3)));
    }

    @Test
    void calculateFine_facultyThreeDaysLate_returnsOneAndHalf() {
        Loan loan = bookLoanFor(new FacultyPolicy());

        assertEquals(new BigDecimal("1.50"), calculator.calculateFine(loan, loan.getDueDate().plusDays(3)));
    }

    @Test
    void calculateFine_nullLoan_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> calculator.calculateFine(null, BORROW_DATE));
    }

    @Test
    void calculateFine_dateBeforeBorrowDate_throwsInvalidDateException() {
        Loan loan = bookLoanFor(new StudentPolicy());

        assertThrows(InvalidDateException.class,
                () -> calculator.calculateFine(loan, BORROW_DATE.minusDays(1)));
    }
}
