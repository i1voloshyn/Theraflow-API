package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.validation;

import java.time.DayOfWeek;

public record AvailabilityViolationNode(DayOfWeek day, AvailabilityViolation violation) {
}
