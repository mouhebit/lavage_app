-- Mock Wash Types
INSERT INTO wash_types (name, description, price, estimated_duration, car_wash_id) VALUES 
('Lavage Simple', 'Lavage extérieur uniquement', 15.0, 30, 1),
('Lavage Complet', 'Intérieur et extérieur', 35.0, 60, 1),
('Polissage', 'Protection carrosserie', 120.0, 180, 1)
ON CONFLICT DO NOTHING;

-- Mock Wash Sessions (Today: 2026-04-08)
INSERT INTO wash_sessions (car_wash_id, wash_type_id, is_anonymous, guest_name, status, price_applied, arrival_time) VALUES 
(1, (SELECT id FROM wash_types WHERE name='Lavage Simple'), true, 'Client 1', 'COMPLETED', 15.0, '2026-04-08 09:00:00'),
(1, (SELECT id FROM wash_types WHERE name='Lavage Complet'), true, 'Client 2', 'COMPLETED', 35.0, '2026-04-08 10:30:00'),
(1, (SELECT id FROM wash_types WHERE name='Polissage'), true, 'Client 3', 'COMPLETED', 120.0, '2026-04-08 14:00:00'),
-- Yesterday
(1, (SELECT id FROM wash_types WHERE name='Lavage Simple'), true, 'Client 4', 'COMPLETED', 15.0, '2026-04-07 11:00:00')
ON CONFLICT DO NOTHING;

-- Mock Orders (Today)
INSERT INTO orders (user_id, car_wash_id, total_amount, status, delivery_mode, created_at) VALUES 
(2, 1, 45.0, 'COMPLETED', 'PICKUP', '2026-04-08 11:15:00'),
(2, 1, 25.0, 'COMPLETED', 'PICKUP', '2026-04-08 16:30:00')
ON CONFLICT DO NOTHING;

-- Mock Expenses (Today and Month)
INSERT INTO expenses (car_wash_id, category, amount, description, expense_date) VALUES 
(1, 'EAU', 150.0, 'Facture SONEDE', '2026-04-08'),
(1, 'ELECTRICITE', 200.0, 'Facture STEG', '2026-04-08'),
(1, 'SALAIRE', 1200.0, 'Salaire équipe A', '2026-04-01'),
(1, 'LOYER', 800.0, 'Loyer Local', '2026-04-01'),
(1, 'PRODUIT_CONSOMMABLE', 300.0, 'Achat Savon et Cire', '2026-04-05'),
(1, 'MAINTENANCE', 100.0, 'Réparation tuyau', '2026-04-07')
ON CONFLICT DO NOTHING;
