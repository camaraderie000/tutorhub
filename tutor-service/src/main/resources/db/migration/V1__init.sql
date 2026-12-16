CREATE TABLE subjects (
                          id   BIGSERIAL PRIMARY KEY,
                          name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE tutors (
                        user_id      UUID PRIMARY KEY,
                        display_name VARCHAR(100) NOT NULL,
                        bio          TEXT,
                        hourly_rate  BIGINT       NOT NULL CHECK (hourly_rate > 0),
                        currency     VARCHAR(3)   NOT NULL,
                        language     VARCHAR(2)   NOT NULL,
                        created_at   TIMESTAMPTZ  NOT NULL,
                        updated_at   TIMESTAMPTZ  NOT NULL
);

CREATE TABLE tutor_subjects (
                                tutor_id   UUID   NOT NULL REFERENCES tutors (user_id) ON DELETE CASCADE,
                                subject_id BIGINT NOT NULL REFERENCES subjects (id),
                                PRIMARY KEY (tutor_id, subject_id)
);

INSERT INTO subjects (name) VALUES ('Mathematics'), ('English'), ('Physics'), ('Chemistry'), ('Programming');