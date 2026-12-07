package com.sufra.pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeliveryFeeCalculatorTest {

    @Test
    void exactThresholdSubtotalDeliversForFree() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

        long fee = calculator.feeFor(30_000L, 9);

        assertEquals(0L, fee);
    }
}
