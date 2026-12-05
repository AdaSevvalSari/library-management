package com.library.policy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PatronPolicyTest {

    @Test
    void studentPolicy_borrowLimit_isThree() {
        assertEquals(3, new StudentPolicy().getBorrowLimit());
    }

    @Test
    void studentPolicy_dailyFine_isOne() {
        assertEquals(new BigDecimal("1.00"), new StudentPolicy().getDailyFine());
    }

    @Test
    void facultyPolicy_borrowLimit_isTen() {
        assertEquals(10, new FacultyPolicy().getBorrowLimit());
    }

    @Test
    void facultyPolicy_dailyFine_isHalf() {
        assertEquals(new BigDecimal("0.50"), new FacultyPolicy().getDailyFine());
    }
}
