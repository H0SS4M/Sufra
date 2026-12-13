package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    // ---- Issue #1: the boundary trio around EGP 300.00 ----

    @Test
    void deliveryIsFreeAtExactly300() {
        assertEquals(0L, calculator.feeFor(30_000L, 9));
    }

    @Test
    void deliveryCosts40JustBelow300At9Km() {
        assertEquals(4_000L, calculator.feeFor(29_999L, 9));
    }

    @Test
    void deliveryIsFreeJustAbove300() {
        assertEquals(0L, calculator.feeFor(30_001L, 9));
    }

    // ---- Fee tiers by distance, below the free-delivery limit ----

    @ParameterizedTest(name = "{1} km below 300 costs {0} piastres")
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

    // ---- Outside the delivery zone ----

    @Test
    void rejectsADistanceOverTheLimit() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 16));
        assertEquals("Outside the delivery zone: 16 km", e.getMessage());
    }

    @Test
    void rejectsADistanceOfZero() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 0));
        assertEquals("Outside the delivery zone: 0 km", e.getMessage());
    }
}