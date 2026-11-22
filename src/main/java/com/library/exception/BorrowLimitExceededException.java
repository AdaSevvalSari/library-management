package com.library.exception;

/**
 * Üye, kendi tipine ait ödünç alma limitine ulaştıysa fırlatılır.
 * Limit üye tipine göre değişir (öğrenci / akademisyen).
 */
public class BorrowLimitExceededException extends LibraryException {

    public BorrowLimitExceededException(String patronId, int limit) {
        super("Patron '" + patronId + "' has reached the borrowing limit of " + limit + " items.");
    }
}
