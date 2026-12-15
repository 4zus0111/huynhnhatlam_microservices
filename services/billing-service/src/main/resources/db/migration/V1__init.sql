-- billing_db: deposit invoices created from contract events, plus processed event ids
-- (idempotency: RabbitMQ delivers at least once).

CREATE TABLE invoices (
    id            UUID PRIMARY KEY,
    invoice_no    VARCHAR(40)   NOT NULL UNIQUE,
    contract_id   UUID          NOT NULL,
    contract_no   VARCHAR(30)   NOT NULL,
    tenant_id     UUID          NOT NULL,
    tenant_name   VARCHAR(150)  NOT NULL,
    room_code     VARCHAR(20)   NOT NULL,
    property_name VARCHAR(150)  NOT NULL,
    type          VARCHAR(20)   NOT NULL CHECK (type IN ('DEPOSIT')),
    amount        NUMERIC(15,0) NOT NULL CHECK (amount > 0),
    due_date      DATE          NOT NULL,
    status        VARCHAR(20)   NOT NULL CHECK (status IN ('ISSUED', 'PAID', 'CANCELLED')),
    created_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
    created_by    VARCHAR(64),
    updated_by    VARCHAR(64),
    CONSTRAINT uq_invoice_contract_type UNIQUE (contract_id, type)
);

CREATE INDEX idx_invoices_status ON invoices (status);

CREATE TABLE processed_events (
    event_id     UUID PRIMARY KEY,
    event_type   VARCHAR(60) NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
