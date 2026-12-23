package com.sufra.pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PromoEngineTest {

    private final PromoEngine promo = new PromoEngine();

    @Test
    void noCodeGivesNoDiscount() {
        assertEquals(0L, promo.discountFor(null, 20_000L));
    }

    @Test
    void sufra20GivesTwentyPercent() {
        assertEquals(3_000L, promo.discountFor("SUFRA20", 15_000L));
    }

    @Test
    void sufra20DiscountIsCappedAt50() {
        assertEquals(5_000L, promo.discountFor("SUFRA20", 42_000L));
    }

    @Test
    void unknownCodeIsRejectedWithItsName() {
        InvalidPromoException e = assertThrows(InvalidPromoException.class,
                () -> promo.discountFor("WRONG", 20_000L));
        assertEquals("Unknown promo code: WRONG", e.getMessage());
    }
}