package com.library.policy;

import com.library.exception.InvalidInputException;
import com.library.model.Loan;
import com.library.util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Başka bir ceza hesaplayıcısını saran ve cezaya üst sınır koyan sınıf (Decorator pattern).
 *
 * Asıl hesabı içindeki hesaplayıcı yapar; bu sınıf sadece sonucu en fazla maxFine olacak şekilde sınırlar.
 * Örnek: new CappedFineCalculator(new DailyFineCalculator(), new BigDecimal("20.00"))
 *
 * Kendisi de FineCalculator olduğu için Library'ye doğrudan verilebilir.
 * Library ve DailyFineCalculator hiç değişmeden yeni bir kural eklenmiş olur (Open/Closed).
 */
public class CappedFineCalculator implements FineCalculator {

    private final FineCalculator wrappedCalculator;
    private final BigDecimal maxFine;

    /**
     * @param wrappedCalculator asıl hesabı yapan hesaplayıcı
     * @param maxFine           bir iade için kesilebilecek en yüksek ceza
     * @throws InvalidInputException hesaplayıcı veya üst sınır null ise ya da üst sınır negatifse
     */
    public CappedFineCalculator(FineCalculator wrappedCalculator, BigDecimal maxFine) {
        this.wrappedCalculator = InputValidator.requireNotNull(wrappedCalculator, "Wrapped calculator");
        InputValidator.requireNotNull(maxFine, "Max fine");
        if (maxFine.signum() < 0) {
            throw new InvalidInputException("Max fine must not be negative.");
        }
        this.maxFine = maxFine;
    }

    /**
     * @return içteki hesaplayıcının cezası, ama en fazla maxFine
     * @throws InvalidInputException                      loan veya tarih null ise
     * @throws com.library.exception.InvalidDateException tarih ödünç alma tarihinden önceyse
     */
    @Override
    public BigDecimal calculateFine(Loan loan, LocalDate onDate) {
        BigDecimal fine = wrappedCalculator.calculateFine(loan, onDate);
        return fine.min(maxFine);
    }
}
