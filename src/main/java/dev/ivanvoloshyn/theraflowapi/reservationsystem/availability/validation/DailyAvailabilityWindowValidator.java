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
        for (int i = 0; i < windows.size(); i++) {
            DailyAvailabilityWindow window = windows.get(i);
            // available days
            if (window.available()) {
                validateAvailableDayWindowRequest(window, violations);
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


    private void validWeekendRequest(List<DailyAvailabilityWindow> windows, ConstraintValidatorContext context) {
        List<DailyAvailabilityWindow> weekends = windows.stream()
                .filter(w -> !w.available())
                .toList();

        for (DailyAvailabilityWindow weekend : weekends) {
            if (weekend.start()!=null || weekend.end()!=null || weekend.lunch()!=null) {
                context.buildConstraintViolationWithTemplate(
                                "Day " + weekend.day() + " is marked as unavailable, so it can not contain any working hours or lunch "
                        )
                        .addPropertyNode("windows")
                        .inIterable()
                        .addConstraintViolation();
            }
        }

    }
}
