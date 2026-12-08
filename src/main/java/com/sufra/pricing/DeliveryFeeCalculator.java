package com.sufra.pricing;
public class DeliveryFeeCalculator {
    public static final long FREE_DELIVERY_FROM = 30_000L;   // EGP 300.00
    public static final int MAX_DISTANCE_KM = 15;

    public long feeFor(long subtotalPiastres, int distanceKm) {
        if (distanceKm < 1 || distanceKm > MAX_DISTANCE_KM) {
            throw new IllegalArgumentException("Outside the delivery zone: " + distanceKm + " km");
        }
        if (subtotalPiastres >= FREE_DELIVERY_FROM) {
            return 0;
        }
        if (distanceKm <= 3) {
            return 1_500;    // EGP 15
        }
        if (distanceKm <= 7) {
            return 2_500;    // EGP 25
        }
        return 4_000;        // EGP 40
    }
}
