package com.sufra.pricing;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
class DeliveryZoneTest {
    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();
    @ParameterizedTest
    @CsvSource({"1, 1500", "3, 1500", "4, 2500", "7, 2500", "8, 4000", "15, 4000"})
    void chargesTheCorrectFeeForEachDistanceBelowTheFreeDeliveryThreshold(
            int distanceKm, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(29_999L, distanceKm));
    }
    @ParameterizedTest
    @ValueSource(ints = {0, 16})
    void rejectsAddressesOutsideTheDeliveryZone(int distanceKm) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(30_000L, distanceKm));
        assertEquals("Outside the delivery zone: " + distanceKm + " km", error.getMessage());
    }
}