package com.library.model;

import com.library.exception.InvalidInputException;
import com.library.exception.ItemNotAvailableException;
import com.library.exception.LoanNotFoundException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryItemTest {

    @Test
    void book_loanPeriod_is21Days() {
        assertEquals(21, new Book("B1", "Clean Code").getLoanPeriodDays());
    }

    @Test
    void dvd_loanPeriod_is7Days() {
        assertEquals(7, new Dvd("D1", "Inception").getLoanPeriodDays());
    }

    @Test
    void magazine_loanPeriod_is14Days() {
        assertEquals(14, new Magazine("M1", "National Geographic").getLoanPeriodDays());
    }

    @Test
    void newItem_isAvailable() {
        assertTrue(new Book("B1", "Clean Code").isAvailable());
    }

    @Test
    void constructor_blankId_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Book(" ", "Clean Code"));
    }

    @Test
    void constructor_nullTitle_throwsInvalidInputException() {
        assertThrows(InvalidInputException.class, () -> new Dvd("D1", null));
    }

    @Test
    void markAsBorrowed_availableItem_makesItemUnavailable() {
        LibraryItem item = new Book("B1", "Clean Code");

        item.markAsBorrowed();

        assertFalse(item.isAvailable());
    }

    @Test
    void markAsBorrowed_itemAlreadyOnLoan_throwsItemNotAvailableException() {
        LibraryItem item = new Book("B1", "Clean Code");
        item.markAsBorrowed();

        assertThrows(ItemNotAvailableException.class, item::markAsBorrowed);
    }

    @Test
    void markAsReturned_borrowedItem_makesItemAvailable() {
        LibraryItem item = new Magazine("M1", "National Geographic");
        item.markAsBorrowed();

        item.markAsReturned();

        assertTrue(item.isAvailable());
    }

    @Test
    void markAsReturned_itemNotOnLoan_throwsLoanNotFoundException() {
        LibraryItem item = new Magazine("M1", "National Geographic");

        assertThrows(LoanNotFoundException.class, item::markAsReturned);
    }
}
