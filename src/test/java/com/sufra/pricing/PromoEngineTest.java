package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// The minimum order and the EGP 50.00 cap are limits, so each one is tested right at the limit.
class PromoEngineTest {

    private final PromoEngine promos = new PromoEngine();

    @ParameterizedTest(name = "code \"{0}\" gives no discount")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void noCodeMeansNoDiscount(String code) {
        assertEquals(0, promos.discountFor(code, 20_000));
    }

    @Test
    void codeIsNotCaseSensitive() {
        assertEquals(4_000, promos.discountFor("sufra20", 20_000));
    }

    @Test
    void orderOfExactlyTheMinimumGetsTheDiscount() {
        assertEquals(3_000, promos.discountFor("SUFRA20", 15_000));
    }

    @Test
    void orderBelowTheMinimumIsRejected() {
        InvalidPromoException e = assertThrows(InvalidPromoException.class,
                () -> promos.discountFor("SUFRA20", 14_999));
        assertEquals("SUFRA20 needs an order of at least EGP 150.00", e.getMessage());
    }

    // 20% of 25_000 is exactly the EGP 50.00 cap
    @ParameterizedTest(name = "subtotal {0} piastres gets {1} piastres off")
    @CsvSource({"24995, 4999", "25000, 5000", "25005, 5000", "42000, 5000"})
    void discountNeverGoesAboveFiftyPounds(long subtotalPiastres, long expectedDiscount) {
        assertEquals(expectedDiscount, promos.discountFor("SUFRA20", subtotalPiastres));
    }

    @Test
    void unknownCodeIsRejected() {
        InvalidPromoException e = assertThrows(InvalidPromoException.class,
                () -> promos.discountFor("SUFRA50", 20_000));
        assertEquals("Unknown promo code: SUFRA50", e.getMessage());
    }
}
