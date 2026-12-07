CREATE TYPE account_status AS ENUM (
    'ACTIVE',
    'INACTIVE',
    'BANNED',
    'LOCKED'
);

CREATE TABLE accounts (
    id             UUID PRIMARY KEY DEFAULT uuidv7(),
    email          VARCHAR(255) NOT NULL UNIQUE,
    phone_number   VARCHAR(20) UNIQUE,
    password       VARCHAR(500),
    status         account_status NOT NULL DEFAULT 'ACTIVE',
    last_login_at  TIMESTAMPTZ,
    created_at     TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at     TIMESTAMPTZ
);

CREATE TABLE roles (
    id           UUID PRIMARY KEY DEFAULT uuidv7(),
    code         VARCHAR(50) NOT NULL UNIQUE,
    name         VARCHAR(255) NOT NULL,
    description  VARCHAR(500) NOT NULL,
    created_at   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at   TIMESTAMPTZ
);

CREATE TABLE account_roles (
    id          UUID PRIMARY KEY DEFAULT uuidv7(),
    account_id  UUID NOT NULL,
    role_id     UUID NOT NULL,
    UNIQUE (account_id, role_id),
    FOREIGN KEY (account_id) REFERENCES accounts (id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE RESTRICT
);

CREATE TABLE permissions (
    id          UUID PRIMARY KEY DEFAULT uuidv7(),
    code        VARCHAR(50) NOT NULL UNIQUE,
    name        VARCHAR(255) NOT NULL,
    module      VARCHAR(255) NOT NULL,
    created_at  TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at  TIMESTAMPTZ
);

CREATE TABLE role_permissions (
    id             UUID PRIMARY KEY DEFAULT uuidv7(),
    role_id        UUID NOT NULL,
    permission_id  UUID NOT NULL,
    UNIQUE (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES permissions (id) ON DELETE RESTRICT
);
