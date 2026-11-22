package com.library.exception;

/**
 * Verilen id ile kayıtlı bir materyal (kitap, DVD, dergi) bulunamadığında fırlatılır.
 */
public class ItemNotFoundException extends LibraryException {

    public ItemNotFoundException(String itemId) {
        super("Item with id '" + itemId + "' was not found.");
    }
}
