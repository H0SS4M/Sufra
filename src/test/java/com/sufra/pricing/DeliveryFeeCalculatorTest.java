package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class DeliveryFeeCalculatorTest {
    private final DeliveryFeeCalculator feeCalculator = new DeliveryFeeCalculator();

    @Test
    void deliveryIsFreeWhenSubtotalIsExactly300Egp() {
        assertEquals(0L, feeCalculator.feeFor(30_000, 9));
    }

    @Test
    void deliveryIsNotFreeWhenSubtotalIsJustBelow300Egp() {
        assertEquals(4000L, feeCalculator.feeFor(29_999, 9));
    }

    @Test
    void deliveryIsFreeWhenSubtotalIsJustAbove300Egp() {
        assertEquals(0L, feeCalculator.feeFor(30_001, 9));
    }

    @Test
    void exceptionIsThrownWhenDistanceIsZeroKm() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> feeCalculator.feeFor(30_000, 0)
        );
        assertEquals("Outside the delivery zone: 0 km", ex.getMessage());
    }

    @ParameterizedTest(name = "distance traveled: {0} km, subtotal: {1} piastres -> delivery fee {2} piastres")
    @CsvSource({
            "9,15000,4000",
            "9,35000,0",
            "3,20000,1500",
            "5,11000,2500",
            "1,10000,1500",
            "15,25000,4000"
    })
    void deliveryFeeDependsOnDistanceAndSubtotal(int distance, long subtotal, long deliveryFee) {
        assertEquals(deliveryFee, feeCalculator.feeFor(subtotal, distance));
    }


}