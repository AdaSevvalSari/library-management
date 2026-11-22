package com.library.exception;

/**
 * Ceza ödemesi geçersizse fırlatılır.
 * Örneğin sıfır/negatif tutar veya borçtan fazla ödeme.
 */
public class InvalidPaymentException extends LibraryException {

    public InvalidPaymentException(String message) {
        super(message);
    }
}
