package com.library.policy;

import com.library.model.Loan;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Gecikme cezası hesaplama arayüzü (Strategy pattern).
 *
 * Library sınıfı cezanın nasıl hesaplandığını bilmez, sadece bu arayüzü kullanır.
 * İleride "en fazla 50 TL ceza" gibi farklı bir kural gelirse yeni bir sınıf yazılır,
 * Library değişmez (Open/Closed + Dependency Inversion).
 */
public interface FineCalculator {

    /**
     * @param loan   cezası hesaplanacak ödünç kaydı
     * @param onDate cezanın hesaplanacağı tarih
     * @return ceza tutarı (gecikme yoksa sıfır)
     */
    BigDecimal calculateFine(Loan loan, LocalDate onDate);
}
