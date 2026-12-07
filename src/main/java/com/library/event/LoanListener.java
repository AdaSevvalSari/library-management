package com.library.event;

import com.library.model.Loan;

import java.math.BigDecimal;

/**
 * Ödünç verme ve iade olaylarını dinleyen arayüz (Observer pattern).
 *
 * Library bir materyal ödünç verdiğinde veya iade aldığında kayıtlı tüm dinleyicilere haber verir.
 * Library dinleyicinin ne yaptığını bilmez. Yeni bir davranış (ör. istatistik, bildirim)
 * eklemek için yeni bir dinleyici yazılır, Library değişmez (Open/Closed).
 */
public interface LoanListener {

    /**
     * Bir materyal ödünç verildikten sonra çağrılır.
     *
     * @param loan oluşturulan ödünç kaydı
     */
    void onItemBorrowed(Loan loan);

    /**
     * Bir materyal iade alındıktan sonra çağrılır.
     *
     * @param loan kapanan ödünç kaydı
     * @param fine bu iade için kesilen ceza (gecikme yoksa sıfır)
     */
    void onItemReturned(Loan loan, BigDecimal fine);
}
