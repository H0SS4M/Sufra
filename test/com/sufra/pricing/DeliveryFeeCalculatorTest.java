package test.com.sufra.pricing;

import com.sufra.pricing.DeliveryFeeCalculator;

public class DeliveryFeeCalculatorTest {
    public static void main(String[] args) {
        DeliveryFeeCalculator calc = new DeliveryFeeCalculator();

        assert calc.feeFor(29_999, 9) == 4_000;
        assert calc.feeFor(30_000, 9) == 0;
        assert calc.feeFor(30_001, 9) == 0;

    }
    
}