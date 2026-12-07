package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto;

import java.time.LocalTime;

public record Lunch(
        LocalTime start,
        LocalTime end
) {
}