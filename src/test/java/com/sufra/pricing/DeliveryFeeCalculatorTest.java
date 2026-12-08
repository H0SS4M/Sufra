package com.sufra.pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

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

    @Test
    void charges15EgpWithinThreeKm() {
        assertEquals(1_500L, calculator.feeFor(10_000L, 3));
    }

    @Test
    void charges25EgpBetweenFourAndSevenKm() {
        assertEquals(2_500L, calculator.feeFor(10_000L, 7));
    }

    @Test
    void charges40EgpBetweenEightAndFifteenKm() {
        assertEquals(4_000L, calculator.feeFor(10_000L, 15));
    }

    @Test
    void throwsWhenDistanceIsZeroWithMessage() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 0)
        );
        assertEquals("Outside the delivery zone: 0 km", ex.getMessage());
    }

    @Test
    void throwsWhenDistanceExceedsMaxWithMessage() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 16)
        );
        assertEquals("Outside the delivery zone: 16 km", ex.getMessage());
    }
}
