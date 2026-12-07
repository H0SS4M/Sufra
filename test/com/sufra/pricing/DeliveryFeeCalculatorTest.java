package com.sufra.pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeliveryFeeCalculatorTest {
    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    @Test
    void freeDeliveryStartsAtExactlyEgp300() {
        assertEquals(4_000, calculator.feeFor(29_999, 9));
        assertEquals(0, calculator.feeFor(30_000, 9));
        assertEquals(0, calculator.feeFor(30_001, 9));
    }
}
