
CREATE TABLE IF NOT EXISTS customers (
                                         id UUID PRIMARY KEY,
                                         name VARCHAR(255) NOT NULL,
    phone VARCHAR(50) NOT NULL
    );

CREATE TABLE IF NOT EXISTS hookahs (
                                       id UUID PRIMARY KEY,
                                       name VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    rental_price NUMERIC(10, 2) NOT NULL CHECK (rental_price >= 0),
    available BOOLEAN NOT NULL
    );

CREATE TABLE IF NOT EXISTS tobaccos (
                                        id UUID PRIMARY KEY,
                                        brand VARCHAR(255) NOT NULL,
    flavor VARCHAR(255) NOT NULL,
    weight INTEGER NOT NULL CHECK (weight > 0),
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0)
    );

CREATE TABLE IF NOT EXISTS additional_services (
                                                   id UUID PRIMARY KEY,
                                                   name VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    price NUMERIC(10, 2) NOT NULL CHECK (price >= 0)
    );

CREATE TABLE IF NOT EXISTS orders (
                                      id UUID PRIMARY KEY,
                                      customer_id UUID NOT NULL REFERENCES customers(id),
    hookah_id UUID NOT NULL REFERENCES hookahs(id),
    city VARCHAR(255) NOT NULL,
    street VARCHAR(255) NOT NULL,
    house VARCHAR(50) NOT NULL,
    apartment VARCHAR(50),
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL
    );

CREATE TABLE IF NOT EXISTS order_tobaccos (
                                              order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    tobacco_id UUID NOT NULL REFERENCES tobaccos(id),
    PRIMARY KEY (order_id, tobacco_id)
    );

CREATE TABLE IF NOT EXISTS order_additional_services (
                                                         order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    service_id UUID NOT NULL REFERENCES additional_services(id),
    PRIMARY KEY (order_id, service_id)
    );

CREATE INDEX IF NOT EXISTS idx_orders_customer_id
    ON orders(customer_id);

CREATE TABLE IF NOT EXISTS users (
                                     id UUID PRIMARY KEY,
                                     username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
    CHECK (role IN ('USER', 'ADMIN')),
    customer_id UUID UNIQUE REFERENCES customers(id)
    ON DELETE SET NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CHECK (
(role = 'ADMIN' AND customer_id IS NULL)
    OR
(role = 'USER' AND customer_id IS NOT NULL)
    )
    );
