-- liquibase formatted sql
-- changeset admin:9 failOnError:false

ALTER TABLE users ADD COLUMN IF NOT EXISTS avatar_url VARCHAR(500);

CREATE TABLE IF NOT EXISTS vehicles (
    id BIGSERIAL PRIMARY KEY,
    license_plate VARCHAR(50) NOT NULL,
    brand VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    color VARCHAR(50),
    year INTEGER,
    is_default BOOLEAN DEFAULT FALSE,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_vehicles_user_id FOREIGN KEY (user_id) REFERENCES users (id)
);

-- Unique index to ensure one license plate per user
DROP INDEX IF EXISTS idx_unique_vehicle_per_user;
CREATE UNIQUE INDEX idx_unique_vehicle_per_user ON vehicles (user_id, license_plate);

ALTER TABLE bookings ADD COLUMN IF NOT EXISTS vehicle_id BIGINT;
ALTER TABLE bookings ADD CONSTRAINT fk_bookings_vehicle_id FOREIGN KEY (vehicle_id) REFERENCES vehicles (id);
