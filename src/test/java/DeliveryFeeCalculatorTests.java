import com.sufra.pricing.DeliveryFeeCalculator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class DeliveryFeeCalculatorTests {
    private final DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

    @Test
    void feeFor_feesAtExactly3000_freeDelivery() {
        Assertions.assertEquals(0, calculator.feeFor(30_000, 10));
    }

    @Test
    void feeFor_feesAbove3000_freeDelivery() {
        Assertions.assertEquals(0, calculator.feeFor(30_001, 10));
    }

    @Test
    void feeFor_feesBelow3000_freeDelivery() {
        Assertions.assertEquals(4_000, calculator.feeFor(29_999, 10));
    }
}