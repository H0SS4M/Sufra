package com.sufra.order;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.pricing.DeliveryFeeCalculator;
import com.sufra.pricing.PromoEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CheckoutTest {

    private final Checkout checkout = new Checkout(new DeliveryFeeCalculator(), new PromoEngine());

    private static Order orderWithSubtotal(long pricePiastres) {
        Order order = new Order("SF-TEST", new Phone("01234567890"));
        order.addLine(new MenuItem("ITEM-1", "Test dish", pricePiastres, Category.MAIN), 1);
        return order;
    }

    // Issue #1, end to end: SF-1003 (Mona), subtotal EGP 300.00, 9 km, no promo
    @Test
    void orderOfExactlyEgp300At9KmIsChargedNoDeliveryFee() {
        Order mona = new Order("SF-1003", new Phone("01234567890"));
        mona.addLine(new MenuItem("MLK-R", "Molokhia with rice", 12_000, Category.MAIN), 1);
        mona.addLine(new MenuItem("HAW-1", "Hawawshi", 9_000, Category.MAIN), 1);
        mona.addLine(new MenuItem("OMA-1", "Om Ali", 6_500, Category.DESSERT), 1);
        mona.addLine(new MenuItem("SLD-T", "Tahini salad", 2_500, Category.SIDE), 1);

        Receipt receipt = checkout.price(mona, 9, null);

        assertEquals(0, receipt.getDeliveryFee());
        assertEquals(30_000, receipt.getTotal());
    }

    @Test
    void orderBelowEgp300PaysTheDistanceFee() {
        Receipt receipt = checkout.price(orderWithSubtotal(23_000), 6, null);

        assertEquals(2_500, receipt.getDeliveryFee());
        assertEquals(25_500, receipt.getTotal());
    }

    @Test
    void freeDeliveryIsDecidedOnTheSubtotalBeforeTheDiscount() {
        // EGP 310.00 with SUFRA20: discount capped at EGP 50.00, but delivery stays free
        Receipt receipt = checkout.price(orderWithSubtotal(31_000), 9, "SUFRA20");

        assertEquals(5_000, receipt.getDiscount());
        assertEquals(0, receipt.getDeliveryFee());
        assertEquals(26_000, receipt.getTotal());
    }

    @Test
    void emptyOrderCannotBeCheckedOut() {
        Order empty = new Order("SF-EMPTY", new Phone("01234567890"));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> checkout.price(empty, 5, null));
        assertEquals("Cannot check out an empty order", e.getMessage());
    }
}
