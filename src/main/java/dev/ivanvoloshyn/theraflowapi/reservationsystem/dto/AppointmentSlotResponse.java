package dev.ivanvoloshyn.theraflowapi.reservationsystem.dto;

import java.time.Duration;
import java.util.UUID;

public record AppointmentSlotResponse(
        UUID id,
        Duration duration,
        Duration breakDuration
) {
}
