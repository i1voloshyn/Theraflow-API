package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.validation.ValidDailyAvailabilityBlock;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@ValidDailyAvailabilityBlock
public record WeeklyAvailabilityRequest(
        @NotEmpty
        @NotNull
        List<DailyAvailabilityWindows> request
) {
}


