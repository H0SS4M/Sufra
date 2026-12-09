
package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator =
            new DeliveryFeeCalculator();

    // Existing boundary tests

    @Test
    @DisplayName("Free delivery at exactly EGP 300")
    void freeDeliveryAtExactly300() {
        assertEquals(0L, calculator.feeFor(30_000L, 9));
    }

    @Test
    @DisplayName("Delivery fee applies at EGP 299.99")
    void deliveryFeeJustBelow300() {
        assertEquals(4_000L, calculator.feeFor(29_999L, 9));
    }

    @Test
    @DisplayName("Free delivery at EGP 300.01")
    void freeDeliveryJustAbove300() {
        assertEquals(0L, calculator.feeFor(30_001L, 9));
    }

    @ParameterizedTest(name = "Distance: {0} km, Fee: {1} piastres")
    @DisplayName("Calculates delivery fees for all distance boundaries")
    @CsvSource({
        "1, 1500",
        "3, 1500",
        "4, 2500",
        "7, 2500",
        "8, 4000",
        "15, 4000"
    })
    void calculatesDeliveryFeeByDistance(int distance, long expected) {
        assertEquals(expected, calculator.feeFor(10_000L, distance));
    }

    @Test
    @DisplayName("Rejects a delivery distance of zero")
    void rejectsZeroDistance() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 0)
        );

        assertEquals(
                "Outside the delivery zone: 0 km",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Rejects a negative delivery distance")
    void rejectsNegativeDistance() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, -1)
        );

        assertEquals(
                "Outside the delivery zone: -1 km",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Rejects distances beyond the delivery zone")
    void rejectsDistanceAboveMaximum() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 16)
        );

        assertEquals(
                "Outside the delivery zone: 16 km",
                exception.getMessage()
        );
    }

    @ParameterizedTest(name = "Distance: {0} km")
    @DisplayName("Free delivery at EGP 300 across all valid distances")
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15})
    void freeDeliveryAtAllValidDistances(int distance) {
        assertEquals(0L, calculator.feeFor(30_000L, distance));
    }

    @Test
    @DisplayName("Rejects out-of-zone delivery even for orders above EGP 300")
    void rejectsOutOfZoneFreeDelivery() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(40_000L, 16)
        );

        assertEquals(
                "Outside the delivery zone: 16 km",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Rejects zero distance even when the order qualifies for free delivery")
    void rejectsZeroDistanceForFreeDelivery() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(30_000L, 0)
        );

        assertEquals(
                "Outside the delivery zone: 0 km",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Rejects negative distance even when the order qualifies for free delivery")
    void rejectsNegativeDistanceForFreeDelivery() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(40_000L, -1)
        );

        assertEquals(
                "Outside the delivery zone: -1 km",
                exception.getMessage()
        );
    }
}
