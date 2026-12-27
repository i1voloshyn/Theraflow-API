package dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.model;

import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "appointment_rules")
public class AppointmentRule {
    @Id
    @Setter(AccessLevel.NONE)
    private UUID id;
    @Column(name = "duration_minutes")
    @Convert(converter = DurationMinutesConverter.class)
    private Duration duration;
    @Convert(converter = DurationMinutesConverter.class)
    @Column(name = "break_duration_minutes")
    private Duration breakDuration;
    @Generated(event = EventType.INSERT)
    @Column(insertable = false)
    @Setter(AccessLevel.NONE)
    private Instant createdAt;
    @Generated(event = {EventType.INSERT, EventType.UPDATE})
    @Column(insertable = false)
    @Setter(AccessLevel.NONE)
    private Instant updatedAt;

    @MapsId
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "therapist_id")
    private Therapist therapist;
}
