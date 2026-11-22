package com.library.exception;

/**
 * Aynı id'ye sahip bir üye zaten kayıtlıyken tekrar kaydedilmeye çalışıldığında fırlatılır.
 */
public class DuplicatePatronException extends LibraryException {

    public DuplicatePatronException(String patronId) {
        super("A patron with id '" + patronId + "' is already registered.");
    }
}
