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
    void feeForShouldCalculateDeliveryFeeBasedOnDistanceTier(int distanceKm, long expectedFee){
        assertEquals(expectedFee, calculator.feeFor(10_000L, distanceKm));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 7, 9, 15})
    void feeForShouldApplyFreeDeliveryAtAnyValidDistanceWhenSubtotalIs300EGPOrMore(int distanceKm) {
        assertEquals(0L, calculator.feeFor(30_000L, distanceKm));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -10})
    void feeForShouldThrowExceptionForDistancesLessThan1(int invalidDistanceKm) {
        IllegalArgumentException exception =
            assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, invalidDistanceKm)
            );
        assertEquals("Outside the delivery zone: " + invalidDistanceKm + " km", exception.getMessage());
    }

    @Test
    void feeForShouldThrowExceptionForDistancesGreaterThan15() {
        IllegalArgumentException exception =
            assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 16)
            );
        assertEquals("Outside the delivery zone: 16 km", exception.getMessage());
    }

    @Test
    void feeForShouldValidateDistanceBeforeFreeDeliveryCheck() {
        IllegalArgumentException exception =
            assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(30_000L, 16)
            );
        assertEquals("Outside the delivery zone: 16 km", exception.getMessage());
    }

    @Test
    void feeForShouldChargeDistanceBasedFeeWhenSubtotalIsZero(){
        assertEquals(1_500L, calculator.feeFor(0L, 1));
    }

}