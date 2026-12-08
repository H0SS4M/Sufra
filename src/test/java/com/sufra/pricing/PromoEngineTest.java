package com.sufra.pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PromoEngineTest {

    private final PromoEngine promoEngine = new PromoEngine();

    @Test
    void blankPromoCodeReturnsZeroDiscount() {
        long discount = promoEngine.discountFor("   ", 20_000L);

        assertEquals(0L, discount);
    }

    @Test
    void validPromoCodeAppliesTwentyPercentDiscount() {
        long discount = promoEngine.discountFor("SUFRA20", 15_000L);

        assertEquals(3_000L, discount);
    }

    @Test
    void promoDiscountIsCappedAtFiftyEgp() {
        long discount = promoEngine.discountFor("sufra20", 40_000L);

        assertEquals(5_000L, discount);
    }

    @Test
    void unknownPromoCodeThrowsWithMessage() {
        InvalidPromoException ex = assertThrows(
                InvalidPromoException.class,
                () -> promoEngine.discountFor("SAVE50", 20_000L)
        );

        assertEquals("Unknown promo code: SAVE50", ex.getMessage());
    }

    @Test
    void subtotalBelowMinimumOrderThrowsWithMessage() {
        InvalidPromoException ex = assertThrows(
                InvalidPromoException.class,
                () -> promoEngine.discountFor("SUFRA20", 14_999L)
        );

        assertEquals("SUFRA20 needs an order of at least EGP 150.00", ex.getMessage());
    }
}
