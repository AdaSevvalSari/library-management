package com.library.exception;

/**
 * Bir materyal için aktif (iade edilmemiş) ödünç kaydı yoksa fırlatılır.
 * Örneğin ödünç verilmemiş bir kitabı iade etmeye çalışmak.
 */
public class LoanNotFoundException extends LibraryException {

    public LoanNotFoundException(String itemId) {
        super("No active loan was found for item '" + itemId + "'.");
    }
}
