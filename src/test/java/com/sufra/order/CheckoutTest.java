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

    @Test
    void pricesOrderSF1003AtExactly300EgpWithFreeDelivery() {
        Order mona = new Order("SF-1003", new Phone("01234567890"));
        mona.addLine(new MenuItem("MLK-R", "Molokhia with rice", 12_000, Category.MAIN), 1);
        mona.addLine(new MenuItem("HAW-1", "Hawawshi", 9_000, Category.MAIN), 1);
        mona.addLine(new MenuItem("OMA-1", "Om Ali", 6_500, Category.DESSERT), 1);
        mona.addLine(new MenuItem("SLD-T", "Tahini salad", 2_500, Category.SIDE), 1);

        Receipt receipt = checkout.price(mona, 9, "");

        assertEquals(30_000L, receipt.getSubtotal());
        assertEquals(0L, receipt.getDiscount());
        assertEquals(0L, receipt.getDeliveryFee());
        assertEquals(30_000L, receipt.getTotal());
    }

    @Test
    void decidesFreeDeliveryUsingSubtotalBeforePromoDiscount() {
        Order order = new Order("SF-2001", new Phone("01012345678"));
        order.addLine(new MenuItem("MLK-R", "Molokhia with rice", 15_000, Category.MAIN), 2);

        Receipt receipt = checkout.price(order, 9, "SUFRA20");

        assertEquals(30_000L, receipt.getSubtotal());
        assertEquals(5_000L, receipt.getDiscount());
        assertEquals(0L, receipt.getDeliveryFee());
        assertEquals(25_000L, receipt.getTotal());
    }

    @Test
    void rejectsEmptyOrderCheckoutWithClearMessage() {
        Order empty = new Order("SF-2002", new Phone("01012345678"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> checkout.price(empty, 5, null)
        );
        assertEquals("Cannot check out an empty order", exception.getMessage());
    }
}
