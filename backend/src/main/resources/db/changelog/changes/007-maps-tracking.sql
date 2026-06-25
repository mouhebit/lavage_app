-- liquibase formatted sql
-- changeset jihed:7

-- Add coordinates to car_washes table
ALTER TABLE car_washes ADD COLUMN IF NOT EXISTS latitude DOUBLE PRECISION;
ALTER TABLE car_washes ADD COLUMN IF NOT EXISTS longitude DOUBLE PRECISION;

-- Update existing car washes with Tunisian coordinates (Tunis area)
UPDATE car_washes SET latitude = 36.8065, longitude = 10.1815 WHERE id = 1; -- Tunis Centre
-- If there are more, we add them or user can update later.
-- Adding a dummy one for the map if id 2 exists
UPDATE car_washes SET latitude = 36.8322, longitude = 10.2378 WHERE id = 2; -- La Marsa area
UPDATE car_washes SET latitude = 36.8510, longitude = 10.2010 WHERE id = 3; -- Ariana
