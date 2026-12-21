package com.sufra.kitchen;

import java.time.LocalTime;

/** When the kitchen takes orders. Sufra cooks late: 12:00 PM to 2:00 AM. */
public record OpeningHours(LocalTime opens, LocalTime closes) {

    public OpeningHours {
        if (opens == null || closes == null || opens.equals(closes)) {
            throw new IllegalArgumentException("Opening and closing times are required and must differ");
        }
    }

    public boolean isOpenAt(LocalTime time) {
        boolean overnight = closes.isBefore(opens);
        return !time.isBefore(opens) && (overnight || time.isBefore(closes));
    }
}
