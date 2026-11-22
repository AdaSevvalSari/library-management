package com.library.exception;

/**
 * Aynı id'ye sahip bir materyal zaten kayıtlıyken tekrar eklenmeye çalışıldığında fırlatılır.
 */
public class DuplicateItemException extends LibraryException {

    public DuplicateItemException(String itemId) {
        super("An item with id '" + itemId + "' already exists.");
    }
}
