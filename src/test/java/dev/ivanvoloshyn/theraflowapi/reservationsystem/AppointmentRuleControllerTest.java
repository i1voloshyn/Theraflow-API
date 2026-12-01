package dev.ivanvoloshyn.theraflowapi.reservationsystem;

import dev.ivanvoloshyn.theraflowapi.config.SecurityConfiguration;
import dev.ivanvoloshyn.theraflowapi.jwt.JwtAuthTokenProvider;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentRuleRequest;
import dev.ivanvoloshyn.theraflowapi.security.SecurityErrorHandler;
import dev.ivanvoloshyn.theraflowapi.security.UserDetailsServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;

import static dev.ivanvoloshyn.theraflowapi.fixtures.TestTheraflowUser.authenticatedGuardian;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppointmentRuleController.class)
@Import({SecurityConfiguration.class, SecurityErrorHandler.class})
class AppointmentRuleControllerTest {

    private static final String APPOINTMENT_RULE_ENDPOINT = "/api/v1/appointment-rules";

    @MockitoBean
    private AppointmentRuleService appointmentRuleService;
    @MockitoBean
    private JwtAuthTokenProvider authTokenProvider;
    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    @DisplayName("""
            addRule
            SHOULD return FORBIDDEN
            WHEN principal is not THERAPIST
            """)
    @Test
    void addRule_accessDenied() throws Exception {
        mockMvc.perform(post(APPOINTMENT_RULE_ENDPOINT)
                        .with(user(authenticatedGuardian()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request())))
                .andExpect(status().isForbidden());

        verifyNoInteractions(appointmentRuleService);
    }

    private AppointmentRuleRequest request() {
        return new AppointmentRuleRequest(Duration.ofMinutes(45), Duration.ofMinutes(15));
    }


}