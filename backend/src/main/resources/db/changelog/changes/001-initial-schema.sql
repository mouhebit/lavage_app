-- liquibase formatted sql
-- changeset admin:1

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(30) NOT NULL
);

CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_id INT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user_id FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_user_roles_role_id FOREIGN KEY (role_id) REFERENCES roles (id)
);

CREATE TABLE car_washes (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    admin_id BIGINT NOT NULL,
    CONSTRAINT fk_car_washes_admin_id FOREIGN KEY (admin_id) REFERENCES users (id)
);

CREATE TABLE wash_types (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    price DOUBLE PRECISION NOT NULL,
    estimated_duration INTEGER NOT NULL,
    car_wash_id BIGINT NOT NULL,
    CONSTRAINT fk_wash_types_car_wash_id FOREIGN KEY (car_wash_id) REFERENCES car_washes (id)
);

CREATE TABLE shifts (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    capacity INTEGER NOT NULL DEFAULT 1,
    car_wash_id BIGINT NOT NULL,
    CONSTRAINT fk_shifts_car_wash_id FOREIGN KEY (car_wash_id) REFERENCES car_washes (id)
);

CREATE TABLE bookings (
    id BIGSERIAL PRIMARY KEY,
    booking_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status VARCHAR(255) NOT NULL,
    car_wash_id BIGINT NOT NULL,
    wash_type_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_bookings_car_wash_id FOREIGN KEY (car_wash_id) REFERENCES car_washes (id),
    CONSTRAINT fk_bookings_wash_type_id FOREIGN KEY (wash_type_id) REFERENCES wash_types (id),
    CONSTRAINT fk_bookings_user_id FOREIGN KEY (user_id) REFERENCES users (id)
);
