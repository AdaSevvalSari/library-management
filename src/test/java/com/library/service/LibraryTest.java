package com.library.service;

import com.library.exception.BorrowLimitExceededException;
import com.library.exception.DuplicateItemException;
import com.library.exception.DuplicatePatronException;
import com.library.exception.InvalidInputException;
import com.library.exception.ItemNotAvailableException;
import com.library.exception.ItemNotFoundException;
import com.library.exception.LibraryException;
import com.library.exception.PatronNotFoundException;
import com.library.factory.LibraryItemFactory;
import com.library.factory.PatronFactory;
import com.library.model.ItemType;
import com.library.model.Loan;
import com.library.model.Patron;
import com.library.model.PatronType;
import com.library.policy.DailyFineCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
    void borrowItem_anyRuleViolation_canBeCaughtAsLibraryException() {
        assertThrows(LibraryException.class,
                () -> library.borrowItem("X9", "B1", BORROW_DATE));
    }

    // ----- countActiveLoans -----

    @Test
    void countActiveLoans_afterTwoBorrows_returnsTwo() {
        library.borrowItem("S1", "B1", BORROW_DATE);
        library.borrowItem("S1", "D1", BORROW_DATE);

        assertEquals(2, library.countActiveLoans("S1"));
    }

    @Test
    void countActiveLoans_unknownPatron_throwsPatronNotFoundException() {
        assertThrows(PatronNotFoundException.class, () -> library.countActiveLoans("X9"));
    }
}
