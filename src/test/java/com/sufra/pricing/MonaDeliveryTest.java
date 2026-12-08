package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MonaDeliveryTest {

    @Test
    void deliveryIsFreeForMonaAtExactly300EgpAndNineKm() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

        long fee = calculator.feeFor(30_000L, 9);

        assertEquals(0L, fee);
    }
}