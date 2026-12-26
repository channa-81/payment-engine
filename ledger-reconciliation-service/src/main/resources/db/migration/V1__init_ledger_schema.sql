CREATE TABLE processed_events (
    event_id          UUID PRIMARY KEY,
    event_type        VARCHAR(50) NOT NULL,
    processed_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE ledger_entries (
    id                UUID PRIMARY KEY,
    payment_id        UUID           NOT NULL,
    account_id        VARCHAR(64)    NOT NULL,
    entry_type        VARCHAR(10)    NOT NULL CHECK (entry_type IN ('DEBIT', 'CREDIT')),
    amount            NUMERIC(19, 4) NOT NULL CHECK (amount > 0),
    currency          VARCHAR(3)     NOT NULL,
    created_at        TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_ledger_payment_id ON ledger_entries (payment_id);

CREATE TABLE reconciliation_runs (
    id                    UUID PRIMARY KEY,
    run_at                TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    payments_checked      INT         NOT NULL,
    mismatches_found      INT         NOT NULL,
    mismatch_details      JSONB
);
