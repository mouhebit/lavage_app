-- liquibase formatted sql
-- changeset admin:4

ALTER TABLE users ADD COLUMN loyalty_points INTEGER NOT NULL DEFAULT 0;

CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    price DOUBLE PRECISION NOT NULL,
    stock_quantity INTEGER NOT NULL,
    car_wash_id BIGINT NOT NULL,
    CONSTRAINT fk_products_car_wash_id FOREIGN KEY (car_wash_id) REFERENCES car_washes (id)
);

CREATE TABLE purchases (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    car_wash_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    purchase_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_purchases_user_id FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_purchases_car_wash_id FOREIGN KEY (car_wash_id) REFERENCES car_washes (id),
    CONSTRAINT fk_purchases_product_id FOREIGN KEY (product_id) REFERENCES products (id)
);

CREATE TABLE loyalty_transactions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    points INTEGER NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_loyalty_user_id FOREIGN KEY (user_id) REFERENCES users (id)
);
