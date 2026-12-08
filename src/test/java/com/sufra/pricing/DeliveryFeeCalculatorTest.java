package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    // Boundary trio around the free delivery threshold (30_000 piastres = EGP 300.00).
    @ParameterizedTest
    @CsvSource({
            "29999, 4000",
            "30000, 0",
            "30001, 0"
    })
    void shouldChargeFeeBelowThresholdAndNoneAtOrAboveIt(long subtotal, long expected) {
        assertEquals(expected, calculator.feeFor(subtotal, 9));
    }

    // Fee tiers by distance, with a subtotal below the threshold.
    @ParameterizedTest
    @CsvSource({
            "1, 1500",
            "3, 1500",
            "4, 2500",
            "7, 2500",
            "8, 4000",
            "15, 4000"
    })
    void shouldChargeFeeByDistanceTier(int distanceKm, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(10_000L, distanceKm));
    }

    // Distances 0 and 16 are outside the zone.
    @ParameterizedTest
    @CsvSource({
            "0",
            "16"
    })
    void shouldRejectDistanceOutsideDeliveryZone(int distanceKm) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, distanceKm)
        );

        assertEquals("Outside the delivery zone: " + distanceKm + " km", exception.getMessage());
    }

    // Regression for issue #1: exactly EGP 300.00 at 9 km must be free.
    @Test
    void shouldDeliverForFreeWhenSubtotalIsExactlyThresholdAt9Km() {
        assertEquals(0, calculator.feeFor(30_000L, 9));
    }

    @Test
    void shouldDeliverForFreeAboveThresholdAt15Km() {
        assertEquals(0, calculator.feeFor(30_001L, 15));
    }

    @Test
    void shouldChargeFortyEgpBelowThresholdAt15Km() {
        assertEquals(4_000, calculator.feeFor(29_999L, 15));
    }

    @Test
    void shouldDeliverForFreeAtExactlyThresholdAt1Km() {
        assertEquals(0, calculator.feeFor(30_000L, 1));
    }

    @Test
    void shouldRejectNegativeDistanceWithExactMessage() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, -1)
        );

        assertEquals("Outside the delivery zone: -1 km", exception.getMessage());
    }
}