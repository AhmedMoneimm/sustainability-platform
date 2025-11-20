CREATE TABLE assets (
    id SERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    region VARCHAR(80) NOT NULL,
    energy_target DOUBLE PRECISION NOT NULL,
    status VARCHAR(20) NOT NULL
);

CREATE TABLE telemetry_records (
    id SERIAL PRIMARY KEY,
    asset_id INTEGER NOT NULL REFERENCES assets(id),
    captured_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    energy_usage DOUBLE PRECISION NOT NULL,
    carbon_intensity DOUBLE PRECISION NOT NULL
);

CREATE TABLE alert_records (
    id SERIAL PRIMARY KEY,
    asset_id INTEGER NOT NULL REFERENCES assets(id),
    message TEXT NOT NULL,
    severity VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    resolved BOOLEAN NOT NULL DEFAULT FALSE
);

