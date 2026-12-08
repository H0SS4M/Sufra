package com.sufra.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import com.sufra.pricing.DeliveryFeeCalculator;
import static org.junit.jupiter.api.Assertions.*;

public class deliveryPricingTest {
    private DeliveryFeeCalculator deliveryPricing;

    @BeforeEach
    void setUp() {
        deliveryPricing = new DeliveryFeeCalculator();
    }

    @Test
    void subtotalOfExactly300DeliversForFree() {
        assertEquals(0L, deliveryPricing.feeFor(30_000L, 9));
    }

    @Test
    void subtotalJustBelow300PaysTheFee() {
        assertEquals(4_000L, deliveryPricing.feeFor(29_999L, 9));
    }

    @Test
    void subtotalJustAbove300DeliversForFree() {
        assertEquals(0L, deliveryPricing.feeFor(30_001L, 9));
    }


    @Test
    void distanceEqual3deliveryFeeTest(){
        long discount=deliveryPricing.feeFor(20_000L,3);
        assertEquals(1_500L,discount);
    }
    @Test
    void distanceLessThan3deliveryFeeTest(){
        long discount=deliveryPricing.feeFor(20_000L,2);
        assertEquals(1_500L,discount);
    }
    @Test
    void distanceLessThan7deliveryFeeTest(){
        long discount=deliveryPricing.feeFor(20_000L,5);
        assertEquals(2_500L,discount);
    }
    @Test
    void distanceEqual7deliveryFeeTest(){
        long discount=deliveryPricing.feeFor(20_000L,7);
        assertEquals(2_500L,discount);
    }
    @Test
    void distanceMoreThan7deliveryFeeTest(){
        long discount=deliveryPricing.feeFor(20_000L,9);
        assertEquals(4_000L,discount);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 16})
    void distanceOutsideDeliveryZoneIsRejectedWithMessage(int distanceKm) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> deliveryPricing.feeFor(20_000L, distanceKm));
        assertEquals("Outside the delivery zone: " + distanceKm + " km", ex.getMessage());
    }
}
