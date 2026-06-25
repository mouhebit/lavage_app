-- Mock data for dynamic dashboard testing
-- Get an admin user ID
DO $$
DECLARE
    admin_id bigint;
    car_wash_id_val bigint;
BEGIN
    SELECT id INTO admin_id FROM users WHERE username = 'admin_lavage' LIMIT 1;
    
    -- Create a CarWash if not exists (using admin_id)
    INSERT INTO car_washes (name, address, admin_id) 
    SELECT 'Station Centrale', '123 Rue de la Paix', admin_id
    WHERE NOT EXISTS (SELECT 1 FROM car_washes WHERE name = 'Station Centrale');
    
    SELECT id INTO car_wash_id_val FROM car_washes WHERE name = 'Station Centrale' LIMIT 1;

    -- Create WashTypes
    INSERT INTO wash_types (name, price, estimated_duration, car_wash_id)
    SELECT 'Lavage Express', 10.0, 15, car_wash_id_val
    WHERE NOT EXISTS (SELECT 1 FROM wash_types WHERE name = 'Lavage Express' AND car_wash_id = car_wash_id_val);
    
    INSERT INTO wash_types (name, price, estimated_duration, car_wash_id)
    SELECT 'Lavage Complet', 25.0, 30, car_wash_id_val
    WHERE NOT EXISTS (SELECT 1 FROM wash_types WHERE name = 'Lavage Complet' AND car_wash_id = car_wash_id_val);
    
    INSERT INTO wash_types (name, price, estimated_duration, car_wash_id)
    SELECT 'Lavage Premium', 45.0, 45, car_wash_id_val
    WHERE NOT EXISTS (SELECT 1 FROM wash_types WHERE name = 'Lavage Premium' AND car_wash_id = car_wash_id_val);

    -- Insert Wash Sessions for the last 7 days
    -- Today
    INSERT INTO wash_sessions (car_wash_id, wash_type_id, is_anonymous, status, price_applied, arrival_time)
    SELECT car_wash_id_val, id, true, 'COMPLETED', price, CURRENT_DATE + TIME '09:00:00' FROM wash_types WHERE name = 'Lavage Express';
    
    INSERT INTO wash_sessions (car_wash_id, wash_type_id, is_anonymous, status, price_applied, arrival_time)
    SELECT car_wash_id_val, id, true, 'COMPLETED', price, CURRENT_DATE + TIME '10:30:00' FROM wash_types WHERE name = 'Lavage Complet';
    
    INSERT INTO wash_sessions (car_wash_id, wash_type_id, is_anonymous, status, price_applied, arrival_time)
    SELECT car_wash_id_val, id, true, 'WAITING', price, CURRENT_DATE + TIME '14:00:00' FROM wash_types WHERE name = 'Lavage Express';

    -- Yesterday
    INSERT INTO wash_sessions (car_wash_id, wash_type_id, is_anonymous, status, price_applied, arrival_time)
    SELECT car_wash_id_val, id, true, 'COMPLETED', price, CURRENT_DATE - INTERVAL '1 day' + TIME '08:30:00' FROM wash_types WHERE name = 'Lavage Complet';

    INSERT INTO wash_sessions (car_wash_id, wash_type_id, is_anonymous, status, price_applied, arrival_time)
    SELECT car_wash_id_val, id, true, 'COMPLETED', price, CURRENT_DATE - INTERVAL '1 day' + TIME '11:00:00' FROM wash_types WHERE name = 'Lavage Premium';

    -- Past days
    INSERT INTO wash_sessions (car_wash_id, wash_type_id, is_anonymous, status, price_applied, arrival_time)
    SELECT car_wash_id_val, id, true, 'COMPLETED', price, CURRENT_DATE - INTERVAL '2 days' + TIME '10:00:00' FROM wash_types WHERE name = 'Lavage Express';

    INSERT INTO wash_sessions (car_wash_id, wash_type_id, is_anonymous, status, price_applied, arrival_time)
    SELECT car_wash_id_val, id, true, 'COMPLETED', price, CURRENT_DATE - INTERVAL '3 days' + TIME '09:00:00' FROM wash_types WHERE name = 'Lavage Premium';

    -- Insert Product Orders
    INSERT INTO orders (user_id, car_wash_id, total_amount, status, delivery_mode, created_at)
    VALUES
    (admin_id, car_wash_id_val, 15.0, 'COMPLETED', 'PICKUP', CURRENT_DATE + TIME '11:00:00'),
    (admin_id, car_wash_id_val, 5.5, 'COMPLETED', 'PICKUP', CURRENT_DATE - INTERVAL '1 day' + TIME '14:00:00');
END $$;
