package dev.ivanvoloshyn.theraflowapi.reservationsystem;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentRuleRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentRuleResponse;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.model.AppointmentRule;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AppointmentRuleService {
    private final AppointmentRuleRepository repository;
    private final TherapistService therapistService;
    private final AppointmentRuleMapper mapper;

    @Transactional
    public AppointmentRuleResponse addAppointmentRule(UUID accountId, AppointmentRuleRequest request) {
        Therapist therapist = therapistService.findTherapistByAccountId(accountId);
        AppointmentRule appointmentRule = mapper.toAppointmentRule(request);

        therapist.addAppointmentRule(appointmentRule);
        AppointmentRule savedRule = repository.save(appointmentRule);

        return mapper.toResponse(savedRule);
    }
}
