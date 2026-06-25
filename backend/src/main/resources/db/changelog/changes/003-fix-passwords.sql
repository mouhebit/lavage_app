-- liquibase formatted sql
-- changeset admin:3

UPDATE users SET password = '$2a$10$KjDLAb5Im8b6.UZDWwsXo.4hUQw6dhsFO9NTTMcrMNgI6djB6QJ3.' WHERE username IN ('superadmin', 'admin_lavage');
