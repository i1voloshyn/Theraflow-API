package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import dev.ivanvoloshyn.theraflowapi.security.model.TheraflowUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/availability-rules")
public class AvailabilityRuleController {

    @PostMapping
    public ResponseEntity<Void> createAvailabilityRules(
            @Valid @RequestBody WeeklyAvailabilityRequest request,
            @AuthenticationPrincipal TheraflowUser user
    ) {

        System.out.println("Should be printed only with valid request");
        return ResponseEntity.ok().build();
    }
}
