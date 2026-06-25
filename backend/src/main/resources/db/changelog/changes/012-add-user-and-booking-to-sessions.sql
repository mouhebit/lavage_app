-- liquibase formatted sql
-- changeset admin:12 splitStatements:false

ALTER TABLE wash_sessions ADD COLUMN IF NOT EXISTS user_id BIGINT;
ALTER TABLE wash_sessions ADD COLUMN IF NOT EXISTS booking_id BIGINT;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_wash_session_user_id') THEN
        ALTER TABLE wash_sessions ADD CONSTRAINT fk_wash_session_user_id FOREIGN KEY (user_id) REFERENCES users (id);
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_wash_session_booking_id') THEN
        ALTER TABLE wash_sessions ADD CONSTRAINT fk_wash_session_booking_id FOREIGN KEY (booking_id) REFERENCES bookings (id);
    END IF;
END $$;
