package com.sufra.kitchen;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** A discount on some days, between two times, for example a weekday lunch deal. */
public record HappyHour(String name, List<DayOfWeek> days, LocalTime from, LocalTime to, int percent) {

    public HappyHour {
        if (days == null || days.isEmpty()) {
            throw new IllegalArgumentException("A happy hour needs at least one day");
        }
        if (percent < 1 || percent > 50) {
            throw new IllegalArgumentException("Happy hour percent must be 1 to 50");
        }
    }

    public boolean isActiveAt(LocalDateTime moment) {
        LocalTime time = moment.toLocalTime();
        return days.contains(moment.getDayOfWeek()) && !time.isBefore(from) && time.isBefore(to);
    }
}
