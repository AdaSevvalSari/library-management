package com.library.policy;

import java.math.BigDecimal;

/**
 * Akademisyen kuralları: en fazla 10 materyal, günlük gecikme cezası 0.50.
 */
public class FacultyPolicy implements PatronPolicy {

    private static final int BORROW_LIMIT = 10;
    private static final BigDecimal DAILY_FINE = new BigDecimal("0.50");

    @Override
    public int getBorrowLimit() {
        return BORROW_LIMIT;
    }

    @Override
    public BigDecimal getDailyFine() {
        return DAILY_FINE;
    }
}
