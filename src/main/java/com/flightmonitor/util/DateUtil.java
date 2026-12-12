package com.flightmonitor.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Centralizes date/time formatting so the GUI displays dates consistently. */
public final class DateUtil {

    private DateUtil() {
        // static utility class - no instances
    }

    public static final DateTimeFormatter DISPLAY_DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    public static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "-" : dateTime.format(DISPLAY_DATE_TIME);
    }

    public static String formatDuration(int minutes) {
        int hours = minutes / 60;
        int mins = minutes % 60;
        return hours + "h " + mins + "m";
    }
}
