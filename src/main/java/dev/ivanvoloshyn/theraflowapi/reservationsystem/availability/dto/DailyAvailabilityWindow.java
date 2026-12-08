package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record DailyAvailabilityWindow(
        DayOfWeek day,
        boolean available,
        @NotNull
        LocalTime start,
        @NotNull
        LocalTime end,

        Lunch lunch
) {
}