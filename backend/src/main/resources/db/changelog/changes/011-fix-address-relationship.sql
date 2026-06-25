-- liquibase formatted sql
-- changeset admin:11 splitStatements:false

DO $$
BEGIN
    -- 1. Create the addresses table if it does not exist
    CREATE TABLE IF NOT EXISTS addresses (
        id BIGSERIAL PRIMARY KEY,
        street VARCHAR(255) NOT NULL,
        city VARCHAR(255) NOT NULL,
        postal_code VARCHAR(255) NOT NULL
    );

    -- 2. Add the address_id column to car_washes if not exists
    IF NOT EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'car_washes' AND column_name = 'address_id'
    ) THEN
        ALTER TABLE car_washes ADD COLUMN address_id BIGINT;
    END IF;

    -- 3. Add foreign key constraint if not exists
    IF NOT EXISTS (
        SELECT 1 
        FROM information_schema.table_constraints 
        WHERE constraint_name = 'fk_car_washes_address_id'
    ) THEN
        ALTER TABLE car_washes 
        ADD CONSTRAINT fk_car_washes_address_id 
        FOREIGN KEY (address_id) REFERENCES addresses (id) 
        ON DELETE SET NULL;
    END IF;

    -- 4. Migrate existing data from old address column to addresses table
    IF EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'car_washes' AND column_name = 'address'
    ) THEN
        DECLARE
            r RECORD;
            new_addr_id BIGINT;
        BEGIN
            FOR r IN SELECT id, address FROM car_washes WHERE address_id IS NULL AND address IS NOT NULL LOOP
                INSERT INTO addresses (street, city, postal_code) 
                VALUES (r.address, 'Tunis', '1000') 
                RETURNING id INTO new_addr_id;
                
                UPDATE car_washes SET address_id = new_addr_id WHERE id = r.id;
            END LOOP;
        END;
    END IF;

    -- 5. Drop the old legacy address column
    IF EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'car_washes' AND column_name = 'address'
    ) THEN
        ALTER TABLE car_washes DROP COLUMN address;
    END IF;
END $$;
