package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record DailyAvailabilityWindow(
        DayOfWeek day,
        boolean available,
        LocalTime start,
        LocalTime end,
        Lunch lunch
) {
}