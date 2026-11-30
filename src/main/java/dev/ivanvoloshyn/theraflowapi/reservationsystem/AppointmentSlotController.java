package dev.ivanvoloshyn.theraflowapi.reservationsystem;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentSlotRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentSlotResponse;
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
@RequestMapping("/api/v1/appointment-slots")
public class AppointmentSlotController {
    private final AppointmentSlotService appointmentSlotService;

    @PostMapping
    public ResponseEntity<AppointmentSlotResponse> addSlot(
            @Valid @RequestBody AppointmentSlotRequest request,
            @AuthenticationPrincipal TheraflowUser user
    ) {
        AppointmentSlotResponse response = appointmentSlotService.addAppointmentSlot(user.getAccountId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
