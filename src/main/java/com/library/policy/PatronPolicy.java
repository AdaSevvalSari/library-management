package com.library.policy;

import java.math.BigDecimal;

/**
 * Üye tipine göre değişen kurallar (Strategy pattern).
 *
 * Patron sınıfı "öğrenci mi, akademisyen mi?" diye if/else yazmak yerine
 * bu arayüze sorar. Yeni bir üye tipi için sadece yeni bir policy sınıfı yazılır.
 */
public interface PatronPolicy {

    /**
     * @return üyenin aynı anda ödünç alabileceği en fazla materyal sayısı
     */
    int getBorrowLimit();

    /**
     * @return geciken her gün için kesilecek ceza tutarı
     */
    BigDecimal getDailyFine();
}
