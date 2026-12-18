package dev.ivanvoloshyn.theraflowapi.guardian;

import dev.ivanvoloshyn.theraflowapi.account.dto.AccountStatus;
import dev.ivanvoloshyn.theraflowapi.account.dto.AccountType;
import dev.ivanvoloshyn.theraflowapi.config.SecurityConfiguration;
import dev.ivanvoloshyn.theraflowapi.exception.exceptions.PermissionException;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorResponse;
import dev.ivanvoloshyn.theraflowapi.guardian.dto.EditGuardianRequest;
import dev.ivanvoloshyn.theraflowapi.guardian.dto.GuardianResponse;
import dev.ivanvoloshyn.theraflowapi.guardian.dto.SaveGuardianRequest;
import dev.ivanvoloshyn.theraflowapi.jwt.JwtAuthTokenProvider;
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

import static dev.ivanvoloshyn.theraflowapi.fixtures.Constants.ACCOUNT_ID;
import static dev.ivanvoloshyn.theraflowapi.fixtures.Constants.DEFAULT_EMAIL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(value = GuardianController.class)
@Import({SecurityConfiguration.class, SecurityErrorHandler.class})
class GuardianControllerTest {

    private static final String GUARDIANS_ENDPOINT = "/api/v1/guardians";

    @MockitoBean
    private GuardianService guardianService;
    @MockitoBean
    private JwtAuthTokenProvider jwtAuthTokenProvider;
    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MockMvc mockMvc;

    @DisplayName("""
            saveGuardian
            SHOULD return CREATED with the guardian profile
            FOR a valid request from an authenticated guardian
            """)
    @Test
    void saveGuardian_success() throws Exception {
        SaveGuardianRequest request = GuardianTestBuilder.defaultSaveGuardianRequest();
        GuardianResponse expectedResponse = new GuardianResponse(
                ACCOUNT_ID, request.firstName(), request.lastName());

        when(guardianService.saveGuardian(request, ACCOUNT_ID)).thenReturn(expectedResponse);

        MvcResult result = mockMvc.perform(post(GUARDIANS_ENDPOINT)
                        .with(user(authenticatedUser()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        GuardianResponse actualResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(), GuardianResponse.class);

        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(guardianService).saveGuardian(request, ACCOUNT_ID);
    }

    @DisplayName("""
            saveGuardian
            SHOULD return FORBIDDEN with ACCESS_DENIED
            WHEN the service denies guardian creation
            """)
    @Test
    void saveGuardian_error() throws Exception {
        SaveGuardianRequest request = GuardianTestBuilder.defaultSaveGuardianRequest();

        when(guardianService.saveGuardian(request, ACCOUNT_ID))
                .thenThrow(new PermissionException(ErrorCode.ACCESS_DENIED));

        MvcResult result = mockMvc.perform(post(GUARDIANS_ENDPOINT)
                        .with(user(authenticatedUser()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        ErrorResponse error = objectMapper.readValue(
                result.getResponse().getContentAsString(), ErrorResponse.class);

        assertThat(error.code()).isEqualTo(ErrorCode.ACCESS_DENIED);
        verify(guardianService).saveGuardian(request, ACCOUNT_ID);
    }

    @DisplayName("""
            editGuardian
            SHOULD return OK with the edited guardian profile
            FOR a valid request from an authenticated guardian
            """)
    @Test
    void editGuardian_success() throws Exception {
        EditGuardianRequest request = new EditGuardianRequest("Jane", "Smith");
        GuardianResponse expectedResponse = new GuardianResponse(
                ACCOUNT_ID, request.firstName(), request.lastName());

        when(guardianService.editGuardian(request, ACCOUNT_ID)).thenReturn(expectedResponse);

        MvcResult result = mockMvc.perform(put(GUARDIANS_ENDPOINT)
                        .with(user(authenticatedUser()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        GuardianResponse actualResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(), GuardianResponse.class);

        assertThat(actualResponse).isEqualTo(expectedResponse);
        verify(guardianService).editGuardian(request, ACCOUNT_ID);
    }

    @DisplayName("""
            editGuardian
            SHOULD return FORBIDDEN with ACCESS_DENIED
            WHEN the service denies guardian editing
            """)
    @Test
    void editGuardian_error() throws Exception {
        EditGuardianRequest request = new EditGuardianRequest("Jane", "Smith");

        when(guardianService.editGuardian(request, ACCOUNT_ID))
                .thenThrow(new PermissionException(ErrorCode.ACCESS_DENIED));

        MvcResult result = mockMvc.perform(put(GUARDIANS_ENDPOINT)
                        .with(user(authenticatedUser()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        ErrorResponse error = objectMapper.readValue(
                result.getResponse().getContentAsString(), ErrorResponse.class);

        assertThat(error.code()).isEqualTo(ErrorCode.ACCESS_DENIED);
        verify(guardianService).editGuardian(request, ACCOUNT_ID);
    }

    private TheraflowUser authenticatedUser() {
        return new TheraflowUser(ACCOUNT_ID, DEFAULT_EMAIL, null, AccountType.GUARDIAN, AccountStatus.ACTIVE);
    }
}
