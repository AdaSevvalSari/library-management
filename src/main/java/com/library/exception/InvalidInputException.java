package com.library.exception;

/**
 * Bir metoda null, boş veya mantıksız bir değer verildiğinde fırlatılır.
 * Örneğin boş bir id veya null bir başlık.
 */
public class InvalidInputException extends LibraryException {

    public InvalidInputException(String message) {
        super(message);
    }
}
