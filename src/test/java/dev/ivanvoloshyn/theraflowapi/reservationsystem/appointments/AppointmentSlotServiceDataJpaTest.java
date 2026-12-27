package dev.ivanvoloshyn.theraflowapi.reservationsystem.appointments;

import dev.ivanvoloshyn.theraflowapi.TestContainerConfiguration;
import dev.ivanvoloshyn.theraflowapi.therapist.TherapistRepository;
import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestContainerConfiguration.class})
public class AppointmentSlotServiceDataJpaTest {
    //todo
    // I am not sure if i need it, but leave it for now

    @Autowired
    private TherapistRepository therapistRepository;

    @Test
    void healthCheck() {
        Therapist therapist = therapistRepository.findAll().getFirst();

        assertThat(therapist).isNotNull();
    }


}
