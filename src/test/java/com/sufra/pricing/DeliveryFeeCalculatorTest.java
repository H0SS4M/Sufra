package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DeliveryFeeCalculatorTest {
    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();
    @Test
    void exactly300_deliversFree() {
        assertEquals(0, calculator.feeFor(30_000, 9));
    }
    @Test
    void justBelow300_paysFee() {
        assertEquals(4_000, calculator.feeFor(29_999, 9));
    }
    @Test
    void justAbove300_deliversFree() {
        assertEquals(0, calculator.feeFor(30_001, 9));
    }
}