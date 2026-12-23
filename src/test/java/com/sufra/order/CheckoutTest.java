package com.sufra.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.pricing.DeliveryFeeCalculator;
import com.sufra.pricing.PromoEngine;
import org.junit.jupiter.api.Test;

class CheckoutTest {

    private final Checkout checkout = new Checkout(new DeliveryFeeCalculator(), new PromoEngine());

    /** Mona's order SF-1003 from issue #1: EGP 300.00, 9 km away, no promo. */
    private Order monasOrder() {
        Order order = new Order("SF-1003", new Phone("01234567890"));
        order.addLine(new MenuItem("MLK-R", "Molokhia with rice", 12_000, Category.MAIN), 1);
        order.addLine(new MenuItem("HAW-1", "Hawawshi", 9_000, Category.MAIN), 1);
        order.addLine(new MenuItem("OMA-1", "Om Ali", 6_500, Category.DESSERT), 1);
        order.addLine(new MenuItem("SLD-T", "Tahini salad", 2_500, Category.SIDE), 1);
        return order;
    }

    @Test
    void monasEgp300OrderIsChargedNoDeliveryFee() {
        Receipt receipt = checkout.price(monasOrder(), 9, "");

        assertEquals(30_000L, receipt.getSubtotal());
        assertEquals(0L, receipt.getDeliveryFee());
        assertEquals(30_000L, receipt.getTotal());
    }

    @Test
    void freeDeliveryIsDecidedOnTheSubtotalBeforeTheDiscount() {
        Receipt receipt = checkout.price(monasOrder(), 9, "SUFRA20");

        assertEquals(5_000L, receipt.getDiscount());
        assertEquals(0L, receipt.getDeliveryFee());
        assertEquals(25_000L, receipt.getTotal());
    }

    @Test
    void emptyOrderCannotBeCheckedOut() {
        Order empty = new Order("SF-2000", new Phone("01012345678"));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> checkout.price(empty, 5, null));

        assertEquals("Cannot check out an empty order", error.getMessage());
    }
}
