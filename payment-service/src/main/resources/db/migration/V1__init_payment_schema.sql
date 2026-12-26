CREATE TABLE payments (
    id                UUID PRIMARY KEY,
    account_id        VARCHAR(64)    NOT NULL,
    merchant_id       VARCHAR(64)    NOT NULL,
    amount            NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    currency          VARCHAR(3)     NOT NULL,
    status            VARCHAR(20)    NOT NULL, -- PENDING, SUCCEEDED, FAILED
    gateway_ref       VARCHAR(100),
    failure_reason    TEXT,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE TABLE idempotency_keys (
    idempotency_key   VARCHAR(128) PRIMARY KEY,
    request_hash      VARCHAR(64)  NOT NULL,
    status            VARCHAR(20)  NOT NULL, -- IN_PROGRESS, COMPLETED
    response_code     INT,
    response_body     JSONB,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    expires_at        TIMESTAMPTZ  NOT NULL
);

CREATE TABLE outbox_events (
    id                UUID PRIMARY KEY,
    aggregate_type    VARCHAR(50)  NOT NULL, -- 'PAYMENT'
    aggregate_id      UUID         NOT NULL,
    event_type        VARCHAR(50)  NOT NULL, -- 'PAYMENT_SUCCEEDED', 'PAYMENT_FAILED'
    payload           JSONB        NOT NULL,
    status            VARCHAR(20)  NOT NULL DEFAULT 'PENDING', -- PENDING, PUBLISHED, FAILED
    retry_count       INT          NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    published_at      TIMESTAMPTZ
);

CREATE INDEX idx_outbox_pending ON outbox_events (status, created_at) WHERE status = 'PENDING';
