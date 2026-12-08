package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    // feeFor() is an instance method, so we create the calculator once here.
    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();


    // ===== 1. Boundary trio around the free delivery threshold =====
    // Checks that free delivery starts at exactly EGP 300.00 (30_000 piastres).

    @ParameterizedTest
    @CsvSource({
            "29999, 4000",
            "30000, 0",
            "30001, 0"
    })
    void shouldCalculateDeliveryFeeAroundFreeDeliveryThreshold(
            long subtotal, long expected) {

        long actualFee = calculator.feeFor(subtotal, 9);

        assertEquals(expected, actualFee);
    }


    // ===== 2. Delivery fee by distance =====
    // Uses a 10_000 piastre subtotal (EGP 100) so the free delivery rule does not apply.

    @ParameterizedTest
    @CsvSource({
            "1, 1500",
            "3, 1500",
            "4, 2500",
            "7, 2500",
            "8, 4000",
            "15, 4000"
    })
    void shouldCalculateDeliveryFeeBasedOnDistance(
            int distanceKm, long expectedFee) {

        long actualFee = calculator.feeFor(10_000L, distanceKm);

        assertEquals(expectedFee, actualFee);
    }


    // ===== 3. Distances outside the delivery zone =====
    // Distances 0 and 16 must throw, with the exact error message.

    @ParameterizedTest
    @CsvSource({
            "0",
            "16"
    })
    void shouldRejectDistancesOutsideDeliveryZone(int distanceKm) {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, distanceKm)
        );

        assertEquals(
                "Outside the delivery zone: " + distanceKm + " km",
                exception.getMessage()
        );
    }


    // ===== 4. Additional tests (plain @Test) =====

    // Regression test for issue #1: exactly EGP 300.00 at 9 km must be free.
    // Write this one first and run it before the fix, it must FAIL.
    @Test
    void shouldChargeNoFeeAtExactlyThresholdFromIssueOne() {
        assertEquals(0, calculator.feeFor(30_000L, 9));
    }

    // Above the threshold at the maximum distance (15 km) must be free.
    @Test
    void shouldChargeNoFeeAboveThresholdAtMaxDistance() {
        assertEquals(0, calculator.feeFor(30_001L, 15));
    }

    // One piastre below the threshold at the maximum distance (15 km) pays EGP 40.
    @Test
    void shouldChargeFortyEgpBelowThresholdAtMaxDistance() {
        assertEquals(4_000, calculator.feeFor(29_999L, 15));
    }

    // EGP 300.00 at 1 km must be free.
    @Test
    void shouldApplyFreeDeliveryAtOneKilometre() {
        assertEquals(0, calculator.feeFor(30_000L, 1));
    }

    // A negative distance (-1) must throw, with the exact error message.
    @Test
    void shouldRejectNegativeDistanceWithMessage() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, -1)
        );

        assertEquals("Outside the delivery zone: -1 km", exception.getMessage());
    }
}