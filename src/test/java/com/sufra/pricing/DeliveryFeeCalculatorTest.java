package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {
    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    @ParameterizedTest
    @CsvSource({"1, 1500", "3, 1500", "4, 2500", "7, 2500", "8, 4000", "15, 4000"})
    void feeDependsOnDistance(int distanceKm, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(10_000, distanceKm));
    }

    // Issue #1
    @Test
    void orderOfExactly300DeliversForFree() {
        assertEquals(0, calculator.feeFor(30_000, 9));
    }

    @Test
    void orderJustBelow300PaysTheFee() {
        assertEquals(4_000, calculator.feeFor(29_999, 9));
    }

    @Test
    void orderJustAbove300DeliversForFree() {
        assertEquals(0, calculator.feeFor(30_001, 9));
    }

    @Test
    void distanceOutsideTheZoneIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(10_000, 16));

        assertEquals("Outside the delivery zone: 16 km", error.getMessage());
    }
}
