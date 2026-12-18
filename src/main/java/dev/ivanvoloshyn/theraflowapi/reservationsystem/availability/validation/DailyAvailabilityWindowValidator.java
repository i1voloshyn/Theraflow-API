package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.validation;

import dev.ivanvoloshyn.theraflowapi.exception.exceptions.AvailabilityRuleException;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.DailyAvailabilityWindow;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.ArrayList;
import java.util.List;

public class DailyAvailabilityWindowValidator implements ConstraintValidator<ValidDailyAvailabilityWindow, WeeklyAvailabilityRequest> {

    @Override
    public boolean isValid(WeeklyAvailabilityRequest request, ConstraintValidatorContext context) {
        if (request.windows()==null || request.windows().isEmpty()) {
            return true; // @NotNull / @NotEmpty is Present
        }
        List<DailyAvailabilityWindow> windows = request.windows();
        List<AvailabilityViolationNode> violations = new ArrayList<>();
        for (DailyAvailabilityWindow window : windows) {
            if (window.available()) {
                validateAvailableDayWindowRequest(window, violations);
            } else {
                validateUnavailableDayRequest(window, violations);
            }
        }

        if (!violations.isEmpty()) {
            //probably correct way will be to use standard context violations
            throw new AvailabilityRuleException(ErrorCode.AVAILABILITY_WINDOW_CONFLICT, violations); //ErrorCode naming isn't the best
        }

        return true;
    }

    private void validateAvailableDayWindowRequest(DailyAvailabilityWindow window, List<AvailabilityViolationNode> violations) {
        if (window.startTime().isAfter(window.endTime())) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.END_TIME_NOT_AFTER_START));
        }
        if (window.startTime().equals(window.endTime())) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.END_TIME_NOT_AFTER_START));
        }
        if (window.lunch().start().isAfter(window.endTime())) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.LUNCH_END_NOT_AFTER_START));
        }
        if (window.lunch().start().isBefore(window.startTime())) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.LUNCH_OUTSIDE_WORKING_HOURS));
        }
    }

    private void validateUnavailableDayRequest(DailyAvailabilityWindow window, List<AvailabilityViolationNode> violations) {
        if (window.startTime()!=null) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.END_TIME_IS_NOT_ALLOWED_ON_UNAVAILABLE_DAYS));
        }
        if (window.endTime()!=null) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.END_TIME_IS_NOT_ALLOWED_ON_UNAVAILABLE_DAYS));
        }
        if (window.lunch()!=null) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.LUNCH_NOT_ALLOWED_ON_UNAVAILABLE_DAYS));
        }
    }

}
