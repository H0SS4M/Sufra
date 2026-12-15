package com.sufra.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private DeliveryFeeCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new DeliveryFeeCalculator();
    }

    // ---- Issue #1: the boundary trio (30_000 failed before the fix) ----

    @Test
    void freeDeliveryAtExactly300() {
        assertEquals(0L, calculator.feeFor(30_000L, 9));
    }

    @Test
    void deliveryFeeJustBelow300() {
        assertEquals(4_000L, calculator.feeFor(29_999L, 9));
    }

    @Test
    void freeDeliveryJustAbove300() {
        assertEquals(0L, calculator.feeFor(30_001L, 9));
    }

    @Test
    void freeDeliveryAtExactly300ForTheNearestAndFarthestZones() {
        assertEquals(0L, calculator.feeFor(30_000L, 1));
        assertEquals(0L, calculator.feeFor(30_000L, DeliveryFeeCalculator.MAX_DISTANCE_KM));
    }

    // ---- Fee by distance ----

    @ParameterizedTest(name = "fee {0} piastres at {1} km")
    @CsvSource({
            "1500, 1",
            "1500, 3",
            "2500, 4",
            "2500, 7",
            "4000, 8",
            "4000, 15"
    })
    void feeFollowsTheDistanceTier(long expectedFee, int distanceKm) {
        assertEquals(expectedFee, calculator.feeFor(10_000L, distanceKm));
    }

    // ---- Exceptions ----

    @Test
    void zeroKmIsOutsideTheDeliveryZone() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 0));
        assertEquals("Outside the delivery zone: 0 km", e.getMessage());
    }

    @Test
    void sixteenKmIsOutsideTheDeliveryZone() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 16));
        assertEquals("Outside the delivery zone: 16 km", e.getMessage());
    }

    @Test
    void freeOrdersStillCannotBeDeliveredOutsideTheZone() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(30_000L, 16));
        assertEquals("Outside the delivery zone: 16 km", e.getMessage());
    }
}
