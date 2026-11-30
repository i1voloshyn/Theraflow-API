package dev.ivanvoloshyn.theraflowapi.reservationsystem;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentSlotRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentSlotResponse;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.model.AppointmentSlot;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentSlotService {
    private final AppointmentSlotRepository repository;
    private final TherapistService therapistService;
    private final AppointmentSlotMapper mapper;

    @Transactional
    public AppointmentSlotResponse addAppointmentSlot(UUID accountId, AppointmentSlotRequest request) {
        Therapist therapist = therapistService.findTherapistByAccountId(accountId);
        AppointmentSlot appointmentSlot = mapper.toAppointmentSlot(request);

        therapist.addAppointmentSlot(appointmentSlot);
        AppointmentSlot savedAppointmentSlot = repository.save(appointmentSlot);

        return mapper.toResponse(savedAppointmentSlot);
    }
}
