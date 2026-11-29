package com.library.util;

import com.library.exception.InvalidInputException;

/**
 * Metot parametrelerini kontrol eden yardımcı sınıf.
 *
 * Aynı null / boş kontrolünü her sınıfta tekrar yazmamak için (DRY) tek yerde toplandı.
 * Sadece static metotları olduğu için nesnesi oluşturulamaz (private constructor).
 */
public final class InputValidator {

    private InputValidator() {
        // Yardımcı sınıf: nesne oluşturulmasını engelliyoruz.
    }

    /**
     * Metnin null, boş veya sadece boşluk olmadığını kontrol eder.
     *
     * @param value     kontrol edilecek metin
     * @param fieldName hata mesajında görünecek alan adı (ör. "Item id")
     * @return geçerliyse aynı metin
     * @throws InvalidInputException metin null veya boşsa
     */
    public static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(fieldName + " must not be empty.");
        }
        return value;
    }

    /**
     * Nesnenin null olmadığını kontrol eder.
     *
     * @param value     kontrol edilecek nesne
     * @param fieldName hata mesajında görünecek alan adı (ör. "Borrow date")
     * @return geçerliyse aynı nesne
     * @throws InvalidInputException nesne null ise
     */
    public static <T> T requireNotNull(T value, String fieldName) {
        if (value == null) {
            throw new InvalidInputException(fieldName + " must not be null.");
        }
        return value;
    }
}
