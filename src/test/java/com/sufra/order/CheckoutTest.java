package com.sufra.order;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.pricing.DeliveryFeeCalculator;
import com.sufra.pricing.PromoEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CheckoutTest {

    private Checkout checkout;
    private Order order;

    @BeforeEach
    void setUp() {
        checkout = new Checkout(new DeliveryFeeCalculator(), new PromoEngine());
        order = new Order("SF-1003", new Phone("01234567890"));
    }

    @Test
    void sf1003_exactlyEgp300_9km_hasNoDeliveryFeeAndTotalsEgp300() {
        order.addLine(new MenuItem("TST-1", "Test platter", 30_000, Category.MAIN), 1);

        Receipt receipt = checkout.price(order, 9, null);

        assertEquals(0L, receipt.getDeliveryFee());
        assertEquals(30_000L, receipt.getTotal());
    }

    @Test
    void chargesDeliveryOnTop_whenSubtotalIsJustBelowEgp300() {
        order.addLine(new MenuItem("TST-1", "Test platter", 29_999, Category.MAIN), 1);

        Receipt receipt = checkout.price(order, 9, null);

        assertEquals(33_999L, receipt.getTotal());
    }

    @Test
    void decidesFreeDeliveryBeforeTheDiscount() {
        order.addLine(new MenuItem("TST-1", "Test platter", 42_000, Category.MAIN), 1);

        Receipt receipt = checkout.price(order, 2, "SUFRA20");

        assertEquals(0L, receipt.getDeliveryFee());
        assertEquals(37_000L, receipt.getTotal());
    }

    @Test
    void refusesToCheckOutAnEmptyOrder() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> checkout.price(order, 2, null));
        assertEquals("Cannot check out an empty order", e.getMessage());
    }
}