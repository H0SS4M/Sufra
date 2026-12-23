package com.sufra.stats;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.order.Order;
import com.sufra.order.OrderLine;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Live numbers for the kitchen screen: orders today, revenue per category, orders per customer.
 * Checkout calls record(order) from many threads at the same time.
 */
public class LiveStats {
    private long ordersToday;
    private final Map<Category, Long> revenueByCategory = new HashMap<>();
    private final Map<Phone, Integer> ordersByCustomer = new ConcurrentHashMap<>();

    public void record(Order order) {
        ordersToday++;
        for (int i = 0; i < order.getLineCount(); i++) {
            OrderLine line = order.getLine(i);
            revenueByCategory.merge(line.getItem().getCategory(), line.lineTotalPiastres(), Long::sum);
        }
        int previous = ordersByCustomer.getOrDefault(order.getCustomer(), 0);
        ordersByCustomer.put(order.getCustomer(), previous + 1);
    }

    /** Records a batch at the end of a shift. One thread per order, so it finishes fast. */
    public void recordAll(List<Order> orders) {
        for (Order order : orders) {
            new Thread(() -> record(order)).start();
        }
    }

    public synchronized long ordersToday() {
        return ordersToday;
    }

    public long revenueFor(Category category) {
        return revenueByCategory.getOrDefault(category, 0L);
    }

    public int ordersBy(Phone customer) {
        return ordersByCustomer.getOrDefault(customer, 0);
    }
}
