package com.stepincollege.consultation;

/** Integer paise commission calculation; any fractional paise is rounded down. */
public final class CommissionCalculator {
    private CommissionCalculator() {}

    public static Split split(long grossPaise, int commissionPercent) {
        if (grossPaise < 0) throw new IllegalArgumentException("grossPaise must be non-negative");
        if (commissionPercent < 0 || commissionPercent > 100) throw new IllegalArgumentException("commissionPercent must be between 0 and 100");
        long commission = Math.multiplyExact(grossPaise, (long) commissionPercent) / 100L;
        return new Split(grossPaise, commission, grossPaise - commission);
    }

    public record Split(long grossPaise, long commissionPaise, long facultyPaise) {}
}
