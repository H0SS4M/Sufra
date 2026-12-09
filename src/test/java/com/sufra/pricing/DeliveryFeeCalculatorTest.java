package com.sufra.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {
    private DeliveryFeeCalculator calculator;

    @BeforeEach
    void makeCalculator() {
        calculator = new DeliveryFeeCalculator();
    }

    @Test
    void orderSf1003DeliversForFreeAtExactlyThreeHundredEgp() {
        assertEquals(0L, calculator.feeFor(30_000L, 9));
    }

    @ParameterizedTest
    @CsvSource({"29999, 4000", "30000, 0", "30001, 0"})
    void freeDeliveryUsesTheInclusiveSubtotalThreshold(long subtotal, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(subtotal, 9));
    }

    @ParameterizedTest
    @CsvSource({"1, 1500", "3, 1500", "4, 2500", "7, 2500", "8, 4000", "15, 4000"})
    void distanceDeterminesTheFeeBelowTheThreshold(int distance, long expectedFee) {
        assertEquals(expectedFee, calculator.feeFor(29_999L, distance));
    }

    @ParameterizedTest
    @CsvSource({"0", "16"})
    void outOfRangeDistanceIsRejectedEvenAtTheFreeDeliveryThreshold(int distance) {
        var error = assertThrows(IllegalArgumentException.class,
                () -> calculator.feeFor(30_000L, distance));
        assertEquals("Outside the delivery zone: " + distance + " km", error.getMessage());
    }
}
