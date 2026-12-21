package com.sufra.kitchen;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Answers two questions for the app:
 * - Can a customer order right now? (Sufra is in Cairo.)
 * - Is there a happy hour at a given moment, and how much does it take off?
 */
public class Kitchen {
    private final OpeningHours hours;
    private final List<HappyHour> happyHours;

    public Kitchen(OpeningHours hours, List<HappyHour> happyHours) {
        this.hours = hours;
        this.happyHours = List.copyOf(happyHours);
    }

    public boolean isOpenNow() {
        return hours.isOpenAt(LocalTime.now());
    }

    public Optional<HappyHour> happyHourAt(LocalDateTime moment) {
        for (HappyHour happyHour : happyHours) {
            if (happyHour.isActiveAt(moment)) {
                return Optional.of(happyHour);
            }
        }
        return Optional.empty();
    }

    /** Discount in piastres for an order placed at this moment. */
    public long happyHourDiscount(LocalDateTime moment, long subtotalPiastres) {
        HappyHour happyHour = happyHourAt(moment).get();
        return subtotalPiastres * happyHour.percent() / 100;
    }
}
