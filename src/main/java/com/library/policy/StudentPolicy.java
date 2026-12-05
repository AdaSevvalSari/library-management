package com.library.policy;

import java.math.BigDecimal;

/**
 * Öğrenci kuralları: en fazla 3 materyal, günlük gecikme cezası 1.00.
 */
public class StudentPolicy implements PatronPolicy {

    private static final int BORROW_LIMIT = 3;
    private static final BigDecimal DAILY_FINE = new BigDecimal("1.00");

    @Override
    public int getBorrowLimit() {
        return BORROW_LIMIT;
    }

    @Override
    public BigDecimal getDailyFine() {
        return DAILY_FINE;
    }
}
