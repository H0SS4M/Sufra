package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator =
            new DeliveryFeeCalculator();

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

    @ParameterizedTest
    @CsvSource({
            "1, 1500",
            "3, 1500",
            "4, 2500",
            "7, 2500",
            "8, 4000",
            "15, 4000"
    })
    void calculatesFeeByDistance(int distanceKm, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(29_999L, distanceKm));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 16})
    void rejectsDistancesOutsideDeliveryZone(int distanceKm) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(20_000L, distanceKm)
        );
        assertEquals("Outside the delivery zone: " + distanceKm + " km", exception.getMessage());
    }
}