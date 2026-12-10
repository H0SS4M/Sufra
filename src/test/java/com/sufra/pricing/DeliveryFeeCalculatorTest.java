package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

    @ParameterizedTest(name = "subtotal={0} piastres at {1} km -> fee={2} piastres")
    @CsvSource({
            "29999, 9, 4000",
            "30000, 9, 0",
            "30001, 9, 0",
            "15000, 3, 1500",
            "15000, 7, 2500",
            "15000, 15, 4000"
    })
    void calculatesExpectedDeliveryFeeAcrossBoundaries(long subtotalPiastres, int distanceKm, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(subtotalPiastres, distanceKm));
    }

    @Test
    void charges15EgpForDistanceUpTo3Km() {
        assertEquals(1_500L, calculator.feeFor(10_000L, 3));
    }

    @Test
    void charges25EgpForDistanceBetween4And7Km() {
        assertEquals(2_500L, calculator.feeFor(10_000L, 7));
    }

    @Test
    void charges40EgpForDistanceBetween8And15Km() {
        assertEquals(4_000L, calculator.feeFor(10_000L, 15));
    }

    @Test
    void throwsExceptionWithMessageWhenDistanceIsZero() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 0)
        );
        assertEquals("Outside the delivery zone: 0 km", exception.getMessage());
    }

    @Test
    void throwsExceptionWithMessageWhenDistanceExceedsMaxZone() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 16)
        );
        assertEquals("Outside the delivery zone: 16 km", exception.getMessage());
    }

    @Test
    void grantsFreeDeliveryAtMaxDistanceWhenSubtotalIs300Egp() {
        assertEquals(0L, calculator.feeFor(30_000L, 15));
    }
}