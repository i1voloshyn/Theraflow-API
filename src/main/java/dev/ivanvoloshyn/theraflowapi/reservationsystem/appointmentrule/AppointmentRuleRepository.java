package dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule;

import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.model.AppointmentRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AppointmentRuleRepository extends JpaRepository<AppointmentRule, UUID> {
}
