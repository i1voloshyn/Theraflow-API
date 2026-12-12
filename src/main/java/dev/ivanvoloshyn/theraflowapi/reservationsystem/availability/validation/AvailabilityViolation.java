package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.validation;

public enum AvailabilityViolation {
    END_TIME_NOT_AFTER_START(
            "End time must be later than startTime time."
    ),
    LUNCH_END_NOT_AFTER_START(
            "Lunch endTime time must be later than lunch startTime time."
    ),

    LUNCH_OUTSIDE_WORKING_HOURS(
            "Lunch must startTime and endTime within the working hours."
    ),
    START_TIME_IS_NOT_ALLOWED_ON_UNAVAILABLE_DAYS(
            "Start time must not be set on an unavailable day."
    ),
    END_TIME_IS_NOT_ALLOWED_ON_UNAVAILABLE_DAYS(
            "End time must not be set on an unavailable day."
    ),
    LUNCH_NOT_ALLOWED_ON_UNAVAILABLE_DAYS(
            "Lunch must not be set on an unavailable day.");
    private final String message;

    AvailabilityViolation(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

}
