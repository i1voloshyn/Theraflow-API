package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.validation.ValidDailyAvailabilityBlock;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record DailyAvailabilityWindows(
        DayOfWeek day,
        boolean available,
        @NotNull
        LocalTime start,
        @NotNull
        LocalTime end,
        @Nullable
        Lunch lunch
) {
}