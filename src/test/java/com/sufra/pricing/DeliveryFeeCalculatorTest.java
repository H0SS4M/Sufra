package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    // ---- Free delivery boundary trio (Issue #1: EGP 300.00 = 30_000 piastres) ----

    @Test
    void deliversForFreeWhenSubtotalIsExactly300Egp() {
        assertEquals(0L, calculator.feeFor(30_000L, 9));
    }

    @Test
    void chargesDeliveryFeeWhenSubtotalIsOnePiastreBelow300Egp() {
        assertEquals(4_000L, calculator.feeFor(29_999L, 9));
    }

    @Test
    void deliversForFreeWhenSubtotalIsOnePiastreAbove300Egp() {
        assertEquals(0L, calculator.feeFor(30_001L, 9));
    }

    // ---- Distance tiers below the free delivery threshold ----

    @ParameterizedTest(name = "{0} km below EGP 300.00 costs {1} piastres")
    @CsvSource({
            "1, 1500",
            "3, 1500",
            "4, 2500",
            "7, 2500",
            "8, 4000",
            "15, 4000"
    })
    void chargesExpectedTierFeeForDistancesBelowFreeDeliveryThreshold(
            int distanceKm,
            long expectedFeePiastres
    ) {
        assertEquals(expectedFeePiastres, calculator.feeFor(20_000L, distanceKm));
    }

    @ParameterizedTest(name = "{0} km at EGP 300.00 delivers for free")
    @ValueSource(ints = {1, 3, 4, 7, 8, 15})
    void deliversForFreeAcrossAllValidDistancesAtExactly300Egp(int distanceKm) {
        assertEquals(0L, calculator.feeFor(30_000L, distanceKm));
    }

    // ---- Delivery zone validation ----

    @Test
    void rejectsZeroDistanceWithOutOfZoneMessage() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(20_000L, 0)
        );
        assertEquals("Outside the delivery zone: 0 km", exception.getMessage());
    }

    @Test
    void rejectsNegativeDistanceWithOutOfZoneMessage() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(20_000L, -5)
        );
        assertEquals("Outside the delivery zone: -5 km", exception.getMessage());
    }

    @Test
    void rejectsDistanceAboveMaximumWithOutOfZoneMessage() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(20_000L, 16)
        );
        assertEquals("Outside the delivery zone: 16 km", exception.getMessage());
    }

    @Test
    void rejectsOutOfZoneDistanceEvenWhenSubtotalQualifiesForFreeDelivery() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(30_000L, 16)
        );
        assertEquals("Outside the delivery zone: 16 km", exception.getMessage());
    }
}
