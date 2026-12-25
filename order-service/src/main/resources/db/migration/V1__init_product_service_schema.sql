CREATE TYPE order_status AS ENUM (
    'PENDING',
    'CONFIRMED',
    'SHIPPING',
    'COMPLETED',
    'CANCELLED',
    'RETURNED'
);

CREATE TYPE payment_method AS ENUM (
    'COD',
    'STRIPE',
    'PAYPAL',
    'VNPAY'
);

CREATE TYPE payment_status AS ENUM (
    'UNPAID',
    'PAID',
    'FAILED',
    'REFUNDED'
);

CREATE TABLE orders (
    id                        UUID PRIMARY KEY DEFAULT uuidv7(),
    customer_id               UUID NOT NULL,
    order_code                VARCHAR(32) NOT NULL UNIQUE,
    subtotal                  NUMERIC(15, 2) NOT NULL,
    shipping_cost             NUMERIC(15, 2) NOT NULL DEFAULT 0,
    coupon_code               VARCHAR(50),
    discount_amount           NUMERIC(15, 2) NOT NULL DEFAULT 0,
    used_point                INT NOT NULL DEFAULT 0,
    point_discount_amount     NUMERIC(15, 2) NOT NULL DEFAULT 0,
    total_price               NUMERIC(15, 2) NOT NULL,
    delivery_note             VARCHAR(200),
    shipping_recipient_name   VARCHAR(255) NOT NULL,
    shipping_recipient_phone  VARCHAR(20)  NOT NULL,
    shipping_province         VARCHAR(255) NOT NULL,
    shipping_ward             VARCHAR(255) NOT NULL,
    shipping_detail_address   VARCHAR(500),
    shipping_latitude         NUMERIC(10, 8),
    shipping_longitude        NUMERIC(11, 8),
    order_status              order_status NOT NULL DEFAULT 'PENDING',
    payment_method            payment_method NOT NULL,
    payment_status            payment_status NOT NULL DEFAULT 'UNPAID',
    created_at                TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at                TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at                TIMESTAMPTZ
);

CREATE TABLE order_items (
    id                      UUID PRIMARY KEY DEFAULT uuidv7(),
    order_id                UUID NOT NULL,
    product_id              UUID NOT NULL,
    product_variant_id      UUID NOT NULL,
    product_variant_name    VARCHAR(255) NOT NULL,
    product_variant_avatar  VARCHAR(500) NOT NULL,
    product_variant_sku     VARCHAR(255) NOT NULL,
    price                   NUMERIC(15, 2) NOT NULL DEFAULT 0,
    quantity                INT NOT NULL,
    created_at              TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted_at              TIMESTAMPTZ,
    FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
);
