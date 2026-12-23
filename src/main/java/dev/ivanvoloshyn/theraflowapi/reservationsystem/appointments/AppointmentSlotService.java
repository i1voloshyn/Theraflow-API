package dev.ivanvoloshyn.theraflowapi.reservationsystem.appointments;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.AppointmentRuleService;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.model.AppointmentRule;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.AvailabilityRuleService;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.model.AvailabilityRule;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistService;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentSlotService {

    private static final int MINIMUM_APPOINTMENTS_PERIOD = 4;// naming is not the best
    private static final ZoneId WARSAW_DEFAULT_ZONE_ID = ZoneId.of("Europe/Warsaw");

    List<ZonedDateTime> generateSlotsForTherapist(Therapist therapist, ZonedDateTime start, ZonedDateTime end) {
        Map<DayOfWeek, AvailabilityRule> availabilityRules = therapist.getAvailabilityRules()
                .stream()
                .collect(Collectors.toMap(AvailabilityRule::getDayOfWeek, Function.identity()));

        AppointmentRule appointmentRule = therapist.getAppointmentRule();
        Instant from = start.toInstant();
        Instant to = end.toInstant();

        LocalDate firstDate = from.atZone(WARSAW_DEFAULT_ZONE_ID).toLocalDate();
        LocalDate endDate = to.atZone(WARSAW_DEFAULT_ZONE_ID).toLocalDate();

        Duration duration = appointmentRule.getDuration().plus(appointmentRule.getBreakDuration());
        List<ZonedDateTime> slots = new ArrayList<>();
        while (firstDate.isBefore(endDate)) {
            DayOfWeek currentDay = firstDate.getDayOfWeek();
            AvailabilityRule currentRule = availabilityRules.get(currentDay);
            if (currentRule.getAvailable()) {
                LocalTime startTime = currentRule.getStartTime();
                LocalTime endTime = currentRule.getEndTime();
                while (startTime.isBefore(endTime)) {
                    ZonedDateTime slot = ZonedDateTime.of(firstDate, startTime, WARSAW_DEFAULT_ZONE_ID);
                    slots.add(slot);
                    startTime = startTime.plus(duration);
                }
            }
            firstDate = firstDate.plusDays(1L);
        }
        return slots;
    }

}



