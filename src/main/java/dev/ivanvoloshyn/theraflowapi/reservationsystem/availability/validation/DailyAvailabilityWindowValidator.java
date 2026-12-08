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
            throw new AvailabilityRuleException(ErrorCode.AVAILABILITY_WINDOW_CONFLICT, violations); //ErrorCode naming isn't the best
        }

        return true;
    }

    private void validateAvailableDayWindowRequest(DailyAvailabilityWindow window, List<AvailabilityViolationNode> violations) {
        if (window.start().isAfter(window.end())) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.START_TIME_AFTER_END));
        }
        if (window.start().equals(window.end())) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.START_TIME_EQUALS_END));
        }
        assert window.lunch()!=null; //??
        if (window.lunch().start().isAfter(window.end())) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.LUNCH_START_AFTER_END));
        }
        if (window.lunch().start().isBefore(window.start())) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.LUNCH_OUTSIDE_AVAILABILITY_WINDOW));
        }
    }

    private void validateUnavailableDayRequest(DailyAvailabilityWindow window, List<AvailabilityViolationNode> violations) {
        if (window.start()!=null) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.END_TIME_IS_PRESENT_FOR_UNAVAILABLE_DAY));
        }
        if (window.end()!=null) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.END_TIME_IS_PRESENT_FOR_UNAVAILABLE_DAY));
        }
        if (window.lunch()!=null) {
            violations.add(new AvailabilityViolationNode(window.day(), AvailabilityViolation.LUNCH_IS_PRESENT_FOR_UNAVAILABLE_DAY));
        }
    }

}
