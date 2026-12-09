package com.sufra.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DeliveryFeeCalculatorTest {

    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    //Boundary trio for issue #1 (9 km = EGP 40 fee band)

    @Test
    void feeIs4000_whenSubtotalIsJustBelowThreshold_29_999() {
        assertEquals(4_000L, calculator.feeFor(29_999L, 9));
    }

    @Test
    void feeIsZero_whenSubtotalIsExactlyThreshold_30_000() {
        assertEquals(0L, calculator.feeFor(30_000L, 9));
    }

    @Test
    void feeIsZero_whenSubtotalIsJustAboveThreshold_30_001() {
        assertEquals(0L, calculator.feeFor(30_001L, 9));
    }

    //Distance bands

    @Test
    void feeIs1500_whenDistanceIs3km() {
        assertEquals(1_500L, calculator.feeFor(10_000L, 3));
    }

    @Test
    void feeIs2500_whenDistanceIs7km() {
        assertEquals(2_500L, calculator.feeFor(10_000L, 7));
    }

    //Exceptions with message

    @Test
    void throwsWithMessage_whenDistanceIsZero() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 0));
        assertEquals("Outside the delivery zone: 0 km", ex.getMessage());
    }

    @Test
    void throwsWithMessage_whenDistanceIsOver15km() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000L, 16));
        assertEquals("Outside the delivery zone: 16 km", ex.getMessage());
    }

    //Parameterized: expected fee first, then inputs

    @ParameterizedTest(name = "expected fee {0} for subtotal {1} at {2} km")
    @CsvSource({
            "1500, 5000,  1",
            "1500, 29999, 3",
            "2500, 29999, 4",
            "2500, 29999, 7",
            "4000, 29999, 8",
            "4000, 29999, 15",
            "0,    30000, 1",
            "0,    30000, 15",
            "0,    99999, 9"
    })
    void expectedFee_forSubtotalAndDistance(long expectedFee, long subtotal, int km) {
        assertEquals(expectedFee, calculator.feeFor(subtotal, km));
    }
}