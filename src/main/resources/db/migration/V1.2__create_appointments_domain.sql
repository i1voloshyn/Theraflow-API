CREATE TABLE appointment_rules
(
    therapist_id           UUID                     NOT NULL UNIQUE,
    duration_minutes       SMALLINT                 NOT NULL,
    break_duration_minutes SMALLINT                 NOT NULL,
    created_at             TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at             TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_appointment_slot PRIMARY KEY (therapist_id),
    CONSTRAINT fk_appointment_slot_therapists FOREIGN KEY (therapist_id) REFERENCES therapists (id),
    CONSTRAINT ck_duration_minutes_is_positive CHECK (duration_minutes > 0),
    CONSTRAINT ck_break_duration_minutes_is_positive CHECK (break_duration_minutes > 0)
);

CREATE TABLE availability_rules
(
    id               UUID,
    therapist_id     UUID                     NOT NULL,
    available        BOOLEAN                  NOT NULL,
    day_of_week      TEXT                     NOT NULL,
    start_time       TIME,
    end_time         TIME,
    lunch_start_time TIME,
    lunch_end_time   TIME,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_availability_rules PRIMARY KEY (id),
    CONSTRAINT fk_availability_rules_therapists FOREIGN KEY (therapist_id) REFERENCES therapists (id)
);

CREATE FUNCTION set_updated_at()
    RETURNS TRIGGER AS
$$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language plpgsql;

CREATE TRIGGER trg_appointment_slots_updated_at
    BEFORE UPDATE
    ON appointment_rules
    FOR EACH ROW
EXECUTE FUNCTION set_updated_at()
;


