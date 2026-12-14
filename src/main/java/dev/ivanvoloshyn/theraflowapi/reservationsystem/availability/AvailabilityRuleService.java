package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability;

import dev.ivanvoloshyn.theraflowapi.exception.exceptions.ResourceConflictException;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;
import dev.ivanvoloshyn.theraflowapi.exception.EntityNotFoundException;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.DailyAvailabilityWindow;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.model.AvailabilityRule;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistService;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AvailabilityRuleService {
    private final AvailabilityRuleMapper mapper;
    private final TherapistService therapistService;
    private final AvailabilityRuleRepository availabilityRuleRepository;

    @Transactional
    public void addAvailabilityRules(WeeklyAvailabilityRequest request, UUID accountId) {
        Therapist therapist = therapistService.findTherapistByAccountId(accountId);

        if (!therapist.getAvailabilityRules().isEmpty()) {
            throw new ResourceConflictException(ErrorCode.AVAILABILITY_RULES_ALREADY_CREATED);
        }
        var entities = mapper.toEntities(request.windows());
        therapist.addAvailabilityRules(entities);
    }

    @Transactional
    public void updateAvailabilityRules(WeeklyAvailabilityRequest request, UUID accountId) {
        Therapist therapist = therapistService.findTherapistByAccountId(accountId);

        availabilityRuleRepository.deleteAllByTherapistId(therapist.getId());
        therapist.getAvailabilityRules().clear();
        therapist.addAvailabilityRules(mapper.toEntities(request.windows()));
    }

    @Transactional
    public void updateAvailabilityRule(DailyAvailabilityWindow window, UUID accountId) {
        Therapist therapist = therapistService.findTherapistByAccountId(accountId);

        AvailabilityRule rule = therapist.getAvailabilityRules().stream()
                .filter(existingRule -> existingRule.getDayOfWeek().equals(window.day()))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        ErrorCode.AVAILABILITY_RULE_NOT_FOUND));

        AvailabilityRule updatedRule = mapper.toEntity(window);
        rule.setAvailable(updatedRule.getAvailable());
        rule.setDayOfWeek(updatedRule.getDayOfWeek());
        rule.setStartTime(updatedRule.getStartTime());
        rule.setEndTime(updatedRule.getEndTime());
        rule.setLunchStartTime(updatedRule.getLunchStartTime());
        rule.setLunchEndTime(updatedRule.getLunchEndTime());
    }

}
