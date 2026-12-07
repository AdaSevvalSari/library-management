package com.library.service;

import com.library.event.LoanStatistics;
import com.library.exception.BorrowLimitExceededException;
import com.library.exception.DuplicateItemException;
import com.library.exception.DuplicatePatronException;
import com.library.exception.InvalidDateException;
import com.library.exception.InvalidInputException;
import com.library.exception.InvalidPaymentException;
import com.library.exception.ItemNotAvailableException;
import com.library.exception.ItemNotFoundException;
import com.library.exception.LibraryException;
import com.library.exception.LoanNotFoundException;
import com.library.exception.PatronNotFoundException;
import com.library.exception.UnpaidFineException;
import com.library.factory.LibraryItemFactory;
import com.library.factory.PatronFactory;
import com.library.model.ItemType;
import com.library.model.Loan;
import com.library.model.Patron;
import com.library.model.PatronType;
import com.library.policy.CappedFineCalculator;
import com.library.policy.DailyFineCalculator;
import com.library.policy.FineCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryTest {

    // Sistem saati okunmaz: tüm tarihler testte sabit verilir.
    private static final LocalDate BORROW_DATE = LocalDate.of(2026, 11, 2);
    private static final LocalDate BOOK_DUE_DATE = BORROW_DATE.plusDays(21);

    private Library library;
    private Patron student;
    private Patron faculty;

    @BeforeEach
    void setUp() {
        library = new Library(new DailyFineCalculator());

        student = PatronFactory.create(PatronType.STUDENT, "S1", "Ada");
        faculty = PatronFactory.create(PatronType.FACULTY, "F1", "Prof. Kaya");
        library.registerPatron(student);
        library.registerPatron(faculty);

        library.addItem(LibraryItemFactory.create(ItemType.BOOK, "B1", "Clean Code"));
        library.addItem(LibraryItemFactory.create(ItemType.BOOK, "B2", "Effective Java"));
        library.addItem(LibraryItemFactory.create(ItemType.DVD, "D1", "Inception"));
        library.addItem(LibraryItemFactory.create(ItemType.MAGAZINE, "M1", "Time"));
    }

    // ----- constructor -----

    @Test
    void constructor_nullFineCalculator_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Library(null));
    }

    // ----- addItem -----

    @Test
    void addItem_newItem_itemCanBeBorrowed() {
        library.addItem(LibraryItemFactory.create(ItemType.DVD, "D2", "Interstellar"));

        Loan loan = library.borrowItem("S1", "D2", BORROW_DATE);

        assertEquals("D2", loan.getItem().getId());
    }

    @Test
    void addItem_sameIdTwice_throwsDuplicateItemException() {
        assertThrows(DuplicateItemException.class,
                () -> library.addItem(LibraryItemFactory.create(ItemType.BOOK, "B1", "Another Book")));
    }

    @Test
    void addItem_nullItem_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.addItem(null));
    }

    // ----- registerPatron -----

    @Test
    void registerPatron_newPatron_patronCanBorrow() {
        library.registerPatron(PatronFactory.create(PatronType.STUDENT, "S2", "Mert"));

        Loan loan = library.borrowItem("S2", "B1", BORROW_DATE);

        assertEquals("S2", loan.getPatron().getId());
    }

    @Test
    void registerPatron_sameIdTwice_throwsDuplicatePatronException() {
        assertThrows(DuplicatePatronException.class,
                () -> library.registerPatron(PatronFactory.create(PatronType.FACULTY, "S1", "Someone")));
    }

    @Test
    void registerPatron_nullPatron_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.registerPatron(null));
    }

    // ----- borrowItem -----

    @Test
    void borrowItem_availableItem_returnsLoanWithCorrectDueDate() {
        Loan loan = library.borrowItem("S1", "B1", BORROW_DATE);

        assertEquals(BOOK_DUE_DATE, loan.getDueDate());
    }

    @Test
    void borrowItem_availableItem_makesItemUnavailable() {
        Loan loan = library.borrowItem("S1", "B1", BORROW_DATE);

        assertFalse(loan.getItem().isAvailable());
    }

    @Test
    void borrowItem_itemAlreadyOnLoan_throwsItemNotAvailableException() {
        library.borrowItem("S1", "B1", BORROW_DATE);

        assertThrows(ItemNotAvailableException.class,
                () -> library.borrowItem("F1", "B1", BORROW_DATE));
    }

    @Test
    void borrowItem_unknownPatron_throwsPatronNotFoundException() {
        assertThrows(PatronNotFoundException.class,
                () -> library.borrowItem("X9", "B1", BORROW_DATE));
    }

    @Test
    void borrowItem_unknownItem_throwsItemNotFoundException() {
        assertThrows(ItemNotFoundException.class,
                () -> library.borrowItem("S1", "X9", BORROW_DATE));
    }

    @Test
    void borrowItem_blankPatronId_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> library.borrowItem(" ", "B1", BORROW_DATE));
    }

    @Test
    void borrowItem_nullItemId_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> library.borrowItem("S1", null, BORROW_DATE));
    }

    @Test
    void borrowItem_nullDate_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> library.borrowItem("S1", "B1", null));
    }

    @Test
    void borrowItem_studentOverLimitOfThree_throwsBorrowLimitExceededException() {
        library.borrowItem("S1", "B1", BORROW_DATE);
        library.borrowItem("S1", "B2", BORROW_DATE);
        library.borrowItem("S1", "D1", BORROW_DATE);

        assertThrows(BorrowLimitExceededException.class,
                () -> library.borrowItem("S1", "M1", BORROW_DATE));
    }

    @Test
    void borrowItem_facultyFourthItem_isAllowed() {
        library.borrowItem("F1", "B1", BORROW_DATE);
        library.borrowItem("F1", "B2", BORROW_DATE);
        library.borrowItem("F1", "D1", BORROW_DATE);

        library.borrowItem("F1", "M1", BORROW_DATE);

        assertEquals(4, library.countActiveLoans("F1"));
    }

    @Test
    void borrowItem_patronWithUnpaidFine_throwsUnpaidFineException() {
        library.borrowItem("S1", "B1", BORROW_DATE);
        library.returnItem("B1", BOOK_DUE_DATE.plusDays(2));

        assertThrows(UnpaidFineException.class,
                () -> library.borrowItem("S1", "B2", BOOK_DUE_DATE.plusDays(2)));
    }

    @Test
    void borrowItem_anyRuleViolation_canBeCaughtAsLibraryException() {
        assertThrows(LibraryException.class,
                () -> library.borrowItem("X9", "B1", BORROW_DATE));
    }

    // ----- returnItem -----

    @Test
    void returnItem_onTime_returnsZeroFine() {
        library.borrowItem("S1", "B1", BORROW_DATE);

        BigDecimal fine = library.returnItem("B1", BOOK_DUE_DATE);

        assertEquals(new BigDecimal("0.00"), fine);
    }

    @Test
    void returnItem_studentThreeDaysLate_returnsFineOfThree() {
        library.borrowItem("S1", "B1", BORROW_DATE);

        BigDecimal fine = library.returnItem("B1", BOOK_DUE_DATE.plusDays(3));

        assertEquals(new BigDecimal("3.00"), fine);
    }

    @Test
    void returnItem_facultyThreeDaysLate_returnsFineOfOneAndHalf() {
        library.borrowItem("F1", "B1", BORROW_DATE);

        BigDecimal fine = library.returnItem("B1", BOOK_DUE_DATE.plusDays(3));

        assertEquals(new BigDecimal("1.50"), fine);
    }

    @Test
    void returnItem_late_addsFineToPatronBalance() {
        library.borrowItem("S1", "B1", BORROW_DATE);

        library.returnItem("B1", BOOK_DUE_DATE.plusDays(3));

        assertEquals(new BigDecimal("3.00"), student.getFineBalance());
    }

    @Test
    void returnItem_borrowedItem_makesItemAvailableAgain() {
        Loan loan = library.borrowItem("S1", "B1", BORROW_DATE);

        library.returnItem("B1", BOOK_DUE_DATE);

        assertTrue(loan.getItem().isAvailable());
    }

    @Test
    void returnItem_dvdLoan_usesSevenDayLoanPeriod() {
        library.borrowItem("S1", "D1", BORROW_DATE);

        BigDecimal fine = library.returnItem("D1", BORROW_DATE.plusDays(10));

        assertEquals(new BigDecimal("3.00"), fine);
    }

    @Test
    void returnItem_usesInjectedFineCalculator() {
        // Gerçek hesaplayıcı yerine sabit 9.99 döndüren sahte bir hesaplayıcı veriyoruz.
        Library libraryWithFakeCalculator = new Library((loan, date) -> new BigDecimal("9.99"));
        libraryWithFakeCalculator.registerPatron(PatronFactory.create(PatronType.STUDENT, "S1", "Ada"));
        libraryWithFakeCalculator.addItem(LibraryItemFactory.create(ItemType.BOOK, "B1", "Clean Code"));
        libraryWithFakeCalculator.borrowItem("S1", "B1", BORROW_DATE);

        BigDecimal fine = libraryWithFakeCalculator.returnItem("B1", BORROW_DATE);

        assertEquals(new BigDecimal("9.99"), fine);
    }

    @Test
    void returnItem_itemBorrowedAgain_usesNewLoanNotOldOne() {
        // İlk ödünç: öğrenci zamanında iade ediyor.
        library.borrowItem("S1", "B1", BORROW_DATE);
        library.returnItem("B1", BORROW_DATE.plusDays(1));
        // İkinci ödünç: akademisyen aynı kitabı alıp 2 gün geç iade ediyor.
        LocalDate secondBorrowDate = BORROW_DATE.plusDays(2);
        library.borrowItem("F1", "B1", secondBorrowDate);

        BigDecimal fine = library.returnItem("B1", secondBorrowDate.plusDays(21 + 2));

        assertEquals(new BigDecimal("1.00"), fine);
    }

    @Test
    void returnItem_itemNotOnLoan_throwsLoanNotFoundException() {
        assertThrows(LoanNotFoundException.class,
                () -> library.returnItem("B1", BORROW_DATE));
    }

    @Test
    void returnItem_blankItemId_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> library.returnItem("", BORROW_DATE));
    }

    @Test
    void returnItem_nullDate_throwsInvalidInputException() {
        library.borrowItem("S1", "B1", BORROW_DATE);

        assertThrows(InvalidInputException.class,
                () -> library.returnItem("B1", null));
    }

    @Test
    void returnItem_dateBeforeBorrowDate_throwsInvalidDateException() {
        library.borrowItem("S1", "B1", BORROW_DATE);

        assertThrows(InvalidDateException.class,
                () -> library.returnItem("B1", BORROW_DATE.minusDays(1)));
    }

    // ----- calculateOverdueFine -----

    @Test
    void calculateOverdueFine_fiveDaysLate_returnsFineOfFive() {
        library.borrowItem("S1", "B1", BORROW_DATE);

        BigDecimal fine = library.calculateOverdueFine("B1", BOOK_DUE_DATE.plusDays(5));

        assertEquals(new BigDecimal("5.00"), fine);
    }

    @Test
    void calculateOverdueFine_lateItem_doesNotChangePatronBalance() {
        library.borrowItem("S1", "B1", BORROW_DATE);

        library.calculateOverdueFine("B1", BOOK_DUE_DATE.plusDays(5));

        assertFalse(student.hasUnpaidFine());
    }

    @Test
    void calculateOverdueFine_itemNotOnLoan_throwsLoanNotFoundException() {
        assertThrows(LoanNotFoundException.class,
                () -> library.calculateOverdueFine("B1", BORROW_DATE));
    }

    @Test
    void calculateOverdueFine_dateBeforeBorrowDate_throwsInvalidDateException() {
        library.borrowItem("S1", "B1", BORROW_DATE);

        assertThrows(InvalidDateException.class,
                () -> library.calculateOverdueFine("B1", BORROW_DATE.minusDays(1)));
    }

    // ----- payFine -----

    @Test
    void payFine_fullAmount_patronCanBorrowAgain() {
        library.borrowItem("S1", "B1", BORROW_DATE);
        library.returnItem("B1", BOOK_DUE_DATE.plusDays(3));

        library.payFine("S1", new BigDecimal("3.00"));

        Loan newLoan = library.borrowItem("S1", "B2", BOOK_DUE_DATE.plusDays(3));
        assertSame(student, newLoan.getPatron());
    }

    @Test
    void payFine_partialAmount_leavesRemainingBalance() {
        library.borrowItem("S1", "B1", BORROW_DATE);
        library.returnItem("B1", BOOK_DUE_DATE.plusDays(3));

        library.payFine("S1", new BigDecimal("1.00"));

        assertEquals(new BigDecimal("2.00"), student.getFineBalance());
    }

    @Test
    void payFine_unknownPatron_throwsPatronNotFoundException() {
        assertThrows(PatronNotFoundException.class,
                () -> library.payFine("X9", new BigDecimal("1.00")));
    }

    @Test
    void payFine_nullPatronId_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class,
                () -> library.payFine(null, new BigDecimal("1.00")));
    }

    @Test
    void payFine_patronWithoutFine_throwsInvalidPaymentException() {
        assertThrows(InvalidPaymentException.class,
                () -> library.payFine("S1", new BigDecimal("1.00")));
    }

    // ----- countActiveLoans -----

    @Test
    void countActiveLoans_afterTwoBorrows_returnsTwo() {
        library.borrowItem("S1", "B1", BORROW_DATE);
        library.borrowItem("S1", "D1", BORROW_DATE);

        assertEquals(2, library.countActiveLoans("S1"));
    }

    @Test
    void countActiveLoans_afterReturn_decreases() {
        library.borrowItem("S1", "B1", BORROW_DATE);
        library.borrowItem("S1", "D1", BORROW_DATE);

        library.returnItem("B1", BORROW_DATE.plusDays(1));

        assertEquals(1, library.countActiveLoans("S1"));
    }

    @Test
    void countActiveLoans_unknownPatron_throwsPatronNotFoundException() {
        assertThrows(PatronNotFoundException.class, () -> library.countActiveLoans("X9"));
    }

    // ----- addListener (Observer) -----

    @Test
    void addListener_nullListener_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> library.addListener(null));
    }

    @Test
    void borrowItem_withListener_listenerIsNotified() {
        LoanStatistics statistics = new LoanStatistics();
        library.addListener(statistics);

        library.borrowItem("S1", "B1", BORROW_DATE);

        assertEquals(1, statistics.getBorrowCount());
    }

    @Test
    void borrowItem_failedBorrow_listenerIsNotNotified() {
        LoanStatistics statistics = new LoanStatistics();
        library.addListener(statistics);

        assertThrows(ItemNotFoundException.class, () -> library.borrowItem("S1", "X9", BORROW_DATE));

        assertEquals(0, statistics.getBorrowCount());
    }

    @Test
    void returnItem_withListener_listenerGetsTheFine() {
        LoanStatistics statistics = new LoanStatistics();
        library.addListener(statistics);
        library.borrowItem("S1", "B1", BORROW_DATE);

        library.returnItem("B1", BOOK_DUE_DATE.plusDays(3));

        assertEquals(new BigDecimal("3.00"), statistics.getTotalFines());
    }

    @Test
    void borrowItem_twoListeners_bothAreNotified() {
        LoanStatistics first = new LoanStatistics();
        LoanStatistics second = new LoanStatistics();
        library.addListener(first);
        library.addListener(second);

        library.borrowItem("S1", "B1", BORROW_DATE);

        // İki dinleyici de 1 kez haber aldıysa toplam 2 olur.
        assertEquals(2, first.getBorrowCount() + second.getBorrowCount());
    }

    // ----- CappedFineCalculator ile Library (Decorator) -----

    @Test
    void returnItem_cappedFineCalculator_fineIsNotMoreThanMax() {
        FineCalculator capped = new CappedFineCalculator(new DailyFineCalculator(), new BigDecimal("5.00"));
        Library cappedLibrary = new Library(capped);
        cappedLibrary.registerPatron(PatronFactory.create(PatronType.STUDENT, "S1", "Ada"));
        cappedLibrary.addItem(LibraryItemFactory.create(ItemType.BOOK, "B1", "Clean Code"));
        cappedLibrary.borrowItem("S1", "B1", BORROW_DATE);

        BigDecimal fine = cappedLibrary.returnItem("B1", BOOK_DUE_DATE.plusDays(10));

        assertEquals(new BigDecimal("5.00"), fine);
    }
}
