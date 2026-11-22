package com.library.exception;

/**
 * Verilen id ile kayıtlı bir üye (öğrenci, akademisyen) bulunamadığında fırlatılır.
 */
public class PatronNotFoundException extends LibraryException {

    public PatronNotFoundException(String patronId) {
        super("Patron with id '" + patronId + "' was not found.");
    }
}
