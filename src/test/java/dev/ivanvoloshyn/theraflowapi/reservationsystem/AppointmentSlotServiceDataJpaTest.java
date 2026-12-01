package dev.ivanvoloshyn.theraflowapi.reservationsystem;

import dev.ivanvoloshyn.theraflowapi.TestContainerConfiguration;
import dev.ivanvoloshyn.theraflowapi.account.AccountRepository;
import dev.ivanvoloshyn.theraflowapi.account.AccountTestBuilder;
import dev.ivanvoloshyn.theraflowapi.account.model.Account;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.dto.AppointmentRuleRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.model.AppointmentRule;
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
@Import({TestContainerConfiguration.class, AppointmentRuleService.class, AppointmentSlotMapperImpl.class})
class AppointmentSlotServiceDataJpaTest {

    @Autowired
    private AppointmentRuleService appointmentSlotService;
    @Autowired
    private AppointmentRuleRepository appointmentSlotRepository;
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

        AppointmentRuleRequest request = new AppointmentRuleRequest(
                Duration.ofMinutes(50), Duration.ofMinutes(10));

        appointmentSlotService.addAppointmentRule(account.getId(), request);
        entityManager.flush();
        entityManager.clear();

        AppointmentRule savedSlot = appointmentSlotRepository.findById(therapist.getId()).orElseThrow();
        assertThat(savedSlot)
                .extracting(AppointmentRule::getDuration, AppointmentRule::getBreakDuration)
                .containsExactly(Duration.ofMinutes(50), Duration.ofMinutes(10));
        assertThat(savedSlot.getTherapist().getId()).isEqualTo(therapist.getId());
    }
}
