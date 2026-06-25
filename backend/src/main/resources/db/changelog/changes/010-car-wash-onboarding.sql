-- liquibase formatted sql
-- changeset jihed:010-car-wash-onboarding
-- Add onboarding fields to car_washes
ALTER TABLE car_washes ADD COLUMN IF NOT EXISTS status VARCHAR(255) DEFAULT 'ONHOLD';
ALTER TABLE car_washes ADD COLUMN IF NOT EXISTS simultaneous_capacity INTEGER DEFAULT 1;
ALTER TABLE car_washes ADD COLUMN IF NOT EXISTS opening_time TIME;
ALTER TABLE car_washes ADD COLUMN IF NOT EXISTS closing_time TIME;

-- Table for staff per day
CREATE TABLE IF NOT EXISTS car_wash_staff (
    car_wash_id BIGINT NOT NULL,
    staff_count INTEGER,
    day_of_week VARCHAR(255) NOT NULL,
    PRIMARY KEY (car_wash_id, day_of_week),
    CONSTRAINT fk_car_wash_staff FOREIGN KEY (car_wash_id) REFERENCES car_washes(id)
);

-- Update existing car washes to ONHOLD if they were null
UPDATE car_washes SET status = 'ONHOLD' WHERE status IS NULL;
UPDATE car_washes SET simultaneous_capacity = 1 WHERE simultaneous_capacity IS NULL;
