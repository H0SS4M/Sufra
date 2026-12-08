package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator =
            new DeliveryFeeCalculator();

    @Test
    void subtotalOfExactly300EgpGetsFreeDelivery(){
        assertEquals(0,calculator.feeFor(30_000,9));
    }

}