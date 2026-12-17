ALTER TABLE tutors ADD COLUMN rating_avg   NUMERIC(3, 2) NOT NULL DEFAULT 0;
ALTER TABLE tutors ADD COLUMN rating_count INTEGER       NOT NULL DEFAULT 0;

ALTER TABLE tutors ADD COLUMN search_vector tsvector GENERATED ALWAYS AS (
    to_tsvector('simple', coalesce(display_name, '') || ' ' || coalesce(bio, ''))
    ) STORED;

CREATE INDEX idx_tutors_search_vector ON tutors USING GIN (search_vector);
CREATE INDEX idx_tutors_hourly_rate ON tutors (hourly_rate);