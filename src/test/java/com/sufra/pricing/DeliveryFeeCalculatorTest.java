package com.sufra.pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DeliveryFeeCalculatorTest {
    private final DeliveryFeeCalculator feeCalculator = new DeliveryFeeCalculator();

    @Test
    void deliveryIsFreeWhenSubtotalIsExactly300Egp() {
        assertEquals(0L, feeCalculator.feeFor(30_000, 9));
    }
}