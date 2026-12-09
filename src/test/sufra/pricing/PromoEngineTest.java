package test.sufra.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PromoEngineTest {

    private com.sufra.pricing.PromoEngine promos;

    @BeforeEach
    void setUp() {
        promos = new com.sufra.pricing.PromoEngine();
    }

    @Test
    void returns0_whenPromoCodeIsNull() {
        assertEquals(0L, promos.discountFor(null, 42_000L));
    }

    @ParameterizedTest(name = "blank code [{0}] discounts 0")
    @ValueSource(strings = {"", " ", "   "})
    void returns0_whenPromoCodeIsBlank(String code) {
        assertEquals(0L, promos.discountFor(code, 42_000L));
    }

    @ParameterizedTest(name = "{0} on {1} piastres discounts {2}")
    @CsvSource(value = {
            "SUFRA20, 20000, 4000",
            "sufra20, 20000, 4000",
            "  SUFRA20  , 20000, 4000",
            "SUFRA20, 15000, 3000",
            "SUFRA20, 100000, 5000"
    })
    void returnsCappedPercentDiscount_forSufra20(String code, long subtotalPiastres, long expectedDiscount) {
        assertEquals(expectedDiscount, promos.discountFor(code, subtotalPiastres));
    }

    @Test
    void throwsInvalidPromoExceptionWithMessage_whenCodeIsUnknown() {
        com.sufra.pricing.InvalidPromoException thrown = assertThrows(com.sufra.pricing.InvalidPromoException.class,
                () -> promos.discountFor("SAVE10", 20_000L));

        assertEquals("Unknown promo code: SAVE10", thrown.getMessage());
    }

    @Test
    void throwsInvalidPromoExceptionWithMessage_whenOrderIsBelow150Egp() {
        com.sufra.pricing.InvalidPromoException thrown = assertThrows(com.sufra.pricing.InvalidPromoException.class,
                () -> promos.discountFor("SUFRA20", 14_999L));

        assertEquals("SUFRA20 needs an order of at least EGP 150.00", thrown.getMessage());
    }
}
