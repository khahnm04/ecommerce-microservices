CREATE TYPE address_type AS ENUM (
    'HOME',
    'OFFICE',
    'OTHER'
);

CREATE TABLE customers (
    id             UUID PRIMARY KEY DEFAULT uuidv7(),
    account_id     UUID NOT NULL UNIQUE,
    full_name      VARCHAR(255) NOT NULL,
    date_of_birth  DATE,
    avatar         VARCHAR(500),
    gender         gender_type NOT NULL DEFAULT 'OTHER',
    total_point    INT NOT NULL DEFAULT 0,
    used_point     INT NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at     TIMESTAMPTZ,
    FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE CASCADE
);

CREATE TABLE customer_addresses (
    id              UUID PRIMARY KEY DEFAULT uuidv7(),
    customer_id     UUID NOT NULL,
    receiver_name   VARCHAR(255) NOT NULL,
    receiver_phone  VARCHAR(20) NOT NULL,
    latitude        NUMERIC(10, 7),
    longitude       NUMERIC(10, 7),
    province_code   VARCHAR(50) NOT NULL,
    province_name   VARCHAR(255) NOT NULL,
    ward_code       VARCHAR(50) NOT NULL,
    ward_name       VARCHAR(255) NOT NULL,
    detail_address  VARCHAR(255) NOT NULL,
    address_name    VARCHAR(255),
    default_address BOOLEAN NOT NULL DEFAULT FALSE,
    address_type    address_type NOT NULL DEFAULT 'HOME',
    created_at      TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at      TIMESTAMPTZ,
    FOREIGN KEY (customer_id) REFERENCES customers (id) ON DELETE CASCADE
);
