package dev.ivanvoloshyn.theraflowapi.reservationsystem.dto;

import jakarta.validation.constraints.Positive;

import java.time.Duration;

public record AppointmentSlotRequest(
        @Positive
        Duration duration,
        @Positive
        Duration breakDuration
) {
}
