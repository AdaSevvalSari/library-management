package com.library.exception;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * Exception hiyerarşisinin ve hata mesajlarının testleri.
 * Exception'ların gerçek işlemlerde fırlatıldığı testler ilgili sınıfların testlerindedir.
 */
class ExceptionHierarchyTest {

    @Test
    void libraryException_isUncheckedException() {
        LibraryException exception = new ItemNotFoundException("B1");

        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void allCustomExceptions_extendLibraryException() {
        assertAll(
                () -> assertInstanceOf(LibraryException.class, new ItemNotFoundException("B1")),
                () -> assertInstanceOf(LibraryException.class, new PatronNotFoundException("P1")),
                () -> assertInstanceOf(LibraryException.class, new LoanNotFoundException("B1")),
                () -> assertInstanceOf(LibraryException.class, new DuplicateItemException("B1")),
                () -> assertInstanceOf(LibraryException.class, new DuplicatePatronException("P1")),
                () -> assertInstanceOf(LibraryException.class, new ItemNotAvailableException("B1")),
                () -> assertInstanceOf(LibraryException.class, new BorrowLimitExceededException("P1", 3)),
                () -> assertInstanceOf(LibraryException.class, new UnpaidFineException("P1", BigDecimal.ONE)),
                () -> assertInstanceOf(LibraryException.class, new InvalidDateException("bad date")),
                () -> assertInstanceOf(LibraryException.class, new InvalidPaymentException("bad payment")),
                () -> assertInstanceOf(LibraryException.class, new InvalidInputException("bad input"))
        );
    }

    @Test
    void itemNotFoundException_messageContainsItemId() {
        assertEquals("Item with id 'B1' was not found.",
                new ItemNotFoundException("B1").getMessage());
    }

    @Test
    void patronNotFoundException_messageContainsPatronId() {
        assertEquals("Patron with id 'P1' was not found.",
                new PatronNotFoundException("P1").getMessage());
    }

    @Test
    void loanNotFoundException_messageContainsItemId() {
        assertEquals("No active loan was found for item 'B1'.",
                new LoanNotFoundException("B1").getMessage());
    }

    @Test
    void duplicateItemException_messageContainsItemId() {
        assertEquals("An item with id 'B1' already exists.",
                new DuplicateItemException("B1").getMessage());
    }

    @Test
    void duplicatePatronException_messageContainsPatronId() {
        assertEquals("A patron with id 'P1' is already registered.",
                new DuplicatePatronException("P1").getMessage());
    }

    @Test
    void itemNotAvailableException_messageContainsItemId() {
        assertEquals("Item 'B1' is already on loan and is not available.",
                new ItemNotAvailableException("B1").getMessage());
    }

    @Test
    void borrowLimitExceededException_messageContainsPatronIdAndLimit() {
        assertEquals("Patron 'P1' has reached the borrowing limit of 3 items.",
                new BorrowLimitExceededException("P1", 3).getMessage());
    }

    @Test
    void unpaidFineException_messageContainsPatronIdAndAmount() {
        assertEquals("Patron 'P1' has an unpaid fine of 2.50 and cannot borrow new items.",
                new UnpaidFineException("P1", new BigDecimal("2.50")).getMessage());
    }

    @Test
    void invalidDateException_keepsGivenMessage() {
        assertEquals("bad date", new InvalidDateException("bad date").getMessage());
    }

    @Test
    void invalidPaymentException_keepsGivenMessage() {
        assertEquals("bad payment", new InvalidPaymentException("bad payment").getMessage());
    }

    @Test
    void invalidInputException_keepsGivenMessage() {
        assertEquals("bad input", new InvalidInputException("bad input").getMessage());
    }
}
