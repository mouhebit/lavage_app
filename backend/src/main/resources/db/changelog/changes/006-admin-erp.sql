-- liquibase formatted sql
-- changeset admin:6

CREATE TABLE expenses (
    id BIGSERIAL PRIMARY KEY,
    car_wash_id BIGINT NOT NULL,
    category VARCHAR(50) NOT NULL,
    amount DOUBLE PRECISION NOT NULL,
    description VARCHAR(500) NOT NULL,
    expense_date DATE NOT NULL,
    CONSTRAINT fk_expenses_car_wash_id FOREIGN KEY (car_wash_id) REFERENCES car_washes (id)
);

CREATE TABLE wash_sessions (
    id BIGSERIAL PRIMARY KEY,
    car_wash_id BIGINT NOT NULL,
    wash_type_id BIGINT,
    is_anonymous BOOLEAN NOT NULL DEFAULT TRUE,
    guest_name VARCHAR(255),
    license_plate VARCHAR(20),
    status VARCHAR(50) NOT NULL,
    price_applied DOUBLE PRECISION NOT NULL,
    arrival_time TIMESTAMP NOT NULL,
    departure_time TIMESTAMP,
    CONSTRAINT fk_wash_session_car_wash_id FOREIGN KEY (car_wash_id) REFERENCES car_washes (id),
    CONSTRAINT fk_wash_session_wash_type_id FOREIGN KEY (wash_type_id) REFERENCES wash_types (id)
);

CREATE TABLE daily_cash_reports (
    id BIGSERIAL PRIMARY KEY,
    car_wash_id BIGINT NOT NULL,
    report_date DATE NOT NULL,
    total_revenue DOUBLE PRECISION NOT NULL,
    total_expenses DOUBLE PRECISION NOT NULL,
    net_profit DOUBLE PRECISION NOT NULL,
    CONSTRAINT fk_daily_report_car_wash_id FOREIGN KEY (car_wash_id) REFERENCES car_washes (id)
);
