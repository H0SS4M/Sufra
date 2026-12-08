package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator =
            new DeliveryFeeCalculator();

    @Test
    void subtotalOfExactly300EgpGetsFreeDelivery() {
        assertEquals(0, calculator.feeFor(30_000, 9));
    }

    @Test
    void subtotalOnePiastreBelow300EgpStillPaysTheFee() {
        assertEquals(4_000, calculator.feeFor(29_999, 9));
    }

    @Test
    void subtotalOnePiastreAbove300EgpGetsFreeDelivery() {
        assertEquals(0, calculator.feeFor(30_001, 9));
    }

    @Test
    void freeDeliveryAlsoAppliesAtTheMaximumDistance() {
        assertEquals(0, calculator.feeFor(30_000, 15));
    }

    @Test
    void emptySubtotalStillPaysTheFeeForItsDistance() {
        assertEquals(1_500, calculator.feeFor(0, 2));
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
    void feeDependsOnTheDistanceBand(int distanceKm, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(10_000, distanceKm));
    }

    @Test
    void distanceOfZeroKmIsRejectedWithAClearMessage() {
        IllegalArgumentException exc = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000, 0));
        assertEquals("Outside the delivery zone: 0 km", exc.getMessage());
    }

    @Test
    void distanceBeyond15KmIsRejectedWithAClearMessage() {
        IllegalArgumentException exc = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000, 16));
        assertEquals("Outside the delivery zone: 16 km", exc.getMessage());
    }

    @Test
    void bigOrderOutsideTheZoneIsStillRejected() {
        IllegalArgumentException exc = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(50_000, 20));
        assertEquals("Outside the delivery zone: 20 km", exc.getMessage());
    }


}