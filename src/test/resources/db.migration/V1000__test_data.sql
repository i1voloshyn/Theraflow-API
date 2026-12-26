INSERT INTO accounts (type, status)
VALUES ('THERAPIST', 'ACTIVE');

INSERT INTO auth_identities (account_id, provider, provider_user_id, password_hash, email)
VALUES ((SELECT id
         FROM accounts
         WHERE type = 'THERAPIST'
           AND status = 'ACTIVE'
         ORDER BY created_at DESC
         LIMIT 1),
        'PASSWORD',
        'appointment-slot-test@gmail.com',
        '{bcrypt}$2y$10$yuC7zxraadUQ1C.OuH48MuHPcWWWMV5YiKmljRe/tK7HjgRUccgn6',
        'valid-email@gmail.com');

INSERT INTO therapists ( account_id, first_name, last_name, license_number, professional_title)
VALUES ((SELECT account_id
         FROM auth_identities
         WHERE email = 'valid-email@gmail.com'),
        'Joe',
        'Toronto',
        'PL-1234',
        'Psychotherapist');

INSERT INTO appointment_rules (therapist_id, duration_minutes, break_duration_minutes)
VALUES ((SELECT id
         FROM therapists
         WHERE license_number = 'PL-1234'),
        50,
        10);

INSERT INTO availability_rules
    (id, therapist_id, available, day_of_week, start_time, end_time, lunch_start_time, lunch_end_time)
VALUES
    (gen_random_uuid(), (SELECT id FROM therapists WHERE license_number = 'PL-1234'), TRUE,  'MONDAY',    '08:00', '16:00', '11:00', '12:00'),
    (gen_random_uuid(), (SELECT id FROM therapists WHERE license_number = 'PL-1234'), TRUE,  'TUESDAY',   '08:00', '16:00', '11:00', '12:00'),
    (gen_random_uuid(), (SELECT id FROM therapists WHERE license_number = 'PL-1234'), TRUE,  'WEDNESDAY', '08:00', '16:00', '11:00', '12:00'),
    (gen_random_uuid(), (SELECT id FROM therapists WHERE license_number = 'PL-1234'), TRUE,  'THURSDAY',  '08:00', '16:00', '11:00', '12:00'),
    (gen_random_uuid(), (SELECT id FROM therapists WHERE license_number = 'PL-1234'), TRUE,  'FRIDAY',    '08:00', '16:00', '11:00', '12:00'),
    (gen_random_uuid(), (SELECT id FROM therapists WHERE license_number = 'PL-1234'), FALSE, 'SATURDAY',  NULL,     NULL,     NULL,     NULL),
    (gen_random_uuid(), (SELECT id FROM therapists WHERE license_number = 'PL-1234'), FALSE, 'SUNDAY',    NULL,     NULL,     NULL,     NULL);
