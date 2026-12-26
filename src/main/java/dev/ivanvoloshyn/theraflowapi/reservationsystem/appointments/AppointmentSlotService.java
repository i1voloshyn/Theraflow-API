package dev.ivanvoloshyn.theraflowapi.reservationsystem.appointments;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.model.AppointmentRule;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.model.AvailabilityRule;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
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
@Transactional(readOnly = true)
public class AppointmentSlotService {
    //todo
    // it should also exclude the appointments which are already booked but this is not implemented yet

    private static final ZoneId WARSAW_DEFAULT_ZONE_ID = ZoneId.of("Europe/Warsaw");

    List<ZonedDateTime> getSlotsForTherapist(Therapist therapist, ZonedDateTime start, ZonedDateTime end) {
        Map<DayOfWeek, AvailabilityRule> availabilityRules = therapist.getAvailabilityRules()
                .stream()
                .collect(Collectors.toMap(AvailabilityRule::getDayOfWeek, Function.identity()));

        AppointmentRule appointmentRule = therapist.getAppointmentRule();
        Duration slotDurationWithBreak = appointmentRule.getDuration().plus(appointmentRule.getBreakDuration());

        LocalDate slotsStartDate = calculateSlotsStartDate(start);
        LocalDate slotsEndDate = calculateSlotsEndDate(end);

        List<ZonedDateTime> slots = new ArrayList<>();

        LocalDate slotsCurrentDate = slotsStartDate;
        while (slotsCurrentDate.isBefore(slotsEndDate)) {
            DayOfWeek currentDay = slotsCurrentDate.getDayOfWeek();
            AvailabilityRule currentRule = availabilityRules.get(currentDay);
            if (currentRule.getAvailable()) {
                generateDailySlots(currentRule, slotsCurrentDate, slots, slotDurationWithBreak);
            }
            slotsCurrentDate = slotsCurrentDate.plusDays(1L);
        }

        return slots;
    }

    private LocalDate calculateSlotsStartDate(ZonedDateTime start) {
        Instant _start = start.toInstant();
        return _start.atZone(WARSAW_DEFAULT_ZONE_ID).toLocalDate();
    }

    private LocalDate calculateSlotsEndDate(ZonedDateTime end) {
        Instant _end = end.toInstant();
        return _end.atZone(WARSAW_DEFAULT_ZONE_ID).toLocalDate();
    }

    private void generateDailySlots(AvailabilityRule currentRule,
                                    LocalDate currentDate,
                                    List<ZonedDateTime> slots,
                                    Duration slotDurationWithBreak) {

        LocalTime startTime = currentRule.getStartTime();
        LocalTime endTime = currentRule.getEndTime();
        while (startTime.isBefore(endTime)) {
            boolean overlapsLunch = overlapsLunch(currentRule, slotDurationWithBreak, startTime);

            if (!overlapsLunch) {
                ZonedDateTime slot = ZonedDateTime.of(currentDate, startTime, WARSAW_DEFAULT_ZONE_ID);
                slots.add(slot);
            }

            startTime = startTime.plus(slotDurationWithBreak);
        }
    }

    private boolean overlapsLunch(AvailabilityRule currentRule, Duration slotDurationWithBreak, LocalTime startTime) {
        LocalTime slotEndTime = startTime.plus(slotDurationWithBreak);

        return currentRule.getLunchStartTime()!=null
                && startTime.isBefore(currentRule.getLunchEndTime())
                && slotEndTime.isAfter(currentRule.getLunchStartTime());
    }

}


