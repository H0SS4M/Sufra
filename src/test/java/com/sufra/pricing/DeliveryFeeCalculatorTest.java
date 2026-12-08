package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    @Test
    void justBelowThresholdSubtotalPaysDeliveryFee() {
        long fee = calculator.feeFor(29_999L, 9);

        assertEquals(4_000L, fee);
    }

    @Test
    void exactThresholdSubtotalDeliversForFree() {
        long fee = calculator.feeFor(30_000L, 9);

        assertEquals(0L, fee);
    }

    @Test
    void justAboveThresholdSubtotalDeliversForFree() {
        long fee = calculator.feeFor(30_001L, 9);

        assertEquals(0L, fee);
    }

    @ParameterizedTest
    @CsvSource({
            "1, 1500",
            "3, 1500",
            "4, 2500",
            "7, 2500",
            "8, 4000",
            "15, 4000"
    })
    void distanceTierDeterminesFeeWhenSubtotalBelowThreshold(int distanceKm, long expectedFee) {
        long fee = calculator.feeFor(10_000L, distanceKm);

        assertEquals(expectedFee, fee);
    }

    @Test
    void zeroDistanceThrowsOutsideDeliveryZoneMessage() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 0)
        );

        assertEquals("Outside the delivery zone: 0 km", ex.getMessage());
    }

    @Test
    void distanceAboveMaxThrowsOutsideDeliveryZoneMessage() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 16)
        );

        assertEquals("Outside the delivery zone: 16 km", ex.getMessage());
    }
}
