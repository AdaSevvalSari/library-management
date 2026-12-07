package com.library.model;

import com.library.exception.InvalidDateException;
import com.library.exception.InvalidInputException;
import com.library.exception.LoanNotFoundException;
import com.library.policy.StudentPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanTest {

    // Testlerde sistem saati yerine sabit bir tarih kullanıyoruz.
    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 11, 2);

    private Patron patron;
    private Loan bookLoan;

    @BeforeEach
    void setUp() {
        patron = new Patron("P1", "Ada", new StudentPolicy());
        bookLoan = new Loan(new Book("B1", "Clean Code"), patron, BORROW_DATE);
    }

    @Test
    void constructor_validInput_keepsBorrowDate() {
        assertEquals(BORROW_DATE, bookLoan.getBorrowDate());
    }

    @Test
    void constructor_book_dueDateIs21DaysLater() {
        assertEquals(LocalDate.of(2026, 11, 23), bookLoan.getDueDate());
    }

    @Test
    void constructor_dvd_dueDateIs7DaysLater() {
        Loan dvdLoan = new Loan(new Dvd("D1", "Inception"), patron, BORROW_DATE);

        assertEquals(LocalDate.of(2026, 11, 9), dvdLoan.getDueDate());
    }

    @Test
    void constructor_nullBorrowDate_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> new Loan(new Book("B1", "Clean Code"), patron, null));
    }

    @Test
    void constructor_nullItem_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Loan(null, patron, BORROW_DATE));
    }

    @Test
    void getOverdueDays_onDueDate_returnsZero() {
        assertEquals(0, bookLoan.getOverdueDays(bookLoan.getDueDate()));
    }

    @Test
    void getOverdueDays_threeDaysAfterDueDate_returnsThree() {
        assertEquals(3, bookLoan.getOverdueDays(bookLoan.getDueDate().plusDays(3)));
    }

    @Test
    void getOverdueDays_dateBeforeBorrowDate_throwsInvalidDateException() {
        assertThrows(InvalidDateException.class,
                () -> bookLoan.getOverdueDays(BORROW_DATE.minusDays(1)));
    }

    @Test
    void getOverdueDays_nullDate_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> bookLoan.getOverdueDays(null));
    }

    @Test
    void isOverdue_beforeDueDate_returnsFalse() {
        assertFalse(bookLoan.isOverdue(BORROW_DATE.plusDays(5)));
    }

    @Test
    void isOverdue_afterDueDate_returnsTrue() {
        assertTrue(bookLoan.isOverdue(bookLoan.getDueDate().plusDays(1)));
    }

    @Test
    void isOverdue_dateBeforeBorrowDate_throwsInvalidDateException() {
        assertThrows(InvalidDateException.class,
                () -> bookLoan.isOverdue(BORROW_DATE.minusDays(1)));
    }

    @Test
    void newLoan_isNotReturned() {
        assertFalse(bookLoan.isReturned());
    }

    @Test
    void newLoan_hasNoReturnDate() {
        assertEquals(Optional.empty(), bookLoan.getReturnDate());
    }

    @Test
    void markAsReturned_validDate_closesLoan() {
        bookLoan.markAsReturned(BORROW_DATE.plusDays(10));

        assertTrue(bookLoan.isReturned());
    }

    @Test
    void markAsReturned_validDate_savesReturnDate() {
        LocalDate returnDate = BORROW_DATE.plusDays(10);

        bookLoan.markAsReturned(returnDate);

        assertEquals(Optional.of(returnDate), bookLoan.getReturnDate());
    }

    @Test
    void markAsReturned_dateBeforeBorrowDate_throwsInvalidDateException() {
        assertThrows(InvalidDateException.class,
                () -> bookLoan.markAsReturned(BORROW_DATE.minusDays(1)));
    }

    @Test
    void markAsReturned_alreadyReturned_throwsLoanNotFoundException() {
        bookLoan.markAsReturned(BORROW_DATE.plusDays(3));

        assertThrows(LoanNotFoundException.class,
                () -> bookLoan.markAsReturned(BORROW_DATE.plusDays(4)));
    }
}
