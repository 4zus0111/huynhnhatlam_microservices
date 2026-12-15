-- property_db: properties, rooms, amenities, room_amenities.
-- Money is NUMERIC(15,0) VND. Soft delete via deleted_at for properties and rooms.

CREATE TABLE properties (
    id                     UUID PRIMARY KEY,
    code                   VARCHAR(20)  NOT NULL,
    name                   VARCHAR(150) NOT NULL,
    address                VARCHAR(255) NOT NULL,
    ward                   VARCHAR(100),
    district               VARCHAR(100),
    province               VARCHAR(100),
    description            TEXT,
    electricity_unit_price NUMERIC(15, 0) NOT NULL CHECK (electricity_unit_price >= 0),
    water_unit_price       NUMERIC(15, 0) NOT NULL CHECK (water_unit_price >= 0),
    bank_id                VARCHAR(20),
    bank_account_no        VARCHAR(30),
    bank_account_name      VARCHAR(100),
    created_at             TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by             VARCHAR(64),
    updated_by             VARCHAR(64),
    deleted_at             TIMESTAMPTZ
);

CREATE UNIQUE INDEX uq_properties_code ON properties (code) WHERE deleted_at IS NULL;

CREATE TABLE rooms (
    id              UUID PRIMARY KEY,
    property_id     UUID         NOT NULL REFERENCES properties (id),
    code            VARCHAR(20)  NOT NULL,
    floor           INTEGER,
    area_m2         NUMERIC(6, 2),
    base_price      NUMERIC(15, 0) NOT NULL CHECK (base_price >= 0),
    deposit_default NUMERIC(15, 0) CHECK (deposit_default >= 0),
    max_occupants   INTEGER      NOT NULL CHECK (max_occupants >= 1),
    status          VARCHAR(20)  NOT NULL CHECK (status IN ('AVAILABLE', 'OCCUPIED', 'MAINTENANCE')),
    description     TEXT,
    version         BIGINT       NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by      VARCHAR(64),
    updated_by      VARCHAR(64),
    deleted_at      TIMESTAMPTZ
);

CREATE UNIQUE INDEX uq_rooms_property_code ON rooms (property_id, code) WHERE deleted_at IS NULL;
CREATE INDEX idx_rooms_property_id ON rooms (property_id);
CREATE INDEX idx_rooms_status ON rooms (status);

CREATE TABLE amenities (
    id         UUID PRIMARY KEY,
    name       VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT now(),
    created_by VARCHAR(64),
    updated_by VARCHAR(64)
);

CREATE TABLE room_amenities (
    room_id    UUID NOT NULL REFERENCES rooms (id),
    amenity_id UUID NOT NULL REFERENCES amenities (id),
    PRIMARY KEY (room_id, amenity_id)
);

CREATE INDEX idx_room_amenities_amenity_id ON room_amenities (amenity_id);
