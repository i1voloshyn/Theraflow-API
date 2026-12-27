package dev.ivanvoloshyn.theraflowapi.practicelocation;

import dev.ivanvoloshyn.theraflowapi.exception.EntityNotFoundException;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;
import dev.ivanvoloshyn.theraflowapi.fixtures.PracticeLocationTestFixtures;
import dev.ivanvoloshyn.theraflowapi.practicelocation.dto.PracticeLocationResponse;
import dev.ivanvoloshyn.theraflowapi.practicelocation.model.PracticeLocation;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistService;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistTestBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static dev.ivanvoloshyn.theraflowapi.fixtures.Constants.ACCOUNT_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PracticeLocationServiceTest {

    @Mock
    private TherapistService therapistService;
    @Mock
    private PracticeLocationMapper mapper;
    @Mock
    private PracticeLocationRepository repository;
    @InjectMocks
    private PracticeLocationService locationService;

    @DisplayName("""
            getAll
            SHOULD return every location mapped to a response
            WHEN the authenticated therapist has practice locations
            """)
    @Test
    void getAll_returnsMappedLocations() {
        Therapist therapist = TherapistTestBuilder.defaultTestTherapist();
        PracticeLocation firstLocation = PracticeLocationTestFixtures.validModel();
        PracticeLocation secondLocation = new PracticeLocation.Builder(
                "Family Therapy", "Warsaw", "Marszalkowska", "10", "2")
                .postalCode("00-001")
                .phoneNumber("+48123456789")
                .build();
        therapist.addLocation(firstLocation);
        therapist.addLocation(secondLocation);

        PracticeLocationResponse firstResponse = responseFor(firstLocation);
        PracticeLocationResponse secondResponse = responseFor(secondLocation);
        when(therapistService.findTherapistByAccountId(ACCOUNT_ID)).thenReturn(therapist);
        when(mapper.toResponse(firstLocation)).thenReturn(firstResponse);
        when(mapper.toResponse(secondLocation)).thenReturn(secondResponse);

        List<PracticeLocationResponse> result = locationService.getAll(ACCOUNT_ID);

        assertThat(result).containsExactlyInAnyOrder(firstResponse, secondResponse);
        verify(therapistService).findTherapistByAccountId(ACCOUNT_ID);
        verify(mapper).toResponse(firstLocation);
        verify(mapper).toResponse(secondLocation);
    }

    @DisplayName("""
            getAll
            SHOULD return an empty list without invoking the mapper
            WHEN the therapist has no practice locations
            """)
    @Test
    void getAll_whenTherapistHasNoLocations_returnsEmptyList() {
        Therapist therapist = TherapistTestBuilder.defaultTestTherapist();
        when(therapistService.findTherapistByAccountId(ACCOUNT_ID)).thenReturn(therapist);

        List<PracticeLocationResponse> result = locationService.getAll(ACCOUNT_ID);

        assertThat(result).isEmpty();
        verify(therapistService).findTherapistByAccountId(ACCOUNT_ID);
        verifyNoInteractions(mapper);
    }

    @DisplayName("""
            getAll
            SHOULD propagate THERAPIST_NOT_FOUND without invoking the mapper
            WHEN the authenticated account has no therapist profile
            """)
    @Test
    void getAll_whenTherapistDoesNotExist_propagatesNotFoundException() {
        when(therapistService.findTherapistByAccountId(ACCOUNT_ID))
                .thenThrow(new EntityNotFoundException(ErrorCode.THERAPIST_NOT_FOUND));

        assertThatExceptionOfType(EntityNotFoundException.class)
                .isThrownBy(() -> locationService.getAll(ACCOUNT_ID))
                .matches(exception -> exception.getErrorCode() == ErrorCode.THERAPIST_NOT_FOUND);

        verify(therapistService).findTherapistByAccountId(ACCOUNT_ID);
        verifyNoInteractions(mapper);
    }

    private PracticeLocationResponse responseFor(PracticeLocation location) {
        return new PracticeLocationResponse(
                null,
                location.getName(),
                location.getCity(),
                location.getStreet(),
                location.getBuildingNumber(),
                location.getUnitNumber(),
                location.getPostalCode(),
                location.getPhoneNumber(),
                location.getCreatedAt());
    }
}
