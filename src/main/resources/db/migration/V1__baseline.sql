-- Baseline schema matching current JPA model
CREATE TABLE IF NOT EXISTS warehouse (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS hall (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255),
    warehouse_id BIGINT REFERENCES warehouse(id)
);

CREATE TABLE IF NOT EXISTS floor (
    id BIGSERIAL PRIMARY KEY,
    level INT,
    hall_id BIGINT REFERENCES hall(id)
);

CREATE TABLE IF NOT EXISTS row (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(255),
    floor_id BIGINT REFERENCES floor(id)
);

CREATE TABLE IF NOT EXISTS slot (
    id BIGSERIAL PRIMARY KEY,
    position_code VARCHAR(255),
    supported_size VARCHAR(50),
    row_id BIGINT REFERENCES row(id)
);

CREATE TABLE IF NOT EXISTS parcel (
    id BIGSERIAL PRIMARY KEY,
    reference VARCHAR(255),
    expediteur VARCHAR(255),
    destinataire VARCHAR(255),
    commentaire TEXT,
    size VARCHAR(50),
    slot_id BIGINT REFERENCES slot(id)
);

