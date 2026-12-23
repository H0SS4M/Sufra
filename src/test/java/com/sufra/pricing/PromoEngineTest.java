package com.sufra.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class PromoEngineTest {

    private final PromoEngine promos = new PromoEngine();

    @ParameterizedTest(name = "code \"{0}\" gives no discount")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void missingCodeGivesNoDiscount(String code) {
        assertEquals(0L, promos.discountFor(code, 42_000L));
    }

    @ParameterizedTest(name = "\"{0}\" is accepted")
    @ValueSource(strings = {"SUFRA20", "sufra20", "Sufra20", " SUFRA20 "})
    void codeIsNotCaseSensitive(String code) {
        assertEquals(4_000L, promos.discountFor(code, 20_000L));
    }

    @Test
    void discountIsTwentyPercentOfTheSubtotal() {
        assertEquals(3_000L, promos.discountFor("SUFRA20", 15_000L));
    }

    @Test
    void discountNeverExceedsEgp50() {
        assertEquals(5_000L, promos.discountFor("SUFRA20", 42_000L));
    }

    @Test
    void unknownCodeIsRejectedWithItsName() {
        InvalidPromoException error = assertThrows(InvalidPromoException.class,
                () -> promos.discountFor("SUFRA50", 42_000L));

        assertEquals("Unknown promo code: SUFRA50", error.getMessage());
    }

    @Test
    void orderOnePiastreBelowEgp150IsRejected() {
        InvalidPromoException error = assertThrows(InvalidPromoException.class,
                () -> promos.discountFor("SUFRA20", 14_999L));

        assertEquals("SUFRA20 needs an order of at least EGP 150.00", error.getMessage());
    }
}
