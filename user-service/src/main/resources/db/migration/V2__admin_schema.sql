CREATE TYPE gender_type AS ENUM (
    'MALE',
    'FEMALE',
    'OTHER'
);

CREATE TABLE admins (
    id             UUID PRIMARY KEY DEFAULT uuidv7(),
    account_id     UUID NOT NULL UNIQUE,
    full_name      VARCHAR(255) NOT NULL,
    date_of_birth  DATE,
    avatar         VARCHAR(500),
    gender         gender_type NOT NULL DEFAULT 'OTHER',
    created_at     TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at     TIMESTAMPTZ,
    FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE CASCADE
);
