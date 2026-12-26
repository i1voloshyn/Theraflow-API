package dev.ivanvoloshyn.theraflowapi.reservationsystem.appointments;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.model.AppointmentRule;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.Lunch;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.model.AvailabilityRule;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistTestBuilder;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class AppointmentSlotServiceTest {

    private static final ZoneId WARSAW_DEFAULT_ZONE_ID = ZoneId.of("Europe/Warsaw");

    @InjectMocks
    private AppointmentSlotService appointmentSlotService;

    @Test
    void generateSlots() {
        Therapist therapist = TherapistTestBuilder.defaultTestTherapist();
        therapist.addAvailabilityRules(weeklyAvailabilityRequest());
        therapist.setAppointmentRule(appointmentRule());

        LocalDate today = LocalDate.now(WARSAW_DEFAULT_ZONE_ID);
        ZonedDateTime start = ZonedDateTime.of(today, LocalTime.MIDNIGHT, WARSAW_DEFAULT_ZONE_ID);
        ZonedDateTime end = ZonedDateTime.of(today.plusDays(7), LocalTime.MIN, WARSAW_DEFAULT_ZONE_ID);

        List<ZonedDateTime> slots = appointmentSlotService.getSlotsForTherapist(therapist, start, end);

        slots.forEach(System.out::println);
    }

    @Test
    void generateSlots_shouldExcludeLunchTimeFromSlots() {
        Therapist therapist = TherapistTestBuilder.defaultTestTherapist();
        therapist.addAvailabilityRules(systemTodayAvailabilityRequest());
        therapist.setAppointmentRule(appointmentRule());

        LocalDate today = LocalDate.now(WARSAW_DEFAULT_ZONE_ID);
        ZonedDateTime start = ZonedDateTime.of(today, LocalTime.MIDNIGHT, WARSAW_DEFAULT_ZONE_ID);
        ZonedDateTime end = ZonedDateTime.of(today.plusDays(1), LocalTime.MIN, WARSAW_DEFAULT_ZONE_ID);

        List<ZonedDateTime> slots = appointmentSlotService.getSlotsForTherapist(therapist, start, end);
        List<ZonedDateTime> expectedSlots = List.of(
                slot(today, 8),
                slot(today, 9),
                slot(today, 10),
                slot(today, 12),
                slot(today, 13),
                slot(today, 14),
                slot(today, 15)
        );

        assertEquals(expectedSlots, slots);
    }

    private ZonedDateTime slot(LocalDate date, int hour) {
        return ZonedDateTime.of(date, LocalTime.of(hour, 0), WARSAW_DEFAULT_ZONE_ID);
    }

    private List<AvailabilityRule> systemTodayAvailabilityRequest() {
        ZonedDateTime today = ZonedDateTime.of(LocalDate.now(WARSAW_DEFAULT_ZONE_ID), LocalTime.MIDNIGHT, WARSAW_DEFAULT_ZONE_ID);
        DayOfWeek _today = today.toInstant().atZone(WARSAW_DEFAULT_ZONE_ID).getDayOfWeek();

        return List.of(availabilityRule(_today, true));
    }


    private List<AvailabilityRule> weeklyAvailabilityRequest() {
        return List.of(
                availabilityRule(DayOfWeek.MONDAY, true),
                availabilityRule(DayOfWeek.TUESDAY, true),
                availabilityRule(DayOfWeek.WEDNESDAY, true),
                availabilityRule(DayOfWeek.THURSDAY, true),
                availabilityRule(DayOfWeek.FRIDAY, true),
                availabilityRule(DayOfWeek.SATURDAY, false),
                availabilityRule(DayOfWeek.SUNDAY, false)
        );
    }

    private AvailabilityRule availabilityRule(DayOfWeek day, boolean available) {
        AvailabilityRule rule = new AvailabilityRule();
        rule.setDayOfWeek(day);
        rule.setAvailable(available);

        if (available) {
            rule.setStartTime(LocalTime.of(8, 0));
            rule.setEndTime(LocalTime.of(16, 0));
            Lunch lunch = new Lunch(LocalTime.of(11, 0), LocalTime.of(12, 0));
            rule.setLunchStartTime(lunch.start());
            rule.setLunchEndTime(lunch.end());
        }

        return rule;
    }

    private AppointmentRule appointmentRule() {
        AppointmentRule rule = new AppointmentRule();
        rule.setDuration(Duration.ofMinutes(50));
        rule.setBreakDuration(Duration.ofMinutes(10));
        return rule;
    }

}
