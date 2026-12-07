package tests;

import com.sufra.pricing.DeliveryFeeCalculator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeliveryFeeCalculatorTest {

    @Test
    void testFreeDeliveryForExact300EGP() {
        DeliveryFeeCalculator calculator = new DeliveryFeeCalculator();

        // Subtotal is exactly 300 EGP (30000 piastres)
        long subtotal = 30000;
        int distance = 9; // within delivery zone

        long deliveryFee = calculator.feeFor(subtotal, distance);

        // Assert that delivery fee is 0 for exactly 300 EGP
        assertEquals(0, deliveryFee, "Delivery fee should be free for orders of exactly 300 EGP or more.");
    }
}