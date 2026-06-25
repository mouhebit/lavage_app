UPDATE users SET password = '$2a$10$dXJ3SW6G7P50lGmMkRtweuV1qqNQ1xQp3qXqXqXqXqXqXqXqX' WHERE username = 'admin_lavage';
INSERT INTO user_roles (user_id, role_id) VALUES (
    (SELECT id FROM users WHERE username = 'admin_lavage'),
    (SELECT id FROM roles WHERE name = 'ROLE_ADMIN_LAVAGE')
) ON CONFLICT DO NOTHING;
