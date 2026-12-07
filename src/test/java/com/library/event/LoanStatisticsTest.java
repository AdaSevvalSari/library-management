package com.library.event;

import com.library.exception.InvalidInputException;
import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Patron;
import com.library.policy.StudentPolicy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoanStatisticsTest {

    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 11, 2);

    private final LoanStatistics statistics = new LoanStatistics();

    private Loan newLoan() {
        Patron patron = new Patron("P1", "Ada", new StudentPolicy());
        return new Loan(new Book("B1", "Clean Code"), patron, BORROW_DATE);
    }

    @Test
    void constructor_newStatistics_totalFinesIsZero() {
        assertEquals(new BigDecimal("0.00"), statistics.getTotalFines());
    }

    @Test
    void onItemBorrowed_validLoan_increasesBorrowCount() {
        statistics.onItemBorrowed(newLoan());

        assertEquals(1, statistics.getBorrowCount());
    }

    @Test
    void onItemBorrowed_nullLoan_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> statistics.onItemBorrowed(null));
    }

    @Test
    void onItemReturned_validLoan_increasesReturnCount() {
        statistics.onItemReturned(newLoan(), new BigDecimal("0.00"));

        assertEquals(1, statistics.getReturnCount());
    }

    @Test
    void onItemReturned_twoFines_addsThemToTotalFines() {
        statistics.onItemReturned(newLoan(), new BigDecimal("2.00"));
        statistics.onItemReturned(newLoan(), new BigDecimal("1.50"));

        assertEquals(new BigDecimal("3.50"), statistics.getTotalFines());
    }

    @Test
    void onItemReturned_nullLoan_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> statistics.onItemReturned(null, new BigDecimal("1.00")));
    }

    @Test
    void onItemReturned_nullFine_throwsInvalidInputException() {
        Loan loan = newLoan();

        assertThrows(InvalidInputException.class, () -> statistics.onItemReturned(loan, null));
    }
}
