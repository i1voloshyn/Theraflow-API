package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.validation;

public enum AvailabilityViolation {
    START_TIME_AFTER_END(
            "Start time must be earlier than end time."
    ),

    START_TIME_EQUALS_END(
            "Start time and end time cannot be equal."
    ),

    LUNCH_START_AFTER_END(
            "Lunch start time must be earlier than lunch end time."
    ),

    LUNCH_OUTSIDE_AVAILABILITY_WINDOW(
            "Lunch period must be within the availability window."
    ),
    START_TIME_IS_PRESENT_FOR_UNAVAILABLE_DAY(
            "Start time should not be present for unavailable working day"
    ),
    END_TIME_IS_PRESENT_FOR_UNAVAILABLE_DAY(
            "End time should not be present for unavailable working day"
    ),
    LUNCH_IS_PRESENT_FOR_UNAVAILABLE_DAY(
            "Lunch can not be present for unavailable day");

    private final String message;

    AvailabilityViolation(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

}
