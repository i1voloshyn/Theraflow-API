package dev.ivanvoloshyn.theraflowapi.exception.exceptions;

import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.validation.AvailabilityViolationNode;
import lombok.Getter;

import java.util.List;

public class AvailabilityRuleException extends TheraflowApiException {
    @Getter
    private List<AvailabilityViolationNode> violations;

    public AvailabilityRuleException(ErrorCode code, List<AvailabilityViolationNode> violations) {
        super(code);
        this.violations = violations;
    }
}
