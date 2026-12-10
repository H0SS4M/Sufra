package com.sufra.order;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {
    private final MenuItem koshary = new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN);
    private final Order order = new Order("SF-1", new Phone("01012345678"));

    @Test
    void subtotalAddsUpTheLines() {
        order.addLine(koshary, 2);
        order.addLine(koshary, 1);

        assertEquals(25_500, order.subtotalPiastres());
    }

    @Test
    void quantityAboveTwentyIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> order.addLine(koshary, 21));

        assertEquals("Quantity must be 1 to 20: 21", error.getMessage());
    }

    @Test
    void emptyOrderCannotStartPreparing() {
        IllegalStateException error = assertThrows(IllegalStateException.class, order::startPreparing);

        assertEquals("Cannot prepare an empty order", error.getMessage());
    }

    @Test
    void orderOutForDeliveryCannotBeCancelled() {
        order.addLine(koshary, 1);
        order.startPreparing();
        order.dispatch();

        IllegalStateException error = assertThrows(IllegalStateException.class, order::cancel);

        assertEquals("Cannot cancel an order that is OUT_FOR_DELIVERY", error.getMessage());
    }
}
