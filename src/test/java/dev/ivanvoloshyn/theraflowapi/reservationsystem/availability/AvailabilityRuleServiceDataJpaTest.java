package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability;

import dev.ivanvoloshyn.theraflowapi.TestContainerConfiguration;
import dev.ivanvoloshyn.theraflowapi.account.AccountRepository;
import dev.ivanvoloshyn.theraflowapi.account.AccountTestBuilder;
import dev.ivanvoloshyn.theraflowapi.account.model.Account;
import dev.ivanvoloshyn.theraflowapi.exception.exceptions.ResourceConflictException;
import dev.ivanvoloshyn.theraflowapi.exception.model.ErrorCode;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.DailyAvailabilityWindow;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.Lunch;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.model.AvailabilityRule;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistRepository;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistService;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistTestBuilder;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestContainerConfiguration.class, AvailabilityRuleService.class, AvailabilityRuleMapperImpl.class})
class AvailabilityRuleServiceDataJpaTest {

    @Autowired
    private AvailabilityRuleService availabilityRuleService;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TherapistRepository therapistRepository;
    @Autowired
    private EntityManager entityManager;
    @MockitoBean
    private TherapistService therapistService;

    private Therapist therapist;
    private Account account;

    @BeforeEach
    void setUp() {
        saveAccountWithTherapist();
    }

    @DisplayName("""
            addAvailabilityRules
            SHOULD persist list of rules
            """)
    @Test
    void addAvailabilityRules() {
        WeeklyAvailabilityRequest request = createAvailabilityRulesRequest();

        availabilityRuleService.addAvailabilityRules(request, account.getId());
        entityManager.flush();
        entityManager.clear();
        Set<AvailabilityRule> actual = therapist.getAvailabilityRules();

        assertThat(actual.size()).isEqualTo(7);
    }

    @DisplayName("""
            addAvailabilityRules
            WHEN rules are already present
            SHOULD throw ResourceConflictException
            """)
    @Test
    void addAvailabilityRules_whenRulesArePresent() {
        WeeklyAvailabilityRequest request = createAvailabilityRulesRequest();

        availabilityRuleService.addAvailabilityRules(request, account.getId());
        entityManager.flush();
        entityManager.clear();
        //add second time
        assertThatExceptionOfType(ResourceConflictException.class)
                .isThrownBy(() -> availabilityRuleService.addAvailabilityRules(request, account.getId()))
                .matches(ex -> ex.getErrorCode().equals(ErrorCode.AVAILABILITY_RULES_ALREADY_CREATED));


        Set<AvailabilityRule> actual = therapist.getAvailabilityRules();

        assertThat(actual.size()).isEqualTo(7);
    }

    private void saveAccountWithTherapist() {
        account = accountRepository.saveAndFlush(AccountTestBuilder.therapistVerifiedAccount());
        therapist = TherapistTestBuilder.defaultTestTherapist();
        therapist.setAccount(account);
        therapist = therapistRepository.saveAndFlush(therapist);
        when(therapistService.findTherapistByAccountId(account.getId())).thenReturn(therapist);
    }

    private WeeklyAvailabilityRequest createAvailabilityRulesRequest() {
        List<DailyAvailabilityWindow> windows = new ArrayList<>();
        for (int i = 0; i <= 6; i++) {
            if (i < 5) {
                windows.add(createWindow(i));
            } else {
                DayOfWeek day = DayOfWeek.of(i + 1);
                windows.add(new DailyAvailabilityWindow(day, false, null, null, null));
            }

        }
        return new WeeklyAvailabilityRequest(windows);
    }

    private DailyAvailabilityWindow createWindow(int i) {
        DayOfWeek day = DayOfWeek.of(i + 1);
        boolean available = true;
        LocalTime start = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(16, 0);
        Lunch lunch = new Lunch(
                LocalTime.of(11, 0),
                LocalTime.of(12, 0)
        );

        return new DailyAvailabilityWindow(day, available, start, end, lunch);
    }

}