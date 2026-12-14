package com.sufra.loyalty;

import com.sufra.common.Phone;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LoyaltyProgramTest {

    @Test
    void earnsOnePointForEveryTenPounds() {
        LoyaltyProgram loyalty = new LoyaltyProgram();
        Phone aya = new Phone("01012345678");

        loyalty.earn(aya, "SF-1", 25_000);                      // EGP 250

        assertEquals(25, loyalty.pointsOf(aya));
    }

    @Test
    void loyalCustomersPaySeventyPercent() {
        LoyaltyProgram loyalty = new LoyaltyProgram();
        Phone omar = new Phone("01198765432");
        loyalty.earn(omar, "SF-2", 100_000);                    // EGP 1,000 -> 100 points

        assertEquals(3_000, loyalty.discountFor(omar, 10_000)); // 30% of EGP 100
    }

    @Test
    void newCustomersGetNoDiscount() {
        LoyaltyProgram loyalty = new LoyaltyProgram();

        assertEquals(0, loyalty.discountFor(new Phone("01234567890"), 10_000));
    }

    @Test
    void historyShowsEachOrder() {
        LoyaltyProgram loyalty = new LoyaltyProgram();
        Phone mona = new Phone("01555555555");
        loyalty.earn(mona, "SF-3", 5_000);

        assertEquals("SF-3 +5", loyalty.historyOf(mona).get(0));
    }
}
