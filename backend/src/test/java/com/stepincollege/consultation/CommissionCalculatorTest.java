package com.stepincollege.consultation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommissionCalculatorTest {
    @Test
    void allocatesThirtyAndSeventyPercentInIntegerPaise() {
        var split = CommissionCalculator.split(50_000, 30);
        assertEquals(50_000, split.grossPaise());
        assertEquals(15_000, split.commissionPaise());
        assertEquals(35_000, split.facultyPaise());
    }

    @Test
    void assignsRemainderPaiseToFacultyWithoutLosingValue() {
        var split = CommissionCalculator.split(101, 30);
        assertEquals(30, split.commissionPaise());
        assertEquals(71, split.facultyPaise());
        assertEquals(split.grossPaise(), split.commissionPaise() + split.facultyPaise());
    }

    @Test
    void rejectsInvalidAmountsAndCommissionRates() {
        assertThrows(IllegalArgumentException.class, () -> CommissionCalculator.split(-1, 30));
        assertThrows(IllegalArgumentException.class, () -> CommissionCalculator.split(100, 101));
        assertThrows(ArithmeticException.class, () -> CommissionCalculator.split(Long.MAX_VALUE, 30));
    }
}
