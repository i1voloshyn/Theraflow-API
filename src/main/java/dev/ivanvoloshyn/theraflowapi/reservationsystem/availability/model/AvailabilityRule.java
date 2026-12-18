package dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.model;

import dev.ivanvoloshyn.theraflowapi.therapist.model.Therapist;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.generator.EventType;
import org.hibernate.type.SqlTypes;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "availability_rules")
@Setter
@Getter
@RequiredArgsConstructor
public class AvailabilityRule {
    @Id
    @Setter(AccessLevel.NONE)
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private Boolean available;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "day_of_week")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    @Column(name = "lunch_start_time")
    private LocalTime lunchStartTime;
    @Column(name = "lunch_end_time")
    private LocalTime lunchEndTime;
    @Generated(event = EventType.INSERT)
    @Column(insertable = false)
    @Setter(AccessLevel.NONE)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "therapist_id")
    private Therapist therapist;
}
