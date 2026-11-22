package com.library.exception;

/**
 * Kütüphane sistemindeki tüm özel exception'ların ortak atası.
 *
 * Unchecked (RuntimeException) seçildi: bu hatalar iş kuralı ihlalleridir
 * (ör. limit aşımı, bulunamayan kayıt) ve çağıran kod genelde bunları
 * o anda düzeltemez. Böylece metot imzaları "throws" ile kirlenmez.
 *
 * Sınıf abstract: doğrudan fırlatılmaz, her hata kendi özel alt sınıfıyla
 * fırlatılır. Ama tüm hatalar tek bir catch (LibraryException e) ile yakalanabilir.
 */
public abstract class LibraryException extends RuntimeException {

    protected LibraryException(String message) {
        super(message);
    }
}
