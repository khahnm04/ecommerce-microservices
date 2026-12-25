CREATE TYPE product_status AS ENUM (
    'ACTIVE',
    'INACTIVE',
    'DRAFT'
);

CREATE TYPE category_status AS ENUM (
    'ACTIVE',
    'INACTIVE'
);

CREATE TABLE products (
    id            UUID PRIMARY KEY DEFAULT uuidv7(),
    name          VARCHAR(255) NOT NULL,
    slug          VARCHAR(255) NOT NULL UNIQUE,
    price_old     NUMERIC(15, 2) NOT NULL DEFAULT 0,
    price_new     NUMERIC(15, 2) NOT NULL DEFAULT 0,
    discount      INT NOT NULL DEFAULT 0,
    sold_count    INT NOT NULL DEFAULT 0,
    rating_avg    NUMERIC(3, 2) NOT NULL DEFAULT 0,
    rating_count  INT NOT NULL DEFAULT 0,
    avatar        VARCHAR(500) NOT NULL,
    images        JSONB NOT NULL DEFAULT '[]',
    description   TEXT,
    content       TEXT,
    status        product_status NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at    TIMESTAMPTZ
);

CREATE TABLE categories (
    id           UUID PRIMARY KEY DEFAULT uuidv7(),
    parent_id    UUID,
    name         VARCHAR(255) NOT NULL,
    slug         VARCHAR(255) NOT NULL UNIQUE,
    icon         VARCHAR(500),
    avatar       VARCHAR(500),
    description  TEXT,
    status       category_status NOT NULL DEFAULT 'ACTIVE',
    created_at   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at   TIMESTAMPTZ,
    FOREIGN KEY (parent_id) REFERENCES categories (id) ON DELETE RESTRICT
);

CREATE TABLE product_categories (
    product_id   UUID NOT NULL,
    category_id  UUID NOT NULL,
    PRIMARY KEY (product_id, category_id),
    FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE RESTRICT
);

CREATE TABLE attributes (
    id           UUID PRIMARY KEY DEFAULT uuidv7(),
    code         VARCHAR(50) NOT NULL UNIQUE,
    name         VARCHAR(255) NOT NULL,
    description  VARCHAR(500) NOT NULL,
    created_at   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at   TIMESTAMPTZ
);

CREATE TABLE attribute_values (
    id            UUID PRIMARY KEY DEFAULT uuidv7(),
    attribute_id  UUID NOT NULL,
    label         VARCHAR(255) NOT NULL,
    value         VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at    TIMESTAMPTZ,
    FOREIGN KEY (attribute_id) REFERENCES attributes (id) ON DELETE CASCADE
);

CREATE TABLE product_variants (
    id              UUID PRIMARY KEY DEFAULT uuidv7(),
    product_id      UUID NOT NULL,
    sku             VARCHAR(255) NOT NULL UNIQUE,
    avatar          VARCHAR(500),
    price_old       NUMERIC(15, 2) NOT NULL DEFAULT 0,
    price_new       NUMERIC(15, 2) NOT NULL DEFAULT 0,
    stock_quantity  INT NOT NULL DEFAULT 0,
    status          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at      TIMESTAMPTZ,
    FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE
);

CREATE TABLE product_variant_attribute_values (
    product_variant_id  UUID NOT NULL,
    attribute_value_id  UUID NOT NULL,
    PRIMARY KEY (product_variant_id, attribute_value_id),
    FOREIGN KEY (product_variant_id) REFERENCES product_variants (id) ON DELETE CASCADE,
    FOREIGN KEY (attribute_value_id) REFERENCES attribute_values (id) ON DELETE CASCADE
);
