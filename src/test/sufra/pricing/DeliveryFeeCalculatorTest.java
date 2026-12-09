package test.sufra.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryFeeCalculatorTest {

    private com.sufra.pricing.DeliveryFeeCalculator fees;

    @BeforeEach
    void setUp() {
        fees = new com.sufra.pricing.DeliveryFeeCalculator();
    }

    @Test
    void returns0_whenSubtotalIsExactly30_000PiastresAt9Km() {
        assertEquals(0L, fees.feeFor(30_000L, 9));
    }

    @Test
    void returns4_000_whenSubtotalIs29_999PiastresAt9Km() {
        assertEquals(4_000L, fees.feeFor(29_999L, 9));
    }

    @Test
    void returns0_whenSubtotalIs30_001PiastresAt9Km() {
        assertEquals(0L, fees.feeFor(30_001L, 9));
    }

    @Test
    void throwsIllegalArgumentExceptionWithZoneMessage_whenDistanceIs0Km() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> fees.feeFor(10_000L, 0));

        assertEquals("Outside the delivery zone: 0 km", thrown.getMessage());
    }

    @Test
    void throwsIllegalArgumentExceptionWithZoneMessage_whenDistanceIs16Km() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> fees.feeFor(10_000L, 16));

        assertEquals("Outside the delivery zone: 16 km", thrown.getMessage());
    }

    @ParameterizedTest(name = "distance {0} km costs {1} piastres")
    @CsvSource({
            "1, 1500",
            "3, 1500",
            "4, 2500",
            "7, 2500",
            "8, 4000",
            "9, 4000",
            "15, 4000"
    })
    void returnsBandFee_whenSubtotalIsBelowFreeDelivery(int distanceKm, long expectedFee) {
        assertEquals(expectedFee, fees.feeFor(10_000L, distanceKm));
    }

    @Test
    void returns1_500_whenDistanceIs3KmAndSubtotalIsBelowFreeDelivery() {
        assertEquals(1_500L, fees.feeFor(10_000L, 3));
    }

    @Test
    void returns2_500_whenDistanceIs4KmAndSubtotalIsBelowFreeDelivery() {
        assertEquals(2_500L, fees.feeFor(10_000L, 4));
    }

    @Test
    void returns4_000_whenDistanceIs15KmAndSubtotalIsBelowFreeDelivery() {
        assertEquals(4_000L, fees.feeFor(10_000L, 15));
    }

    @Test
    void returns0_whenSubtotalIsAboveFreeDeliveryAt15Km() {
        assertEquals(0L, fees.feeFor(30_001L, 15));
    }
}
