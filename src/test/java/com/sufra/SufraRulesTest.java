package com.sufra;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.order.Order;
import com.sufra.order.OrderStatus;
import com.sufra.pricing.InvalidPromoException;
import com.sufra.pricing.PromoEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class SufraRulesTest {
    private final MenuItem item = new MenuItem("KSH-L", "Koshary", 8_500, Category.MAIN);
    private final Order order = new Order("SF-1", new Phone("01012345678"));

    @ParameterizedTest
    @ValueSource(ints = {0, 21})
    void rejectsBadQuantity(int quantity) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> order.addLine(item, quantity));
        assertEquals("Quantity must be 1 to 20: " + quantity, e.getMessage());
    }

    @Test
    void rejectsEleventhLine() {
        for (int i = 0; i < 10; i++) {
            order.addLine(item, 1);
        }
        assertThrows(IllegalStateException.class, () -> order.addLine(item, 1));
    }

    @Test
    void movesThroughStatuses() {
        order.addLine(item, 1);
        order.startPreparing();
        order.dispatch();
        order.deliver();
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void promoIsCappedAt50() {
        assertEquals(5_000L, new PromoEngine().discountFor("SUFRA20", 30_000L));
    }

    @Test
    void promoNeedsMinimumOrder() {
        InvalidPromoException e = assertThrows(InvalidPromoException.class,
                () -> new PromoEngine().discountFor("SUFRA20", 14_999L));
        assertTrue(e.getMessage().startsWith("SUFRA20 needs an order of at least"));
    }
}
