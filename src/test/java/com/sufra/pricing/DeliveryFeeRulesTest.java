package com.sufra.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DeliveryFeeRulesTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    /** Issue #1: order SF-1003 (Mona) was charged EGP 40.00 at exactly EGP 300.00, 9 km away. */
    @Test
    void orderOfExactlyEgp300DeliversForFree() {
        assertEquals(0L, calculator.feeFor(30_000L, 9));
    }

    @Test
    void orderOnePiastreBelowEgp300PaysTheDistanceFee() {
        assertEquals(4_000L, calculator.feeFor(29_999L, 9));
    }

    @Test
    void orderOnePiastreAboveEgp300DeliversForFree() {
        assertEquals(0L, calculator.feeFor(30_001L, 9));
    }

    @ParameterizedTest(name = "{0} km costs {1} piastres")
    @CsvSource({
            "1,  1500",
            "3,  1500",
            "4,  2500",
            "7,  2500",
            "8,  4000",
            "15, 4000"
    })
    void feeDependsOnTheDistanceBand(int distanceKm, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(29_999L, distanceKm));
    }

    @ParameterizedTest(name = "free at {0} km")
    @ValueSource(ints = {1, 3, 4, 7, 8, 15})
    void orderOfEgp300DeliversForFreeAtEveryDistanceInTheZone(int distanceKm) {
        assertEquals(0L, calculator.feeFor(30_000L, distanceKm));
    }

    @ParameterizedTest(name = "{0} km is outside the zone")
    @ValueSource(ints = {-1, 0, 16, 40})
    void distanceOutsideTheZoneIsRejectedWithItsDistanceInTheMessage(int distanceKm) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, distanceKm));

        assertEquals("Outside the delivery zone: " + distanceKm + " km", error.getMessage());
    }

    @Test
    void freeDeliveryDoesNotSkipTheDeliveryZoneCheck() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(50_000L, 16));

        assertEquals("Outside the delivery zone: 16 km", error.getMessage());
    }
}
