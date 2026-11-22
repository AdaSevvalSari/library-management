package com.library.exception;

/**
 * Tarih parametresi geçersizse fırlatılır.
 * Örneğin iade tarihinin ödünç alma tarihinden önce olması.
 */
public class InvalidDateException extends LibraryException {

    public InvalidDateException(String message) {
        super(message);
    }
}
