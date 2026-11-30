package dev.ivanvoloshyn.theraflowapi.reservationsystem;

import dev.ivanvoloshyn.theraflowapi.TestContainerConfiguration;
import dev.ivanvoloshyn.theraflowapi.account.AccountRepository;
import dev.ivanvoloshyn.theraflowapi.account.AccountTestBuilder;
import dev.ivanvoloshyn.theraflowapi.account.model.Account;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentSlotRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.model.AppointmentSlot;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistRepository;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistService;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistTestBuilder;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ActiveProfiles("test")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestContainerConfiguration.class, AppointmentSlotService.class, AppointmentSlotMapperImpl.class})
class AppointmentSlotServiceDataJpaTest {

    @Autowired
    private AppointmentSlotService appointmentSlotService;
    @Autowired
    private AppointmentSlotRepository appointmentSlotRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TherapistRepository therapistRepository;
    @Autowired
    private EntityManager entityManager;
    @MockitoBean
    private TherapistService therapistService;

    @Test
    void addAppointmentSlot_persistsMappedSlotWithTherapistSharedId() {
        Account account = accountRepository.saveAndFlush(AccountTestBuilder.therapistVerifiedAccount());
        Therapist therapist = TherapistTestBuilder.defaultTestTherapist();
        therapist.setAccount(account);
        therapist = therapistRepository.saveAndFlush(therapist);
        when(therapistService.findTherapistByAccountId(account.getId())).thenReturn(therapist);

        AppointmentSlotRequest request = new AppointmentSlotRequest(
                Duration.ofMinutes(50), Duration.ofMinutes(10));

        appointmentSlotService.addAppointmentSlot(account.getId(), request);
        entityManager.flush();
        entityManager.clear();

        AppointmentSlot savedSlot = appointmentSlotRepository.findById(therapist.getId()).orElseThrow();
        assertThat(savedSlot)
                .extracting(AppointmentSlot::getDuration, AppointmentSlot::getBreakDuration)
                .containsExactly(Duration.ofMinutes(50), Duration.ofMinutes(10));
        assertThat(savedSlot.getTherapist().getId()).isEqualTo(therapist.getId());
    }
}
