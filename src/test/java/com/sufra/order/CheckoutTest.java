package com.sufra.order;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.pricing.DeliveryFeeCalculator;
import com.sufra.pricing.PromoEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CheckoutTest {

    @Test
    void appliesTheCodeAndTheDeliveryFee() {
        Checkout checkout = new Checkout(new DeliveryFeeCalculator(), new PromoEngine());
        Order order = new Order("SF-10", new Phone("01012345678"));
        order.addLine(new MenuItem("MLK-R", "Molokhia with rice", 12_000, Category.MAIN), 2);   // EGP 240

        Receipt receipt = checkout.price(order, 5, "SUFRA20");

        assertEquals(4_800, receipt.getDiscount());
        assertEquals(2_500, receipt.getDeliveryFee());
        assertEquals(21_700, receipt.getTotal());
    }
}
