package com.sufra.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DeliveryFeeRulesTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    /** Issue #1: order SF-1003 (Mona) was charged EGP 40.00 at exactly EGP 300.00, 9 km away. */
    @Test
    void orderOfExactlyEgp300DeliversForFree() {
        assertEquals(0L, calculator.feeFor(30_000L, 9));
    }

    @Test
    void orderOnePiastreBelowEgp300PaysTheDistanceFee() {
        assertEquals(4_000L, calculator.feeFor(29_999L, 9));
    }

    @Test
    void orderOnePiastreAboveEgp300DeliversForFree() {
        assertEquals(0L, calculator.feeFor(30_001L, 9));
    }
}
