package dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.dto.AppointmentRuleRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.dto.AppointmentRuleResponse;
import dev.ivanvoloshyn.theraflowapi.security.model.TheraflowUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/appointment-rules")
public class AppointmentRuleController {
    private final AppointmentRuleService appointmentRuleService;

    @PostMapping
    public ResponseEntity<AppointmentRuleResponse> addRule(
            @Valid @RequestBody AppointmentRuleRequest request,
            @AuthenticationPrincipal TheraflowUser user
    ) {
        AppointmentRuleResponse response = appointmentRuleService.addAppointmentRule(user.getAccountId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
