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
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AppointmentSlotServiceTest {
    @InjectMocks
    private AppointmentSlotService appointmentSlotService;

    @Test
    void generateSlots() {
        Therapist therapist = TherapistTestBuilder.defaultTestTherapist();
        therapist.addAvailabilityRules(weeklyAvailabilityRequest());
        therapist.setAppointmentRule(appointmentRule());
        ZonedDateTime start = ZonedDateTime.parse("2026-12-23T00:00:00+01:00[Europe/Warsaw]");
        ZonedDateTime end = ZonedDateTime.parse("2026-12-27T23:59:59+01:00[Europe/Warsaw]");

        List<ZonedDateTime> slots = appointmentSlotService.generateSlotsForTherapist(therapist, start, end);

        slots.forEach(System.out::println);
    }

    private List<AvailabilityRule> weeklyAvailabilityRequest() {
        return List.of(
                availabilityRule(DayOfWeek.MONDAY, true),
                availabilityRule(DayOfWeek.TUESDAY, true),
                availabilityRule(DayOfWeek.WEDNESDAY, true),
                availabilityRule(DayOfWeek.THURSDAY, true),
                availabilityRule(DayOfWeek.FRIDAY, true),
                availabilityRule(DayOfWeek.SATURDAY, true),
                availabilityRule(DayOfWeek.SUNDAY, true)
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
