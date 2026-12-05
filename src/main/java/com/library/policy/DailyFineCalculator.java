package com.library.policy;

import com.library.model.Loan;
import com.library.util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Ceza = gecikme günü x üyenin günlük ceza tutarı.
 */
public class DailyFineCalculator implements FineCalculator {

    /**
     * @throws com.library.exception.InvalidInputException loan veya tarih null ise
     * @throws com.library.exception.InvalidDateException  tarih ödünç alma tarihinden önceyse
     */
    @Override
    public BigDecimal calculateFine(Loan loan, LocalDate onDate) {
        InputValidator.requireNotNull(loan, "Loan");
        long overdueDays = loan.getOverdueDays(onDate);
        BigDecimal dailyFine = loan.getPatron().getDailyFine();
        return dailyFine.multiply(BigDecimal.valueOf(overdueDays));
    }
}
