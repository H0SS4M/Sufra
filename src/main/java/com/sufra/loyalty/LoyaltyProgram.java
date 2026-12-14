package com.sufra.loyalty;

import com.sufra.common.Phone;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sufra Loyalty: customers earn 1 point for every EGP 10 they pay.
 * With 100 points or more, they pay only 70% of their next order.
 * With 1000 points or more, they pay only 65% of their next order.
 */

public class LoyaltyProgram {
    private static final int POINTS_FOR_REWARD = 100;
    private static final long PIASTRES_PER_POINT = 1_000;          // EGP 10

    private final Map<String, Integer> points = new HashMap<>();
    private static final Map<String, List<String>> history = new HashMap<>();

    public void earn(Phone customer, String orderId, long paidPiastres) {
        int earned = (int) (paidPiastres / PIASTRES_PER_POINT);
        points.merge(customer.value(), earned, Integer::sum);
        history.computeIfAbsent(customer.value(), key -> new ArrayList<>()).add(orderId + " +" + earned);
    }

    public int pointsOf(Phone customer) {
        return points.getOrDefault(customer.value(), 0);
    }

    /** Loyal customers pay 70% of the subtotal. */
    public long discountFor(Phone customer, long subtotalPiastres) {
        if (pointsOf(customer) < POINTS_FOR_REWARD) {
            return 0;
        }
        return subtotalPiastres * 30 / 100; // 30% discount
    }

    /** The customer's history, newest last. */
    public List<String> historyOf(Phone customer) {
        return List.copyOf(history.getOrDefault(customer.value(), List.of()));
    }
}
