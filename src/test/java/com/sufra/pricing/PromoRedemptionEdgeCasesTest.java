package com.sufra.pricing;

import com.sufra.common.Phone;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromoRedemptionEdgeCasesTest {
    private final PromoEngine promos = new PromoEngine();
    private final Phone customer = new Phone("01012345678");

    @Test
    void minimumSubtotalQualifiesAndRecordsTheCode() {
        assertEquals(3_000, promos.redeem("SUFRA20", 15_000, customer));
        assertTrue(promos.hasUsed(customer, "SUFRA20"));
    }

    @Test
    void unknownCodeHasAnExactErrorAndLeavesTheCustomerEligible() {
        InvalidPromoException exception = assertThrows(InvalidPromoException.class,
                () -> promos.redeem("FREEFOOD", 20_000, customer));

        assertEquals("Unknown promo code: FREEFOOD", exception.getMessage());
        assertFalse(promos.hasUsed(customer, "FREEFOOD"));
        assertEquals(4_000, promos.redeem("SUFRA20", 20_000, customer));
    }

    @Test
    void lookupUsesTheSameNormalizationAndDiscountRemainsCapped() {
        assertEquals(5_000, promos.redeem("  sufra20  ", 40_000, customer));
        assertTrue(promos.hasUsed(new Phone("01012345678"), " suFra20 "));
        assertFalse(promos.hasUsed(customer, null));
    }
}
