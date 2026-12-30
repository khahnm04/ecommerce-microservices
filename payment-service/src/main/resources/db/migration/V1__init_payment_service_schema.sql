CREATE TYPE payment_gateway AS ENUM (
    'STRIPE',
    'PAYPAL',
    'VNPAY',
    'VIETQR'
);

CREATE TYPE payment_status AS ENUM (
    'PENDING',
    'SUCCESS',
    'FAILED',
    'CANCELLED',
    'EXPIRED'
);

CREATE TYPE currency AS ENUM (
    'VND',
    'USD'
);

CREATE TABLE payments (
    id                      UUID PRIMARY KEY DEFAULT uuidv7(),
    gateway_transaction_id  VARCHAR(255),
    order_id                UUID NOT NULL,
    amount                  NUMERIC(15, 2) NOT NULL,
    currency                currency NOT NULL,
    payment_gateway         payment_gateway NOT NULL,
    payment_status          payment_status NOT NULL,
    created_at   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP
);
