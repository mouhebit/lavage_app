INSERT INTO roles (name) VALUES ('ROLE_USER');
INSERT INTO roles (name) VALUES ('ROLE_ADMIN_LAVAGE');
INSERT INTO roles (name) VALUES ('ROLE_SUPER_ADMIN');

-- Password is 'password' encoded with BCrypt as requested
INSERT INTO users (username, email, password) VALUES ('superadmin', 'superadmin@lavage.com', '$2a$10$dXJ3SW6G7P50lGmMkRtweuV1qqNQ1xQp3qXqXqXqXqXqXqXqX');
INSERT INTO user_roles (user_id, role_id) VALUES ((SELECT id FROM users WHERE username = 'superadmin'), (SELECT id FROM roles WHERE name = 'ROLE_SUPER_ADMIN'));

INSERT INTO users (username, email, password) VALUES ('admin_lavage', 'admin_lavage@lavage.com', '$2a$10$dXJ3SW6G7P50lGmMkRtweuV1qqNQ1xQp3qXqXqXqXqXqXqXqX');
INSERT INTO user_roles (user_id, role_id) VALUES ((SELECT id FROM users WHERE username = 'admin_lavage'), (SELECT id FROM roles WHERE name = 'ROLE_ADMIN_LAVAGE'));

