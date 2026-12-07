package com.sufra.pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeliveryFeeCalculatorTest {

    @Test
    void justBelowThresholdSubtotalPaysDeliveryFee() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

        long fee = calculator.feeFor(29_999L, 9);

        assertEquals(4_000L, fee);
    }

    @Test
    void exactThresholdSubtotalDeliversForFree() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

        long fee = calculator.feeFor(30_000L, 9);

        assertEquals(0L, fee);
    }

    @Test
    void justAboveThresholdSubtotalDeliversForFree() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

        long fee = calculator.feeFor(30_001L, 9);

        assertEquals(0L, fee);
    }
}
