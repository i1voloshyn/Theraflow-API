package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability;

import dev.ivanvoloshyn.theraflowapi.TestContainerConfiguration;
import dev.ivanvoloshyn.theraflowapi.config.SecurityConfiguration;
import dev.ivanvoloshyn.theraflowapi.exception.EntityNotFoundException;
import dev.ivanvoloshyn.theraflowapi.exception.exceptions.ResourceConflictException;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorResponse;
import dev.ivanvoloshyn.theraflowapi.fixtures.TestTheraflowUser;
import dev.ivanvoloshyn.theraflowapi.jwt.JwtAuthTokenProvider;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.DailyAvailabilityWindow;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.Lunch;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import dev.ivanvoloshyn.theraflowapi.security.SecurityErrorHandler;
import dev.ivanvoloshyn.theraflowapi.security.UserDetailsServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static dev.ivanvoloshyn.theraflowapi.fixtures.Constants.ACCOUNT_ID;
import static dev.ivanvoloshyn.theraflowapi.fixtures.TestTheraflowUser.authenticatedTherapist;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AvailabilityRuleController.class)
@Import({SecurityConfiguration.class, SecurityErrorHandler.class})
class AvailabilityRuleControllerTest {
    private static final String AVAILABILITY_RULES_ENDPOINT = "/api/v1/availability-rules";

    @MockitoBean
    private AvailabilityRuleService availabilityRuleService;
    @MockitoBean
    private JwtAuthTokenProvider jwtAuthTokenProvider;
    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    @DisplayName("""
            createAvailabilityRules
            SHOULD successfully create rules
            FOR valid request
            WITH authenticated therapist
            AND RETURN status CREATED
            WITH location header
            """)
    @Test
    void createAvailabilityRules_shouldCreateRules() throws Exception {
        WeeklyAvailabilityRequest request = weeklyAvailabilityRequest();
        MvcResult result = mockMvc.perform(post(AVAILABILITY_RULES_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(user(TestTheraflowUser.authenticatedTherapist())))
                .andExpect(status().isCreated())
                .andReturn();

        assertThat(result.getResponse().getHeader("Location"))
                .endsWith(AVAILABILITY_RULES_ENDPOINT);

        verify(availabilityRuleService).addAvailabilityRules(request, ACCOUNT_ID);
    }

    @DisplayName("""
            createAvailabilityRules
            SHOULD be forbidden
            FOR accounts with non therapist type
            """)
    @Test
    void createAvailabilityRules_shouldBeForbidden() throws Exception {
        WeeklyAvailabilityRequest request = weeklyAvailabilityRequest();
        mockMvc.perform(post(AVAILABILITY_RULES_ENDPOINT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .with(user(TestTheraflowUser.authenticatedGuardian())))
                .andExpect(status().isForbidden());

        verifyNoInteractions(availabilityRuleService);
    }

    @DisplayName("""
            createAvailabilityRules
            SHOULD return CONFLICT
            WHEN availability rules already exist
            """)
    @Test
    void createAvailabilityRules_error() throws Exception {
        WeeklyAvailabilityRequest request = weeklyAvailabilityRequest();
        doThrow(new ResourceConflictException(ErrorCode.AVAILABILITY_RULES_ALREADY_CREATED))
                .when(availabilityRuleService).addAvailabilityRules(request, ACCOUNT_ID);

        MvcResult result = mockMvc.perform(post(AVAILABILITY_RULES_ENDPOINT)
                        .with(user(authenticatedTherapist()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        ErrorResponse error = objectMapper.readValue(
                result.getResponse().getContentAsString(), ErrorResponse.class);

        assertThat(error.code()).isEqualTo(ErrorCode.AVAILABILITY_RULES_ALREADY_CREATED);
        verify(availabilityRuleService).addAvailabilityRules(request, ACCOUNT_ID);
    }

    @DisplayName("""
            createAvailabilityRules
            SHOULD return BAD_REQUEST
            WHEN the weekly request contains no availability windows
            """)
    @Test
    void createAvailabilityRules_whenWindowsAreEmpty_returnsBadRequest() throws Exception {
        WeeklyAvailabilityRequest request = new WeeklyAvailabilityRequest(List.of());

        MvcResult result = mockMvc.perform(post(AVAILABILITY_RULES_ENDPOINT)
                        .with(user(authenticatedTherapist()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        ErrorResponse error = objectMapper.readValue(
                result.getResponse().getContentAsString(), ErrorResponse.class);

        assertThat(error.code()).isEqualTo(ErrorCode.VALIDATION_FAILED);
        verifyNoInteractions(availabilityRuleService);
    }

    @DisplayName("""
            updateAvailabilityRules
            SHOULD return BAD_REQUEST
            WHEN a window has equal start and end times
            """)
    @Test
    void updateAvailabilityRules_whenWindowTimesConflict_returnsBadRequest() throws Exception {
        WeeklyAvailabilityRequest request = new WeeklyAvailabilityRequest(List.of(
                new DailyAvailabilityWindow(
                        DayOfWeek.MONDAY,
                        true,
                        LocalTime.of(16, 0),
                        LocalTime.of(16, 0),
                        new Lunch(LocalTime.of(16, 0), LocalTime.of(16, 0)))
        ));

        MvcResult result = mockMvc.perform(put(AVAILABILITY_RULES_ENDPOINT)
                        .with(user(authenticatedTherapist()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        ErrorResponse error = objectMapper.readValue(
                result.getResponse().getContentAsString(), ErrorResponse.class);

        assertThat(error.code()).isEqualTo(ErrorCode.AVAILABILITY_WINDOW_CONFLICT);
        assertThat(error.errors()).singleElement().satisfies(validationError -> {
            assertThat(validationError.field()).isEqualTo(DayOfWeek.MONDAY.toString());
            assertThat(validationError.code()).isEqualTo("end_time_not_after_start");
        });
        verifyNoInteractions(availabilityRuleService);
    }

    @DisplayName("""
            updateAvailabilityRules
            SHOULD return OK
            FOR a valid weekly request from an authenticated therapist
            """)
    @Test
    void updateAvailabilityRules_success() throws Exception {
        WeeklyAvailabilityRequest request = weeklyAvailabilityRequest();

        mockMvc.perform(put(AVAILABILITY_RULES_ENDPOINT)
                        .with(user(authenticatedTherapist()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(availabilityRuleService).updateAvailabilityRules(request, ACCOUNT_ID);
    }

    @DisplayName("""
            updateAvailabilityRules
            SHOULD return NOT_FOUND
            WHEN the therapist does not exist
            """)
    @Test
    void updateAvailabilityRules_notFound() throws Exception {
        WeeklyAvailabilityRequest request = weeklyAvailabilityRequest();
        doThrow(new EntityNotFoundException(ErrorCode.THERAPIST_NOT_FOUND))
                .when(availabilityRuleService).updateAvailabilityRules(request, ACCOUNT_ID);

        MvcResult result = mockMvc.perform(put(AVAILABILITY_RULES_ENDPOINT)
                        .with(user(authenticatedTherapist()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        ErrorResponse error = objectMapper.readValue(
                result.getResponse().getContentAsString(), ErrorResponse.class);

        assertThat(error.code()).isEqualTo(ErrorCode.THERAPIST_NOT_FOUND);
        verify(availabilityRuleService).updateAvailabilityRules(request, ACCOUNT_ID);
    }

    @DisplayName("""
            updateAvailabilityRule
            SHOULD return OK
            FOR a valid daily request from an authenticated therapist
            """)
    @Test
    void updateAvailabilityRule_success() throws Exception {
        DailyAvailabilityWindow window = dailyAvailabilityWindow();

        mockMvc.perform(patch(AVAILABILITY_RULES_ENDPOINT)
                        .with(user(authenticatedTherapist()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(window)))
                .andExpect(status().isOk());

        verify(availabilityRuleService).updateAvailabilityRule(window, ACCOUNT_ID);
    }

    @DisplayName("""
            updateAvailabilityRule
            SHOULD return NOT_FOUND
            WHEN the requested day has no availability rule
            """)
    @Test
    void updateAvailabilityRule_notFound() throws Exception {
        DailyAvailabilityWindow window = dailyAvailabilityWindow();
        doThrow(new EntityNotFoundException(ErrorCode.AVAILABILITY_RULE_NOT_FOUND))
                .when(availabilityRuleService).updateAvailabilityRule(window, ACCOUNT_ID);

        MvcResult result = mockMvc.perform(patch(AVAILABILITY_RULES_ENDPOINT)
                        .with(user(authenticatedTherapist()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(window)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        ErrorResponse error = objectMapper.readValue(
                result.getResponse().getContentAsString(), ErrorResponse.class);

        assertThat(error.code()).isEqualTo(ErrorCode.AVAILABILITY_RULE_NOT_FOUND);
        verify(availabilityRuleService).updateAvailabilityRule(window, ACCOUNT_ID);
    }

    private WeeklyAvailabilityRequest weeklyAvailabilityRequest() {
        List<DailyAvailabilityWindow> windows = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            windows.add(day.getValue() <= 5
                    ? dailyAvailabilityWindow(day)
                    :new DailyAvailabilityWindow(day, false, null, null, null));
        }
        return new WeeklyAvailabilityRequest(windows);
    }

    private DailyAvailabilityWindow dailyAvailabilityWindow() {
        return dailyAvailabilityWindow(DayOfWeek.MONDAY);
    }

    private DailyAvailabilityWindow dailyAvailabilityWindow(DayOfWeek day) {
        return new DailyAvailabilityWindow(
                day,
                true,
                LocalTime.of(8, 0),
                LocalTime.of(16, 0),
                new Lunch(LocalTime.of(11, 0), LocalTime.of(12, 0))
        );
    }


}
