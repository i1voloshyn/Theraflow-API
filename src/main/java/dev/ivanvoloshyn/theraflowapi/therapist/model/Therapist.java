package dev.ivanvoloshyn.theraflowapi.therapist.model;

import dev.ivanvoloshyn.theraflowapi.account.model.Account;
import dev.ivanvoloshyn.theraflowapi.practicelocation.model.PracticeLocation;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.appointmentrule.model.AppointmentRule;
import dev.ivanvoloshyn.theraflowapi.reservationsystem.availability.model.AvailabilityRule;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name = "therapists")
public class Therapist {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String firstName;
    private String lastName;
    private String licenseNumber;
    @Setter
    private String professionalTitle;
    @Generated(event = EventType.INSERT)
    @Column(insertable = false, updatable = false)
    private Instant createdAt;
    @Generated(event = {EventType.INSERT, EventType.UPDATE})
    private Instant updatedAt;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", referencedColumnName = "id", nullable = false)
    @Setter
    private Account account;

    @OneToMany(mappedBy = "therapist", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    @Setter(value = AccessLevel.NONE)
    private Set<PracticeLocation> locations = new HashSet<>();

    //Eager loading is needed for creating an Appointment Slots

    @OneToMany(mappedBy = "therapist", fetch = FetchType.EAGER,cascade = CascadeType.PERSIST)
    @Setter(AccessLevel.NONE)
    private Set<AvailabilityRule> availabilityRules = new HashSet<>();

    @OneToOne(mappedBy = "therapist", cascade = CascadeType.PERSIST)
    @Setter
    private AppointmentRule appointmentRule;


    public Therapist(String firstName, String lastName, String licenseNumber, String professionalTitle) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.licenseNumber = licenseNumber;
        this.professionalTitle = professionalTitle;
    }

    public void addLocation(PracticeLocation location) {
        if (locations.add(location)) {
            location.setTherapist(this);
        }
    }

    public void addAppointmentRule(AppointmentRule rule) {
        this.appointmentRule = rule;
        rule.setTherapist(this);
    }

    public void addAvailabilityRules(List<AvailabilityRule> rules) {
        rules.forEach(rule -> {
                    if (availabilityRules.add(rule)) {
                        rule.setTherapist(this);
                    }
                }
        );
        //maybe there is a better way to add collection of elements ???
    }

}
