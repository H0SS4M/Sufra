package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PromoEngineTest {

    private final PromoEngine promoEngine = new PromoEngine();

    @ParameterizedTest
    @CsvSource({
            "SUFRA20, 15000, 3000",
            "SUFRA20, 18000, 3600",
            "SUFRA20, 25000, 5000",
            "SUFRA20, 40000, 5000",
            "' sufra20 ', 20000, 4000"
    })
    void appliesTwentyPercentDiscountUpToCap(String code, long subtotalPiastres, long expectedDiscount) {
        assertEquals(expectedDiscount, promoEngine.discountFor(code, subtotalPiastres));
    }

    @Test
    void returnsZeroDiscountWhenPromoCodeIsNull() {
        assertEquals(0L, promoEngine.discountFor(null, 20_000L));
    }

    @Test
    void returnsZeroDiscountWhenPromoCodeIsBlank() {
        assertEquals(0L, promoEngine.discountFor("   ", 20_000L));
    }

    @Test
    void throwsWhenPromoCodeIsUnknownWithMessage() {
        InvalidPromoException ex = assertThrows(
                InvalidPromoException.class,
                () -> promoEngine.discountFor("SUFRA21", 18_000L)
        );
        assertEquals("Unknown promo code: SUFRA21", ex.getMessage());
    }

    @Test
    void throwsWhenSubtotalIsBelowMinimumWithMessage() {
        InvalidPromoException ex = assertThrows(
                InvalidPromoException.class,
                () -> promoEngine.discountFor("SUFRA20", 14_999L)
        );
        assertEquals("SUFRA20 needs an order of at least EGP 150.00", ex.getMessage());
    }
}
