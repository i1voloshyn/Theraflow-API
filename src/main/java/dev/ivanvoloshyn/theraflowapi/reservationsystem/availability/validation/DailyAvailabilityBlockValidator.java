package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.validation;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.DailyAvailabilityWindows;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.List;

public class DailyAvailabilityBlockValidator implements ConstraintValidator<ValidDailyAvailabilityBlock, WeeklyAvailabilityRequest> {

    @Override
    public boolean isValid(WeeklyAvailabilityRequest request, ConstraintValidatorContext context) {
        if (request.request()==null || request.request().isEmpty()) {
            return true; // @NotNull / @NotEmpty is Present
        }

        List<DailyAvailabilityWindows> windows = request.request();

        if (windows.stream().anyMatch(w -> w==null || w.available() && (w.start()==null || w.end()==null))) {
            return true;
        }
        context.disableDefaultConstraintViolation();

        validWeekendRequest(windows, context);

//        window.stream()
//                .filter(DailyAvailabilityWindows::available)
//                .allMatch(w -> w.start()!=null && w.end()!=null && w.start().isBefore(w.end()));

        return false;
    }

    private void validWeekendRequest(List<DailyAvailabilityWindows> windows, ConstraintValidatorContext context) {
        List<DailyAvailabilityWindows> weekends = windows.stream()
                .filter(w -> !w.available())
                .toList();

        for (DailyAvailabilityWindows weekend : weekends) {
            if (weekend.start()!=null || weekend.end()!=null || weekend.lunch()!=null) {
                context.buildConstraintViolationWithTemplate(
                                "Day " + weekend.day() + " is marked as unavailable, so it can not contain any working hours or lunch "
                        )
                        .addPropertyNode("request")
                        .inIterable()
                        .addConstraintViolation();
            }
        }

    }
}
