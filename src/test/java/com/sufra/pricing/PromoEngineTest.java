package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PromoEngineTest {
    private final PromoEngine promos = new PromoEngine();

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void blankPromoCodesGiveNoDiscount(String code) {
        assertEquals(0, promos.discountFor(code, 20_000));
    }

    @Test
    void promoCodeIsCaseInsensitive() {
        assertEquals(3_000, promos.discountFor("sufra20", 15_000));
    }

    @Test
    void appliesTwentyPercentDiscount() {
        assertEquals(4_000, promos.discountFor("SUFRA20", 20_000));
    }

    @Test
    void capsDiscountAtFiftyPounds() {
        assertEquals(5_000, promos.discountFor("SUFRA20", 100_000));
    }

    @Test
    void rejectsUnknownPromoWithMessage() {
        InvalidPromoException exception = assertThrows(
                InvalidPromoException.class, () -> promos.discountFor("NOTREAL", 20_000));

        assertEquals("Unknown promo code: NOTREAL", exception.getMessage());
    }

    @Test
    void rejectsOrdersBelowMinimumWithMessage() {
        InvalidPromoException exception = assertThrows(
                InvalidPromoException.class, () -> promos.discountFor("SUFRA20", 14_999));

        assertEquals("SUFRA20 needs an order of at least EGP 150.00", exception.getMessage());
    }
}
