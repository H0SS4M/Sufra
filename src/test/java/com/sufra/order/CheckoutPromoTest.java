package com.sufra.order;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.pricing.DeliveryFeeCalculator;
import com.sufra.pricing.InvalidPromoException;
import com.sufra.pricing.PromoEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CheckoutPromoTest {
    @Test
    void checkoutOnlyRedeemsThePromoOnceAfterValidatingDelivery() {
        Checkout checkout = new Checkout(new DeliveryFeeCalculator(), new PromoEngine());

        assertThrows(IllegalArgumentException.class, () -> checkout.price(order("SF-1"), 16, "SUFRA20"));
        assertEquals(4_000, checkout.price(order("SF-2"), 3, "SUFRA20").getDiscount());
        assertThrows(InvalidPromoException.class, () -> checkout.price(order("SF-3"), 3, "SUFRA20"));
    }

    private static Order order(String id) {
        Order order = new Order(id, new Phone("01012345678"));
        order.addLine(new MenuItem("KSH-L", "Koshary", 10_000, Category.MAIN), 2);
        return order;
    }
}
