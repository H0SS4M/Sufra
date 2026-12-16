package com.sufra.pricing;

import com.sufra.common.Egp;
import com.sufra.common.Phone;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Sufra has one promo code for now: SUFRA20.
 * 20% off the subtotal, for orders of EGP 150.00 or more, and never more than EGP 50.00.
 */
public class PromoEngine {
    public static final String SUFRA20 = "SUFRA20";
    public static final int PERCENT = 20;
    public static final long MIN_ORDER = 15_000L;    // EGP 150.00
    public static final long MAX_DISCOUNT = 5_000L;  // EGP 50.00

    private final Map<Phone, Set<String>> usedCodes = new HashMap<>();

    /** No code (null or blank) means no discount. */
    public long discountFor(String code, long subtotalPiastres) {
        if (code == null || code.isBlank()) {
            return 0;
        }
        if (!SUFRA20.equals(normalize(code))) {
            throw new InvalidPromoException("Unknown promo code: " + code);
        }
        if (subtotalPiastres < MIN_ORDER) {
            throw new InvalidPromoException("SUFRA20 needs an order of at least " + Egp.format(MIN_ORDER));
        }
        long discount = subtotalPiastres * PERCENT / 100;
        return Math.min(discount, MAX_DISCOUNT);
    }

    public synchronized long redeem(String code, long subtotalPiastres, Phone customer) {
        long discount = discountFor(code, subtotalPiastres);
        if (discount <= 0) {
            return discount;
        }

        Objects.requireNonNull(customer, "Customer phone is required");
        String normalizedCode = normalize(code);
        Set<String> customerCodes = usedCodes.computeIfAbsent(customer, phone -> new HashSet<>());
        if (!customerCodes.add(normalizedCode)) {
            throw new InvalidPromoException(normalizedCode + " was already used by " + customer.masked());
        }
        return discount;
    }

    public synchronized boolean hasUsed(Phone customer, String code) {
        return code != null && usedCodes.getOrDefault(customer, Set.of()).contains(normalize(code));
    }

    private static String normalize(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}
