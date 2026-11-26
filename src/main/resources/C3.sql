ALTER TABLE exercise
    ALTER COLUMN deadline DROP NOT NULL,
    ADD COLUMN duration_minutes INTEGER;

ALTER TABLE exercise
    ADD CONSTRAINT check_duration_positive
    CHECK (duration_minutes IS NULL OR duration_minutes > 0);

CREATE TABLE IF NOT EXISTS exercise_attempt
(
    id          BIGSERIAL PRIMARY KEY,
    exercise_id BIGINT NOT NULL REFERENCES exercise(id),
    student_id  BIGINT NOT NULL REFERENCES student(id),
    started_at  TIMESTAMP NOT NULL DEFAULT now(),

    UNIQUE (exercise_id, student_id)
);