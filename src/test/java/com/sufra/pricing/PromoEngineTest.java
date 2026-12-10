package com.sufra.pricing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PromoEngineTest {
    private final PromoEngine promos = new PromoEngine();

    @ParameterizedTest
    @CsvSource({"15000, 3000", "20000, 4000", "25000, 5000", "100000, 5000"})
    void sufra20TakesTwentyPercentUpTo50(long subtotal, long expectedDiscount) {
        assertEquals(expectedDiscount, promos.discountFor("SUFRA20", subtotal));
    }

    @Test
    void codeIsNotCaseSensitive() {
        assertEquals(4_000, promos.discountFor("sufra20", 20_000));
    }

    @Test
    void noCodeMeansNoDiscount() {
        assertEquals(0, promos.discountFor(null, 20_000));
        assertEquals(0, promos.discountFor("  ", 20_000));
    }

    @Test
    void orderBelowTheMinimumIsRejected() {
        InvalidPromoException error = assertThrows(InvalidPromoException.class,
                () -> promos.discountFor("SUFRA20", 14_999));

        assertEquals("SUFRA20 needs an order of at least EGP 150.00", error.getMessage());
    }

    @Test
    void unknownCodeIsRejected() {
        InvalidPromoException error = assertThrows(InvalidPromoException.class,
                () -> promos.discountFor("FREE", 20_000));

        assertEquals("Unknown promo code: FREE", error.getMessage());
    }
}
