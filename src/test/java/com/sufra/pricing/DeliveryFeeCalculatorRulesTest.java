package com.sufra.pricing;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorRulesTest {

    private static DeliveryFeeCalculator calc;

    @BeforeAll
    static void createCalculatorOnce() {
        calc = new DeliveryFeeCalculator();
        System.out.println(">>> DeliveryFeeCalculator test suite starting");
    }

    @AfterAll
    static void releaseCalculator() {
        calc = null;
        System.out.println(">>> DeliveryFeeCalculator test suite finished");
    }

    @BeforeEach
    void logTestStart(TestInfo testInfo) {
        System.out.println("--- starting: " + testInfo.getDisplayName());
    }

    @AfterEach
    void logTestEnd(TestInfo testInfo) {
        System.out.println("--- finished: " + testInfo.getDisplayName());
    }

    @Test
    void shouldGiveFreeDeliveryAtLimit() {
        assertEquals(0, calc.feeFor(30000, 9));
    }

    @Test
    void shouldGiveFreeDeliveryAboveLimit() {
        assertEquals(0, calc.feeFor(30001, 9));
    }

    @Test
    void shouldChargeDeliveryBelowLimit() {
        assertEquals(4000, calc.feeFor(29999, 9));
    }

    @Test
    void shouldGiveFreeDeliveryFromTheLimitEvenAtMaxDistance() {
        assertEquals(0, calc.feeFor(30000, 15));
    }

    @Test
    void shouldChargeFifteenPoundsWithinThreeKilometres() {
        assertEquals(1500, calc.feeFor(29999, 2));
    }

    @Test
    void shouldChargeTwentyFivePoundsFromFourToSevenKilometres() {
        assertEquals(2500, calc.feeFor(29999, 5));
    }

    @Test
    void shouldChargeFortyPoundsBeyondSevenKilometres() {
        assertEquals(4000, calc.feeFor(29999, 10));
    }

    @Test
    void shouldRejectDistanceOfZeroKilometres() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calc.feeFor(29999, 0));

        assertEquals("Outside the delivery zone: 0 km", ex.getMessage());
    }

    @Test
    void shouldRejectDistanceAboveFifteenKilometres() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calc.feeFor(29999, 16));

        assertEquals("Outside the delivery zone: 16 km", ex.getMessage());
    }

    @ParameterizedTest(name = "{0} km -> {1} piastres")
    @CsvSource({
            "1, 1500",
            "3, 1500",
            "4, 2500",
            "7, 2500",
            "8, 4000",
            "15, 4000"
    })
    void shouldChargeFeeByDistanceTier(int distanceKm, long expectedFee) {
        assertEquals(expectedFee, calc.feeFor(29999, distanceKm));
    }
}
