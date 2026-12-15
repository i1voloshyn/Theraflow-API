package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability;

import dev.ivanvoloshyn.theraflowapi.TestContainerConfiguration;
import dev.ivanvoloshyn.theraflowapi.account.AccountRepository;
import dev.ivanvoloshyn.theraflowapi.account.dto.AccountStatus;
import dev.ivanvoloshyn.theraflowapi.account.dto.AccountType;
import dev.ivanvoloshyn.theraflowapi.account.model.Account;
import dev.ivanvoloshyn.theraflowapi.authentication.dto.JwtPair;
import dev.ivanvoloshyn.theraflowapi.authentication.dto.PasswordSignInRequest;
import dev.ivanvoloshyn.theraflowapi.authentication.model.AuthIdentity;
import dev.ivanvoloshyn.theraflowapi.authentication.model.AuthProvider;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.DailyAvailabilityWindow;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.Lunch;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.dto.WeeklyAvailabilityRequest;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.model.AvailabilityRule;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistRepository;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistTestBuilder;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestContainerConfiguration.class)
@TestPropertySource(properties = "spring.flyway.locations=classpath:db/migration,classpath:db/migration-dev")
class AvailabilityRuleIT {
    private static final String AVAILABILITY_RULES_ENDPOINT = "/api/v1/availability-rules";
    private static final String EMAIL = "availability-rules-it@gmail.com";
    private static final String PASSWORD = "1123!Password";

    @Autowired
    private RestTestClient restTestClient;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private TherapistRepository therapistRepository;
    @Autowired
    private AvailabilityRuleRepository availabilityRuleRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private TransactionTemplate transactionTemplate;

    private UUID accountId;
    private UUID therapistId;

    @AfterEach
    void tearDown() {
        transactionTemplate.executeWithoutResult(status -> {
            availabilityRuleRepository.deleteAllByTherapistId(therapistId);
            therapistRepository.deleteById(therapistId);
            accountRepository.deleteById(accountId);
        });
    }

    @DisplayName("""
            createAvailabilityRules
            SHOULD persist availability rules
            FOR an authenticated therapist
            """)
    @Test
    void createAvailabilityRules_success() {
        persistAccountWithTherapist();
        JwtPair tokens = signIn();
        WeeklyAvailabilityRequest request = weeklyAvailabilityRequest();

        restTestClient.post()
                .uri(AVAILABILITY_RULES_ENDPOINT)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokens.access())
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().value("Location", location -> assertThat(location)
                        .endsWith(AVAILABILITY_RULES_ENDPOINT));

        transactionTemplate.executeWithoutResult(status -> {
            List<AvailabilityRule> rules = availabilityRuleRepository.findAll();

            assertThat(rules).hasSize(7).allSatisfy(rule ->
                    assertThat(rule.getTherapist().getId()).isEqualTo(therapistId));
            assertThat(rules).filteredOn(rule -> rule.getDayOfWeek() == DayOfWeek.MONDAY)
                    .singleElement()
                    .satisfies(rule -> {
                        assertThat(rule.getAvailable()).isTrue();
                        assertThat(rule.getStartTime()).isEqualTo(LocalTime.of(8, 0));
                        assertThat(rule.getEndTime()).isEqualTo(LocalTime.of(16, 0));
                        assertThat(rule.getLunchStartTime()).isEqualTo(LocalTime.of(11, 0));
                        assertThat(rule.getLunchEndTime()).isEqualTo(LocalTime.of(12, 0));
                    });
        });
    }

    private void persistAccountWithTherapist() {
        transactionTemplate.executeWithoutResult(status -> {
            Account account = new Account(AccountType.THERAPIST, AccountStatus.ACTIVE);
            account.setAuthIdentity(new AuthIdentity(
                    AuthProvider.PASSWORD,
                    EMAIL,
                    EMAIL,
                    passwordEncoder.encode(PASSWORD)));
            accountId = accountRepository.saveAndFlush(account).getId();

            Therapist therapist = TherapistTestBuilder.defaultTestTherapist();
            therapist.setAccount(account);
            therapistId = therapistRepository.saveAndFlush(therapist).getId();
        });
    }

    private JwtPair signIn() {
        return restTestClient.post()
                .uri("/api/v1/auth/password/sign-in")
                .body(new PasswordSignInRequest(EMAIL, PASSWORD))
                .exchange()
                .expectStatus().isOk()
                .returnResult(JwtPair.class)
                .getResponseBody();
    }

    private WeeklyAvailabilityRequest weeklyAvailabilityRequest() {
        return new WeeklyAvailabilityRequest(List.of(
                new DailyAvailabilityWindow(DayOfWeek.MONDAY, true,
                        LocalTime.of(8, 0), LocalTime.of(16, 0),
                        new Lunch(LocalTime.of(11, 0), LocalTime.of(12, 0))),
                new DailyAvailabilityWindow(DayOfWeek.TUESDAY, true,
                        LocalTime.of(8, 0), LocalTime.of(16, 0),
                        new Lunch(LocalTime.of(11, 0), LocalTime.of(12, 0))),
                new DailyAvailabilityWindow(DayOfWeek.WEDNESDAY, true,
                        LocalTime.of(8, 0), LocalTime.of(16, 0),
                        new Lunch(LocalTime.of(11, 0), LocalTime.of(12, 0))),
                new DailyAvailabilityWindow(DayOfWeek.THURSDAY, true,
                        LocalTime.of(8, 0), LocalTime.of(16, 0),
                        new Lunch(LocalTime.of(11, 0), LocalTime.of(12, 0))),
                new DailyAvailabilityWindow(DayOfWeek.FRIDAY, true,
                        LocalTime.of(8, 0), LocalTime.of(16, 0),
                        new Lunch(LocalTime.of(11, 0), LocalTime.of(12, 0))),
                new DailyAvailabilityWindow(DayOfWeek.SATURDAY, false, null, null, null),
                new DailyAvailabilityWindow(DayOfWeek.SUNDAY, false, null, null, null)
        ));
    }
}
