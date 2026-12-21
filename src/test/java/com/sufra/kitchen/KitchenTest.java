package com.sufra.kitchen;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SUNDAY;
import static java.time.DayOfWeek.THURSDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KitchenTest {

    private final OpeningHours hours = new OpeningHours(LocalTime.of(12, 0), LocalTime.of(2, 0));
    private final HappyHour lunch = new HappyHour("Lunch deal",
            List.of(SUNDAY, MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, THURSDAY),
            LocalTime.of(13, 0), LocalTime.of(16, 0), 15);
    private final Kitchen kitchen = new Kitchen(hours, List.of(lunch));

    @Test
    void openInTheAfternoonAndAtNight() {
        assertTrue(hours.isOpenAt(LocalTime.of(13, 0)));
        assertTrue(hours.isOpenAt(LocalTime.of(23, 30)));
    }

    @Test
    void closedInTheMorning() {
        assertFalse(hours.isOpenAt(LocalTime.of(11, 0)));
    }

    @Test
    void opensExactlyAtNoon() {
        assertTrue(hours.isOpenAt(LocalTime.of(12, 0)));
    }

    @Test
    void lunchDealOnAWeekday() {
        LocalDateTime mondayLunch = LocalDateTime.of(2026, 12, 21, 14, 0);

        assertEquals("Lunch deal", kitchen.happyHourAt(mondayLunch).orElseThrow().name());
        assertEquals(3_000, kitchen.happyHourDiscount(mondayLunch, 20_000));
    }

    @Test
    void noLunchDealOnFriday() {
        assertTrue(kitchen.happyHourAt(LocalDateTime.of(2026, 12, 25, 14, 0)).isEmpty());
    }

    @Test
    void aHappyHourNeedsASensiblePercent() {
        assertThrows(IllegalArgumentException.class, () -> new HappyHour("Too good", List.of(MONDAY),
                LocalTime.of(13, 0), LocalTime.of(16, 0), 80));
    }
}
