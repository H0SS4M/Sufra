package com.sufra.pricing;

import com.sufra.common.Phone;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Issue D acceptance tests. Note: every test builds a NEW Phone object for the same number. */
class PromoOncePerCustomerTest {

    private PromoEngine promos;

    @BeforeEach
    void setUp() {
        promos = new PromoEngine();
    }

    @AfterEach
    void tearDown() {
        PromoEngine.usedCodes.clear();
    }
    @Test
    void twoPhoneObjectsWithTheSameNumberAreEqual() {
        Phone aya = new Phone("01012345678");
        Phone ayaAgain = new Phone("01012345678");

        assertEquals(aya, ayaAgain);
        assertEquals(aya.hashCode(), ayaAgain.hashCode());
    }

    @Test
    void aSetCountsTheSamePhoneOnce() {
        Set<Phone> phones = new HashSet<>();
        phones.add(new Phone("01012345678"));
        phones.add(new Phone("01012345678"));

        assertEquals(1, phones.size());
    }

    @Test
    void firstUseGivesTheDiscount() {
        assertEquals(4_000, promos.redeem("SUFRA20", 20_000, new Phone("01012345678")));
    }

    @Test
    void secondUseBySameCustomerIsRefused() {
        promos.redeem("SUFRA20", 20_000, new Phone("01012345678"));

        InvalidPromoException e = assertThrows(InvalidPromoException.class,
                () -> promos.redeem("sufra20", 30_000, new Phone("01012345678")));
        assertEquals("SUFRA20 was already used by 010****5678", e.getMessage());
    }

    @Test
    void anotherCustomerCanStillUseIt() {
        promos.redeem("SUFRA20", 20_000, new Phone("01012345678"));

        assertEquals(4_000, promos.redeem("SUFRA20", 20_000, new Phone("01198765432")));
    }

    @Test
    void aRefusedAttemptDoesNotUseUpTheCode() {
        Phone omar = new Phone("01198765432");
        assertThrows(InvalidPromoException.class, () -> promos.redeem("SUFRA20", 10_000, omar));   // below EGP 150

        assertFalse(promos.hasUsed(new Phone("01198765432"), "SUFRA20"));
        assertEquals(4_000, promos.redeem("SUFRA20", 20_000, new Phone("01198765432")));
        assertTrue(promos.hasUsed(new Phone("01198765432"), "SUFRA20"));
    }

    @Test
    void noCodeIsNeverRecorded() {
        Phone aya = new Phone("01012345678");

        assertEquals(0, promos.redeem(null, 50_000, aya));
        assertEquals(0, promos.redeem(" ", 50_000, aya));
    }

    @Test
    void orderAtMinimumAmountCanUseThePromo(){
        long discount = promos.redeem("SUFRA20", 15_000, new Phone("01012345678"));
        assertEquals(3_000, discount);
        assertTrue(promos.hasUsed(new Phone("01012345678"), "SUFRA20"));
    }

    @Test
    void anUnknownPromoCodeIsRejectedAndNotRecorded(){
        Phone customer = new Phone("01211112222");

        InvalidPromoException ex = assertThrows(InvalidPromoException.class,
                () -> promos.redeem("SAVE50", 25_000, customer));

        assertEquals("Unknown promo code: SAVE50", ex.getMessage());
        assertFalse(promos.hasUsed(customer, "SAVE50"));
        assertFalse(promos.hasUsed(customer, "SUFRA20"));
        
    }

    @Test
    void hasUsedIgnoresCaseAndSurroundingSpaces(){
        promos.redeem("  sufra20  ", 30_000, new Phone("01099998888"));

        assertTrue(promos.hasUsed(new Phone("01099998888"), "sufra20"));
        assertTrue(promos.hasUsed(new Phone("01099998888"), " SUFRA20 "));
        assertFalse(promos.hasUsed(new Phone("01099998888"), " "));
        assertFalse(promos.hasUsed(new Phone("01099998888"), null));
    }

}