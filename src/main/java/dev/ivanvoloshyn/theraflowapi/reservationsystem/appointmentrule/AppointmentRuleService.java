package dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule;

import dev.ivanvoloshyn.theraflowapi.exception.exceptions.AppointmentException;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.dto.AppointmentRuleRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.dto.AppointmentRuleResponse;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.model.AppointmentRule;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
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

    public AppointmentRule getAppointmentRule(UUID accountId) {
        Therapist therapist = therapistService.findTherapistByAccountId(accountId);

        var rule = therapist.getAppointmentRule();
        if (rule==null) {
            throw new AppointmentException(ErrorCode.APPOINTMENT_RULE_NOT_FOUND);
        }
        return rule;
    }
}
