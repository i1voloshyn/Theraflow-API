package dev.ivanvoloshyn.theraflowapi.therapist;

import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface TherapistRepository extends JpaRepository<Therapist, UUID>, JpaSpecificationExecutor<Therapist> {

    @Query("""
            SELECT t FROM Therapist t WHERE t.account.id = :accountId
            """)
    Optional<Therapist> findTherapistByAccountId(@Param("accountId") UUID accountId);
}
