-- liquibase formatted sql
-- changeset admin:2

INSERT INTO roles (name) VALUES ('ROLE_USER');
INSERT INTO roles (name) VALUES ('ROLE_ADMIN_LAVAGE');
INSERT INTO roles (name) VALUES ('ROLE_SUPER_ADMIN');

-- Password is 'password' encoded with BCrypt
INSERT INTO users (username, email, password) VALUES ('superadmin', 'superadmin@lavage.com', '$2a$10$eEw.xN2p4y4zEKXG.v2a0ucL/lK9S5hSj2CqC9gYl6K4VdZ4lZ8G6'); 
INSERT INTO user_roles (user_id, role_id) VALUES ((SELECT id FROM users WHERE username='superadmin'), (SELECT id FROM roles WHERE name='ROLE_SUPER_ADMIN'));

-- Ajout d'un admin lavage de test
INSERT INTO users (username, email, password) VALUES ('admin_lavage', 'admin@lavage.com', '$2a$10$eEw.xN2p4y4zEKXG.v2a0ucL/lK9S5hSj2CqC9gYl6K4VdZ4lZ8G6'); 
INSERT INTO user_roles (user_id, role_id) VALUES ((SELECT id FROM users WHERE username='admin_lavage'), (SELECT id FROM roles WHERE name='ROLE_ADMIN_LAVAGE'));

-- Ajout d'un lavage de test
INSERT INTO car_washes (name, address, admin_id) VALUES ('Lavage Super Clean', '123 Rue de Tunis', (SELECT id FROM users WHERE username='admin_lavage'));
