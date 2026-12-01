package dev.ivanvoloshyn.theraflowapi.practicelocation;

import dev.ivanvoloshyn.theraflowapi.account.dto.AccountStatus;
import dev.ivanvoloshyn.theraflowapi.account.dto.AccountType;
import dev.ivanvoloshyn.theraflowapi.config.SecurityConfiguration;
import dev.ivanvoloshyn.theraflowapi.exception.exceptions.PermissionException;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorResponse;
import dev.ivanvoloshyn.theraflowapi.fixtures.PracticeLocationTestFixtures;
import dev.ivanvoloshyn.theraflowapi.jwt.JwtAuthTokenProvider;
import dev.ivanvoloshyn.theraflowapi.practicelocation.dto.PracticeLocationRequest;
import dev.ivanvoloshyn.theraflowapi.practicelocation.dto.PracticeLocationResponse;
import dev.ivanvoloshyn.theraflowapi.security.SecurityErrorHandler;
import dev.ivanvoloshyn.theraflowapi.security.UserDetailsServiceImpl;
import dev.ivanvoloshyn.theraflowapi.security.model.TheraflowUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static dev.ivanvoloshyn.theraflowapi.fixtures.Constants.ACCOUNT_ID;
import static dev.ivanvoloshyn.theraflowapi.fixtures.Constants.DEFAULT_EMAIL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PracticeLocationController.class)
@Import({SecurityConfiguration.class, SecurityErrorHandler.class})
class PracticeLocationControllerTest {

    private static final String PRACTICE_LOCATIONS_ENDPOINT = "/api/v1/practice-locations";

    @MockitoBean
    private PracticeLocationService locationService;
    @MockitoBean
    private JwtAuthTokenProvider jwtAuthTokenProvider;
    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    @DisplayName("""
            addLocation
            SHOULD return CREATED with the saved location
            FOR a valid request from an authenticated therapist
            """)
    @Test
    void addLocation_success() throws Exception {
        PracticeLocationRequest request = PracticeLocationTestFixtures.validRequest();
        PracticeLocationResponse expectedResponse = new PracticeLocationResponse(
                UUID.randomUUID(), request.name(), request.city(), request.street(), request.buildingNumber(),
                request.unitNumber(), request.postalCode(), request.phoneNumber());
        when(locationService.addPracticeLocation(request, ACCOUNT_ID)).thenReturn(expectedResponse);

        MvcResult result = mockMvc.perform(post(PRACTICE_LOCATIONS_ENDPOINT)
                        .with(user(authenticatedGuardian())) // AND THIS IS BAD
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        PracticeLocationResponse actualResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(), PracticeLocationResponse.class);

        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(locationService).addPracticeLocation(request, ACCOUNT_ID);
    }

    @DisplayName("""
            addLocation
            SHOULD return FORBIDDEN with ACCESS_DENIED
            WHEN the service denies location creation
            """)
    @Test
    void addLocation_whenServiceDeniesAccess_returnsForbidden() throws Exception {
        PracticeLocationRequest request = PracticeLocationTestFixtures.validRequest();
        when(locationService.addPracticeLocation(request, ACCOUNT_ID))
                .thenThrow(new PermissionException(ErrorCode.ACCESS_DENIED));  //something is bad here

        MvcResult result = mockMvc.perform(post(PRACTICE_LOCATIONS_ENDPOINT)
                        .with(user(authenticatedTherapist()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        ErrorResponse error = objectMapper.readValue(result.getResponse().getContentAsString(), ErrorResponse.class);

        assertThat(error.code()).isEqualTo(ErrorCode.ACCESS_DENIED);
        verify(locationService).addPracticeLocation(request, ACCOUNT_ID);
    }

    private TheraflowUser authenticatedTherapist() {
        return new TheraflowUser(ACCOUNT_ID, DEFAULT_EMAIL, null, AccountType.THERAPIST, AccountStatus.ACTIVE);
    }

    private TheraflowUser authenticatedGuardian() {
        return new TheraflowUser(ACCOUNT_ID, DEFAULT_EMAIL, null, AccountType.GUARDIAN, AccountStatus.ACTIVE);
    }
}
