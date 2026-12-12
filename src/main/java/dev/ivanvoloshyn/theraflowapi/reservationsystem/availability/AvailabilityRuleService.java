package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistService;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AvailabilityRuleService {
    private final AvailabilityRuleMapper mapper;
    private final TherapistService therapistService;

    @Transactional
    public void addAvailabilityRules(WeeklyAvailabilityRequest request, UUID accountId) {
        Therapist therapist = therapistService.findTherapistByAccountId(accountId);

        var entities = mapper.toEntities(request.windows());
        therapist.addAvailabilityRules(entities);
    }
}
