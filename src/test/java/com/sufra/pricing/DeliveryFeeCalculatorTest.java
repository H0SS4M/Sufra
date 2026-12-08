package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator =
            new DeliveryFeeCalculator();

    @Test
    void chargesDeliveryJustBelowFreeDeliveryThreshold() {
        assertEquals(4_000L, calculator.feeFor(29_999L, 9));
    }

    @Test
    void waivesDeliveryAtExactlyFreeDeliveryThreshold() {
        assertEquals(0L, calculator.feeFor(30_000L, 9));
    }

    @Test
    void waivesDeliveryJustAboveFreeDeliveryThreshold() {
        assertEquals(0L, calculator.feeFor(30_001L, 9));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3})
    void charges15EgpForDistancesUpToThreeKm(int distanceKm) {
        assertEquals(1_500L, calculator.feeFor(29_999L, distanceKm));
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 7})
    void charges25EgpForDistancesFromFourToSevenKm(int distanceKm) {
        assertEquals(2_500L, calculator.feeFor(29_999L, distanceKm));
    }

    @ParameterizedTest
    @ValueSource(ints = {8, 15})
    void charges40EgpForDistancesFromEightToFifteenKm(int distanceKm) {
        assertEquals(4_000L, calculator.feeFor(29_999L, distanceKm));
    }

    @Test
    void rejectsDistanceBelowDeliveryZoneWithMessage() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(29_999L, 0));

        assertEquals("Outside the delivery zone: 0 km", exception.getMessage());
    }

    @Test
    void rejectsDistanceAboveDeliveryZoneWithMessage() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(29_999L, 16));

        assertEquals("Outside the delivery zone: 16 km", exception.getMessage());
    }
}