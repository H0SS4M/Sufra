package com.sufra.pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PromoEngineTest {

    private final PromoEngine promos = new PromoEngine();

    @Test
    void sufra20GivesTwentyPercent() {
        assertEquals(4_000, promos.discountFor("SUFRA20", 20_000));
    }

    @Test
    void discountIsCappedAtFiftyPounds() {
        assertEquals(5_000, promos.discountFor("SUFRA20", 40_000));
    }

    @Test
    void unknownCodeIsRefused() {
        assertThrows(InvalidPromoException.class, () -> promos.discountFor("FREEFOOD", 20_000));
    }
}
