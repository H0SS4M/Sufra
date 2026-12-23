package com.sufra.stats;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.order.Order;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LiveStatsTest {

    private final LiveStats stats = new LiveStats();
    private final Phone aya = new Phone("01012345678");
    private final Phone karim = new Phone("01198765432");

    @Test
    void countsOrders() {
        stats.record(order("SF-1", aya, Category.MAIN, 8_500));
        stats.record(order("SF-2", karim, Category.MAIN, 8_500));

        assertEquals(2, stats.ordersToday());
    }

    @Test
    void addsRevenuePerCategory() {
        stats.record(order("SF-1", aya, Category.MAIN, 8_500));
        stats.record(order("SF-2", aya, Category.DESSERT, 6_500));
        stats.record(order("SF-3", karim, Category.MAIN, 9_000));

        assertEquals(17_500, stats.revenueFor(Category.MAIN));
        assertEquals(6_500, stats.revenueFor(Category.DESSERT));
        assertEquals(0, stats.revenueFor(Category.DRINK));
    }

    @Test
    void countsOrdersPerCustomer() {
        stats.record(order("SF-1", aya, Category.MAIN, 8_500));
        stats.record(order("SF-2", aya, Category.MAIN, 8_500));
        stats.record(order("SF-3", karim, Category.MAIN, 8_500));

        assertEquals(2, stats.ordersBy(aya));
        assertEquals(1, stats.ordersBy(karim));
    }

    @Test
    void anEmptyDayIsZero() {
        assertEquals(0, stats.ordersToday());
        assertEquals(0, stats.ordersBy(aya));
    }

    static Order order(String id, Phone customer, Category category, long price) {
        Order order = new Order(id, customer);
        order.addLine(new MenuItem("D-" + id, "Dish", price, category), 1);
        return order;
    }
}
