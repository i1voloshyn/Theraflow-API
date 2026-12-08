package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.validation.ValidDailyAvailabilityWindow;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@ValidDailyAvailabilityWindow
public record WeeklyAvailabilityRequest(
        @NotEmpty
        @NotNull
        List<DailyAvailabilityWindow> windows
) {
}


