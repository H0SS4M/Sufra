package com.sufra.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

// import static org.junit.jupiter.api.Assertions.assertEquals;
class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();


    // Boundary tests
    @Test
    void shouldChargeDeliveryWhenSubtotalIs29999(){
        assertEquals(4_000L ,calculator.feeFor(29_999, 9));
    }

    @Test
    void shouldReturnFreeDeliveryWhenSubtotalIsExactly30000(){

        assertEquals(0L, calculator.feeFor(30_000, 9));
    }

    @Test
    void shouldReturnFreeDeliveryWhenSubtotalIs30001(){
        assertEquals(0L, calculator.feeFor(30_001,9));
    }
    
       // Distance validation tests

       @Test
       void shouldThrowExceptionWhenDistanceIsBelowOneKm(){
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            ()-> calculator.feeFor(10_000, 0)
        );
        assertEquals( "Outside the delivery zone: 0 km",
                exception.getMessage());
       }


       @Test
       void shouldThrowExceptionWhenDistanceIsAbove15Km(){
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> calculator.feeFor(10_000,16)
        );
        assertEquals("Outside the delivery zone: 16 km",
                exception.getMessage());
       }


    // Parameterized tests

    @ParameterizedTest
    @CsvSource({
            "1,  1500",
            "3,  1500",
            "4,  2500",
            "7,  2500",
            "8,  4000",
            "15, 4000"
    })

    void shouldCalculateDeliveryFeeBasedOnDistance(
        int distanceKm,
        long expectedFee
    ){
        assertEquals(expectedFee, calculator.feeFor(
            10_000,distanceKm
        ));
    }
}
