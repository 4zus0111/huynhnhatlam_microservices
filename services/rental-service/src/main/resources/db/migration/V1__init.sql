-- rental_db: tenants and contracts.
-- Rooms/properties live in property_db and are referenced by UUID only (no cross-database FK);
-- contracts keep a snapshot of the room and property display data.

CREATE TABLE tenants (
    id                         UUID PRIMARY KEY,
    full_name                  VARCHAR(150) NOT NULL,
    phone                      VARCHAR(20)  NOT NULL,
    email                      VARCHAR(150),
    date_of_birth              DATE,
    gender                     VARCHAR(10) CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    id_number                  VARCHAR(20)  NOT NULL,
    id_issue_date              DATE,
    id_issue_place             VARCHAR(150),
    permanent_address          VARCHAR(255),
    occupation                 VARCHAR(100),
    emergency_contact_name     VARCHAR(150),
    emergency_contact_phone    VARCHAR(20),
    emergency_contact_relation VARCHAR(50),
    user_id                    UUID,
    created_at                 TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at                 TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by                 VARCHAR(64),
    updated_by                 VARCHAR(64),
    deleted_at                 TIMESTAMPTZ
);

CREATE UNIQUE INDEX uq_tenants_id_number ON tenants (id_number) WHERE deleted_at IS NULL;
CREATE INDEX idx_tenants_phone ON tenants (phone);

CREATE SEQUENCE contract_no_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE contracts (
    id                    UUID PRIMARY KEY,
    contract_no           VARCHAR(30)  NOT NULL UNIQUE,
    room_id               UUID         NOT NULL,
    property_id           UUID         NOT NULL,
    room_code             VARCHAR(20)  NOT NULL,
    property_name         VARCHAR(150) NOT NULL,
    property_address      VARCHAR(255),
    primary_tenant_id     UUID         NOT NULL REFERENCES tenants (id),
    start_date            DATE         NOT NULL,
    end_date              DATE         NOT NULL,
    monthly_rent          NUMERIC(15, 0) NOT NULL CHECK (monthly_rent >= 0),
    deposit_amount        NUMERIC(15, 0) NOT NULL CHECK (deposit_amount >= 0),
    initial_electric_index INTEGER     NOT NULL CHECK (initial_electric_index >= 0),
    initial_water_index   INTEGER      NOT NULL CHECK (initial_water_index >= 0),
    status                VARCHAR(20)  NOT NULL
        CHECK (status IN ('DRAFT', 'ACTIVE', 'EXPIRED', 'TERMINATED')),
    terms                 TEXT,
    version               BIGINT       NOT NULL DEFAULT 0,
    created_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by            VARCHAR(64),
    updated_by            VARCHAR(64),
    CHECK (end_date > start_date)
);

CREATE INDEX idx_contracts_room_id ON contracts (room_id);
CREATE INDEX idx_contracts_primary_tenant_id ON contracts (primary_tenant_id);
CREATE INDEX idx_contracts_status ON contracts (status);
