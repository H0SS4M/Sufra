import com.sufra.pricing.DeliveryFeeCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DeliveryFeeCalculatorTests {
    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    @Test
    void feeFor_feesAtExactly3000_freeDelivery() {
        assertEquals(0, calculator.feeFor(30_000, 10));
    }

    @Test
    void feeFor_feesAbove3000_freeDelivery() {
        assertEquals(0, calculator.feeFor(30_001, 10));
    }

    @Test
    void feeFor_feesBelow3000_freeDelivery() {
        assertEquals(4_000, calculator.feeFor(29_999, 10));
    }

    @Test
    void feeFor_distanceBeyond15Km_throwsOutsideTheDeliveryZone() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000, 16));

        assertEquals("Outside the delivery zone: 16 km", exception.getMessage());
    }

    @Test
    void feeFor_distanceBelow1Km_throwsOutsideTheDeliveryZone() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(10_000, 0));

        assertEquals("Outside the delivery zone: 0 km", exception.getMessage());
    }

    @Test
    void feeFor_freeDeliverySubtotalButOutsideTheZone_stillThrows() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.feeFor(30_000, 20));

        assertEquals("Outside the delivery zone: 20 km", exception.getMessage());
    }

    @ParameterizedTest(name = "{1} km below EGP 300 costs {0} piastres")
    @CsvSource({
            "1500,  1",
            "1500,  3",
            "2500,  4",
            "2500,  7",
            "4000,  8",
            "4000, 15"
    })
    void feeFor_subtotalBelowEgp300_chargesTheFeeOfTheDistanceBand(long expectedFee, int distanceKm) {
        assertEquals(expectedFee, calculator.feeFor(10_000, distanceKm));
    }

}