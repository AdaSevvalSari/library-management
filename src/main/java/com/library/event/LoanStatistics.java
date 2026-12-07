package com.library.event;

import com.library.model.Loan;
import com.library.util.InputValidator;

import java.math.BigDecimal;

/**
 * Kütüphanenin ödünç istatistiklerini tutan dinleyici (Observer pattern'deki somut gözlemci).
 *
 * Library'ye addListener ile eklenir. Her ödünç ve iade olayında sayıları günceller.
 * Bu sayede istatistik kodu Library'nin içine yazılmaz (Single Responsibility).
 */
public class LoanStatistics implements LoanListener {

    private int borrowCount;
    private int returnCount;
    private BigDecimal totalFines = new BigDecimal("0.00");

    /**
     * @throws com.library.exception.InvalidInputException loan null ise
     */
    @Override
    public void onItemBorrowed(Loan loan) {
        InputValidator.requireNotNull(loan, "Loan");
        borrowCount++;
    }

    /**
     * @throws com.library.exception.InvalidInputException loan veya ceza null ise
     */
    @Override
    public void onItemReturned(Loan loan, BigDecimal fine) {
        InputValidator.requireNotNull(loan, "Loan");
        InputValidator.requireNotNull(fine, "Fine");
        returnCount++;
        totalFines = totalFines.add(fine);
    }

    public int getBorrowCount() {
        return borrowCount;
    }

    public int getReturnCount() {
        return returnCount;
    }

    public BigDecimal getTotalFines() {
        return totalFines;
    }
}
