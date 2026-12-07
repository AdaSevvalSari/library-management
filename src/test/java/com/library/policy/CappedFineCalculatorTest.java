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

class CappedFineCalculatorTest {

    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 11, 2);
    private static final BigDecimal MAX_FINE = new BigDecimal("5.00");

    // Gerçek günlük hesaplayıcıyı 5.00 üst sınırla sarıyoruz.
    private final FineCalculator calculator = new CappedFineCalculator(new DailyFineCalculator(), MAX_FINE);

    private Loan studentBookLoan() {
        Patron patron = new Patron("P1", "Ada", new StudentPolicy());
        return new Loan(new Book("B1", "Clean Code"), patron, BORROW_DATE);
    }

    @Test
    void calculateFine_fineBelowMax_returnsNormalFine() {
        Loan loan = studentBookLoan();

        assertEquals(new BigDecimal("3.00"), calculator.calculateFine(loan, loan.getDueDate().plusDays(3)));
    }

    @Test
    void calculateFine_fineAboveMax_returnsMaxFine() {
        Loan loan = studentBookLoan();

        assertEquals(MAX_FINE, calculator.calculateFine(loan, loan.getDueDate().plusDays(10)));
    }

    @Test
    void calculateFine_dateBeforeBorrowDate_throwsInvalidDateException() {
        Loan loan = studentBookLoan();

        assertThrows(InvalidDateException.class,
                () -> calculator.calculateFine(loan, BORROW_DATE.minusDays(1)));
    }

    @Test
    void constructor_nullWrappedCalculator_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new CappedFineCalculator(null, MAX_FINE));
    }

    @Test
    void constructor_nullMaxFine_throwsInvalidInputException() {
        FineCalculator daily = new DailyFineCalculator();

        assertThrows(InvalidInputException.class, () -> new CappedFineCalculator(daily, null));
    }

    @Test
    void constructor_negativeMaxFine_throwsInvalidInputException() {
        FineCalculator daily = new DailyFineCalculator();
        BigDecimal negative = new BigDecimal("-1.00");

        assertThrows(InvalidInputException.class, () -> new CappedFineCalculator(daily, negative));
    }
}
