package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Delivery fees, including issue #1: orders of EGP 300.00 or more deliver for free. */
class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    @Test
    void exactlyEgp300DeliversForFree() {
        assertEquals(0, calculator.feeFor(30_000, 9));
    }

    @Test
    void oneQirshBelowEgp300PaysTheFee() {
        assertEquals(4_000, calculator.feeFor(29_999, 9));
    }

    @Test
    void oneQirshAboveEgp300DeliversForFree() {
        assertEquals(0, calculator.feeFor(30_001, 9));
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
    void feeDependsOnDistanceBand(int distanceKm, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(10_000, distanceKm));
    }

    @ParameterizedTest(name = "{0} km is outside the delivery zone")
    @ValueSource(ints = {0, 16})
    void distanceOutsideTheZoneIsRejectedWithMessage(int distanceKm) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(10_000, distanceKm));
        assertEquals("Outside the delivery zone: " + distanceKm + " km", e.getMessage());
    }
}
