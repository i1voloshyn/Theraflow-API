package dev.ivanvoloshyn.theraflowapi.reservationsystem.dto;

import java.time.Duration;

public record AppointmentRuleRequest(
       // @Positive
        Duration duration,
       // @Positive
        Duration breakDuration
) {
}
