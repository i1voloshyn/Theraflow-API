package dev.ivanvoloshyn.theraflowapi.reservationsystem;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.model.AppointmentRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AppointmentRuleRepository extends JpaRepository<AppointmentRule, UUID> {
}
