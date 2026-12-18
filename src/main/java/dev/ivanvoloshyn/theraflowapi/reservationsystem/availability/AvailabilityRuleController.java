package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.DailyAvailabilityWindow;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import dev.ivanvoloshyn.theraflowapi.security.model.TheraflowUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/availability-rules")
public class AvailabilityRuleController {
    private final AvailabilityRuleService service;

    @PostMapping
    public ResponseEntity<Void> createAvailabilityRules(
            @Valid @RequestBody WeeklyAvailabilityRequest request,
            @AuthenticationPrincipal TheraflowUser user
    ) {
        service.addAvailabilityRules(request, user.getAccountId());
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .build()
                .toUri();
        return ResponseEntity.created(location).build();
    }

    @PutMapping
    public ResponseEntity<Void> updateAvailabilityRules(
            @Valid @RequestBody WeeklyAvailabilityRequest request,
            @AuthenticationPrincipal TheraflowUser user
    ) {
        service.updateAvailabilityRules(request, user.getAccountId());
        return ResponseEntity.ok().build();
    }

    @PatchMapping
    public ResponseEntity<Void> updateAvailabilityRule(
            @Valid @RequestBody DailyAvailabilityWindow window,
            @AuthenticationPrincipal TheraflowUser user
    ) {
        service.updateAvailabilityRule(window, user.getAccountId());
        return ResponseEntity.ok().build();
    }
}
